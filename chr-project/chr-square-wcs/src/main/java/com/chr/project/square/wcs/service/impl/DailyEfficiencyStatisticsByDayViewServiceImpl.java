package com.chr.project.square.wcs.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.multds.dynamic.DynamicDataSourceContextHolder;
import com.chr.project.square.wcs.dto.HomeDto;
import com.chr.project.square.wcs.entity.DailyEfficiencyStatisticsByDayView;
import com.chr.project.square.wcs.entity.InvBarcodeView;
import com.chr.project.square.fms.entity.ProcessInfo;
import com.chr.project.square.wcs.mapper.DailyEfficiencyStatisticsByDayViewMapper;
import com.chr.project.square.wcs.mapper.InvBarcodeViewMapper;
import com.chr.project.square.fms.mapper.ProcessInfoMapper;
import com.chr.project.square.wcs.service.DailyEfficiencyStatisticsByDayViewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DailyEfficiencyStatisticsByDayViewServiceImpl extends BaseServiceImpl<DailyEfficiencyStatisticsByDayViewMapper, DailyEfficiencyStatisticsByDayView> implements DailyEfficiencyStatisticsByDayViewService {

    @Autowired
    private DailyEfficiencyStatisticsByDayViewMapper dailyefficiencystatisticsbydayviewMapper;
    @Autowired
    private ProcessInfoMapper processInfoMapper;
    @Autowired
    private InvBarcodeViewMapper invBarcodeViewMapper;

    @Override
    protected DailyEfficiencyStatisticsByDayViewMapper mapper() {
        return dailyefficiencystatisticsbydayviewMapper;
    }

    @Override
    protected DailyEfficiencyStatisticsByDayView defaultModel() {
        return new DailyEfficiencyStatisticsByDayView();
    }

    @Override
    public HomeDto getHomeAllData() {
        DynamicDataSourceContextHolder.setDataSourceID("c-mes-slave");
        HomeDto homeDto = new HomeDto();
        Map<String,Integer> dataCount = new HashMap<>();
        Map<String,List<Integer>> barData = new HashMap<>();
        List<String> processArray = new ArrayList<>();
        String time = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        List<DailyEfficiencyStatisticsByDayView> homeAllData = dailyefficiencystatisticsbydayviewMapper.getHomeAllData(time);
        List<DailyEfficiencyStatisticsByDayView> A22Data = homeAllData.stream().filter(item -> item.getLineNo().equals("Line_2#_Formation")).collect(Collectors.toList());
        List<DailyEfficiencyStatisticsByDayView> A21Data = homeAllData.stream().filter(item -> item.getLineNo().equals("Line_1#_Formation")).collect(Collectors.toList());
        List<ProcessInfo> processInfos = processInfoMapper.queryAllProcess().stream().filter(item -> (item.getProcessCode().indexOf("G") != -1
                || item.getProcessCode().equals("10001")
                || item.getProcessCode().equals("H9001")
                || item.getProcessCode().equals("H9003"))
                && !item.getProcessCode().equals("G7017")
        ).collect(Collectors.toList());
        processInfos.sort(Comparator.comparing(ProcessInfo::getProcessCode));
        dataCount(dataCount, A22Data, A21Data);
        /**A22 A21电芯*/
        getBarData(barData, processArray, A22Data, A21Data, processInfos);
        homeDto.setDataCount(dataCount);
        homeDto.setBarData(barData);
        homeDto.setProcessArray(processArray);
        /**各库电芯数据*/
        getPieData(homeDto);
        DynamicDataSourceContextHolder.removeDataSourceRouterKey();
        return homeDto;
    }

    @Override
    public List<DailyEfficiencyStatisticsByDayView> getDevcieDataByToday() {
        String time = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        List<DailyEfficiencyStatisticsByDayView> dailyEfficiencyStatisticsByDayViews = dailyefficiencystatisticsbydayviewMapper.getHomeAllData(time);
        return dailyEfficiencyStatisticsByDayViews;
    }

    private void getPieData(HomeDto homeDto) {
        List<InvBarcodeView> homePieData = invBarcodeViewMapper.getHomePieData();
        List<InvBarcodeView> a22Pie = homePieData.stream().filter(item -> item.getPltCateCode().equals("A22")).collect(Collectors.toList());
        List<InvBarcodeView> a21Pie = homePieData.stream().filter(item -> item.getPltCateCode().equals("A21")).collect(Collectors.toList());
        homeDto.getPieData().put("a22Pie",a22Pie);
        homeDto.getPieData().put("a21Pie",a21Pie);
    }

    private void getBarData(Map<String, List<Integer>> barData, List<String> processArray, List<DailyEfficiencyStatisticsByDayView> a22Data, List<DailyEfficiencyStatisticsByDayView> a21Data, List<ProcessInfo> processInfos) {
        List<Integer> a22OkDataList = new ArrayList<>();
        List<Integer> a22NgDataList = new ArrayList<>();
        List<Integer> a21OkDataList = new ArrayList<>();
        List<Integer> a21NgDataList = new ArrayList<>();

        processInfos.stream().forEach(item -> {
            List<DailyEfficiencyStatisticsByDayView> a22DataBar = a22Data.stream().filter(items -> items.getProcessCode().equals(item.getProcessCode())).collect(Collectors.toList());
            a22OkDataList.add(a22DataBar.size() > 0
            ? a22DataBar.get(0).getOkIncrease()
            : 0);
            a22NgDataList.add(a22DataBar.size() > 0
                    ? a22DataBar.get(0).getNGIncrease()
                    : 0);
            List<DailyEfficiencyStatisticsByDayView> a21DataBar = a21Data.stream().filter(items -> items.getProcessCode().equals(item.getProcessCode())).collect(Collectors.toList());
            a21OkDataList.add(a21DataBar.size() > 0
                    ? a21DataBar.get(0).getOkIncrease()
                    : 0);
            a21NgDataList.add(a21DataBar.size() > 0
                    ? a21DataBar.get(0).getNGIncrease()
                    : 0);
            processArray.add(item.getProcessName());
        });
        barData.put("A22OkData", a22OkDataList);
        barData.put("A22NgData", a22NgDataList);
        barData.put("A21OkData", a21OkDataList);
        barData.put("A21NgData", a21NgDataList);
    }

    private void dataCount(Map<String, Integer> dataCount, List<DailyEfficiencyStatisticsByDayView> a22Data, List<DailyEfficiencyStatisticsByDayView> a21Data) {
        List<DailyEfficiencyStatisticsByDayView> A22Output = a22Data.stream().filter(item -> item.getProcessCode().equals("10001")).collect(Collectors.toList());
        List<DailyEfficiencyStatisticsByDayView> A21Output = a21Data.stream().filter(item -> item.getProcessCode().equals("10001")).collect(Collectors.toList());
        List<DailyEfficiencyStatisticsByDayView> A22OkNumber = a22Data.stream().filter(item -> item.getProcessCode().equals("H9003")).collect(Collectors.toList());
        List<DailyEfficiencyStatisticsByDayView> A21OkNumber = a21Data.stream().filter(item -> item.getProcessCode().equals("H9003")).collect(Collectors.toList());
        int A22NgTotal = a22Data.stream().mapToInt(DailyEfficiencyStatisticsByDayView::getNGIncrease).sum();
        int A21NgTotal = a21Data.stream().mapToInt(DailyEfficiencyStatisticsByDayView::getNGIncrease).sum();
        dataCount.put("A22Output",A22Output.size() > 0
                ? A22Output.get(0).getOkIncrease()
                : 0);
        dataCount.put("A21Output",A21Output.size() > 0
                ? A21Output.get(0).getOkIncrease()
                : 0);
        dataCount.put("A22OkNumber",A22OkNumber.size() > 0
                ? A22OkNumber.get(0).getOkIncrease()
                : 0);
        dataCount.put("A21OkNumber",A21OkNumber.size() > 0
                ? A21OkNumber.get(0).getOkIncrease()
                : 0);
        dataCount.put("A22NgNumber",A22NgTotal > 0
                ? A22NgTotal
                : 0);
        dataCount.put("A21NgNumber",A21NgTotal > 0
                ? A21NgTotal
                : 0);
    }


}
