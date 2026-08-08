package com.chr.project.square.server.biz.square;

import com.chr.cache.RedisClientService;
import com.chr.common.Constant;
import com.chr.common.StringUtil;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.project.square.fms.dto.ProcessDetailsDto;
import com.chr.project.square.fms.dto.RequestMultiProcessReturnDto;
import com.chr.project.square.fms.dto.RequestProcessDto;
import com.chr.project.square.fms.service.ProcessFlowService;
import com.chr.project.square.server.AbstractDeviceParse;
import com.chr.project.square.server.dto.ProcessContentReturnDto;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;

public class RequestProcessStandTimeService extends AbstractDeviceParse<RequestMultiProcessReturnDto> {

    @Autowired
    private ProcessFlowService processFlowService;
    private final static String COMMON_CELL_TYPE_DEVICE_A21="COMMON_CELL_TYPE_DEVICE_A21";
    private final static String COMMON_CELL_TYPE_DEVICE_A22="COMMON_CELL_TYPE_DEVICE_A22";
    @Autowired
    private RedisClientService redisClientService;

    @Override
    protected ResponseEntity<Object> execute(RequestMultiProcessReturnDto device)
    {
        if(device==null){
            return ResponseEntity.error("请求参数为空");
        }
        if(device.getProcessCodes()==null || device.getProcessCodes().size()<1)
            return  ResponseEntity.error("工序编码为空");
        Integer state;
        if(device.getState() == null)
        {
            state = Constant.ReTestState.NORMAL.getValue();
        }else
        {
            state = device.getState();
        }

        Object productNameA21 =  redisClientService.get(Constant.SYS_PARAMS_PREFIX+COMMON_CELL_TYPE_DEVICE_A21);
        Object productNameA22 =  redisClientService.get(Constant.SYS_PARAMS_PREFIX+COMMON_CELL_TYPE_DEVICE_A22);
        List<ProcessContentReturnDto> returnDtos = new ArrayList<>();

        //A21
        RequestMultiProcessReturnDto  requestMultiProcessReturnDtoA21 = new RequestMultiProcessReturnDto();
        requestMultiProcessReturnDtoA21.setCellType(productNameA21==null?"":productNameA21.toString());
        requestMultiProcessReturnDtoA21.setProcessCodes(device.getProcessCodes());
        requestMultiProcessReturnDtoA21.setState(state);
        Result<List<ProcessDetailsDto>> processDetailsA21= processFlowService.findMultiProcessContent(requestMultiProcessReturnDtoA21);
        if(processDetailsA21.isSuccess())
        {
            processDetailsA21.getData().forEach(item->{
                ProcessContentReturnDto dto = new ProcessContentReturnDto();
                dto.setCellType("A21");
                dto.setProcessCode(item.getProcessCode());
                dto.setProcessContent(item.getProcessContent());
                returnDtos.add(dto);
            });
        }

        //A22
        RequestMultiProcessReturnDto  requestMultiProcessReturnDtoA22 = new RequestMultiProcessReturnDto();
        requestMultiProcessReturnDtoA22.setCellType(productNameA22==null?"":productNameA22.toString());
        requestMultiProcessReturnDtoA22.setProcessCodes(device.getProcessCodes());
        requestMultiProcessReturnDtoA22.setState(state);
        Result<List<ProcessDetailsDto>> processDetailsA22 = processFlowService.findMultiProcessContent(requestMultiProcessReturnDtoA22);
        if(processDetailsA22.isSuccess())
        {
            processDetailsA22.getData().forEach(item->{
                ProcessContentReturnDto dto = new ProcessContentReturnDto();
                dto.setCellType("A22");
                dto.setProcessCode(item.getProcessCode());
                dto.setProcessContent(item.getProcessContent());
                returnDtos.add(dto);
            });
        }
        if(returnDtos==null || returnDtos.size()==0)
            return  ResponseEntity.error("当前未找到数据");

        return ResponseEntity.success(returnDtos,ResponseEntity.DataType.JSON);

    }
}
