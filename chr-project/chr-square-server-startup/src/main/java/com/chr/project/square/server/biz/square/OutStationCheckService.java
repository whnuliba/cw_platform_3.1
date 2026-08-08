package com.chr.project.square.server.biz.square;

import com.chr.common.Constant;
import com.chr.common.ErrorCode;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.dto.BindCellDto;
import com.chr.project.square.fms.entity.CellUploadView;
import com.chr.project.square.fms.entity.ProcessFlowView;
import com.chr.project.square.fms.entity.ProcessInfo;
import com.chr.project.square.fms.entity.TrayOrToolInfo;
import com.chr.project.square.fms.service.CellUploadService;
import com.chr.project.square.fms.service.ProcessFlowService;
import com.chr.project.square.fms.service.ProcessInfoService;
import com.chr.project.square.fms.service.TrayOrToolInfoService;
import com.chr.project.square.server.AbstractDeviceParse;
import com.chr.project.square.server.dto.OutStationByTrayCheckDto;
import com.chr.project.square.server.dto.ResultActionCheckDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ClassName OutStationCheckService
 * Description 出站校验
 * Create by 王浩
 * Date 2021/7/5 12:39
 */
@Deprecated
public class OutStationCheckService extends AbstractDeviceParse<OutStationByTrayCheckDto> {
    @Autowired
    private CellUploadService cellUploadService;
    @Autowired
    private ProcessFlowService processFlowService;
    @Autowired
    private ProcessInfoService processInfoService;
    @Autowired
    private TrayOrToolInfoService trayOrToolInfoService;
    @Autowired
    private PlatformTransactionManager platformTransactionManager;
    @Autowired
    private TransactionDefinition transactionDefinition;
    @Override
    protected ResponseEntity<Object> execute(OutStationByTrayCheckDto device) {
        ResponseEntity result = isIntegrity(device);
        if(result.getCode()!=200)
            return result;
        //校验请求数据的完整性
        //获取到所有条码
        List<String> bartCodeLst = device.getCell().stream().map(c->c.getCellBarCode()).collect(Collectors.toList());
        List<String> distBartCodeLst = bartCodeLst.stream().distinct().collect(Collectors.toList());
        if(bartCodeLst.size()!=distBartCodeLst.size())
            return ResponseEntity.error(ErrorCode.TRAY_CELL_IS_REPEAT);

        //获取到电芯信息
        List<CellUploadView> cells = cellUploadService.selectByTrayTrayNo(device.getTrayNo());
        //电芯数量校验
        TrayOrToolInfo toolInfo =trayOrToolInfoService.selectByTrayNo(device.getTrayNo());
        if(toolInfo==null)
            return ResponseEntity.error("托盘"+device.getTrayNo()+"未在工装信息定义");
        if(toolInfo.getCellNumber()==0)
            return ResponseEntity.error("托盘"+device.getTrayNo()+"定义的数量为0");
        if(cells==null || cells.size()==0)
            return ResponseEntity.error("托盘"+device.getTrayNo()+"没有实际的组盘数据");
        if(device.getCell().size()>toolInfo.getCellNumber())
            return ResponseEntity.error("出站申请托盘"+device.getTrayNo()+"数量大于托盘定义的数量");
        if(cells.size()!=distBartCodeLst.size())
            return ResponseEntity.error("托盘"+device.getTrayNo()+"的电芯数量与MES记录的电芯数量不一致");
        ResultActionCheckDto resultActionCheckDto = new ResultActionCheckDto();
        resultActionCheckDto.setTrayNo(device.getTrayNo());
        List<ResultActionCheckDto.Cell> celllst = new ArrayList<>();
        //静止工艺时间判断？
        List<CellUploadView> trayCells = cellUploadService.selectByCellList(bartCodeLst);
        //判断电芯型号是否一致
        List<Long> cellTypes = trayCells.stream().map(c->c.getCellTypeId()).distinct().collect(Collectors.toList());
        if(cellTypes.size()>1)
            return ResponseEntity.error("托盘"+device.getTrayNo()+"的电芯存在多种型号");
        //获取到工艺流程
        //通过电芯获取到流程
        List<String> flowSorts = new ArrayList<>();
        List<ProcessFlowView> processFlowView = processFlowService.selectByCellTypeId(cellTypes.get(0));
        ProcessInfo processInfo = processInfoService.selectByProcessCode(device.getProcessCode());
        if(processInfo==null)
            return ResponseEntity.error("托盘"+device.getTrayNo()+"的在MES系统找到的工序不存在");
        if(processFlowView==null|| processFlowView.size()==0)
            return ResponseEntity.error(ErrorCode.NOT_PROCESS_FLOW);
        //判断流程是否满足要求
        flowSorts =  processFlowView.stream().map(c->c.getProcessCode()).collect(Collectors.toList());
        TransactionStatus transactionStatus = platformTransactionManager.getTransaction(transactionDefinition);
        for (BindCellDto o : device.getCell()){
            ResultActionCheckDto.Cell cell = new ResultActionCheckDto.Cell();
            CellUploadView cellUploadView = trayCells.stream().filter(c->o.getCellBarCode().equals(c.getCellBarCode())).collect(Collectors.toList()).stream().findFirst().get();
            cell.setCellBarCode(cellUploadView.getCellBarCode());
            String msg = "";
            if(!device.getTrayNo().equals(cellUploadView.getTrayNo())){
                return ResponseEntity.error("托盘"+device.getTrayNo()+"定义的电芯和MES记录的电芯不在一个托盘，请价数据的完整性");
            }
            //工艺判断
            int idx = flowSorts.indexOf(cellUploadView.getProcessCode());
            String nextProcessCode = flowSorts.get(idx+1);
            //CellStates
            if(o.getChannel()!=cellUploadView.getChannel()){
                cell.setState(Constant.CellStates.CHN_EXP.getValue());
                msg+="电芯"+o.getCellBarCode()+"当前上报的通道和MES记录的通道不匹配，请检查";
                //更新状态
                //int i = cellUploadService.updateProcStateByBarCode(processInfo.getId(),o.getCellBarCode(),Constant.CellStates.CHN_EXP.getValue(),cellUploadView.getProcessId());
//                if(i<=0)
//                {
//                    platformTransactionManager.rollback(transactionStatus);
//                    return ResponseEntity.error(ErrorCode.UPDATE_FAIL);
//                }
                return ResponseEntity.error(msg);
            }
            else if(!nextProcessCode.equals(device.getProcessCode())){
                cell.setState(Constant.CellStates.PROC_EXP.getValue());
                msg+="电芯"+o.getCellBarCode()+"当前工艺和出站申请工艺不匹配，请检查";
                //更新状态
                int i = cellUploadService.updateProcStateByBarCode(null,o.getCellBarCode(),Constant.CellStates.PROC_EXP.getValue(),cellUploadView.getProcessId(),null,null);
                if(i<=0)
                {
                    platformTransactionManager.rollback(transactionStatus);
                    return ResponseEntity.error(ErrorCode.UPDATE_FAIL);
                }
            }
            else{
                cell.setState(Constant.CellStates.OK.getValue());
                //更新状态
                int i = cellUploadService.updateProcStateByBarCode(processInfo.getId(),o.getCellBarCode(),null,cellUploadView.getProcessId(),null,null);
                if(i<=0)
                {
                    platformTransactionManager.rollback(transactionStatus);
                    return ResponseEntity.error(ErrorCode.UPDATE_FAIL);
                }
            }
            //静止工艺时间不到，是否需要判断
            //TODO
            cell.setMessage(msg);
            cell.setChannel(o.getChannel());
            celllst.add(cell);

        }
        resultActionCheckDto.setCell(celllst);
        //修改系统记录的电芯状态
        platformTransactionManager.commit(transactionStatus);
        return ResponseEntity.success(resultActionCheckDto);
    }
    //数据是否完整
    private ResponseEntity isIntegrity(OutStationByTrayCheckDto outStationByTrayCheckDto){
      if(outStationByTrayCheckDto==null
              || outStationByTrayCheckDto.getCell()==null
              || outStationByTrayCheckDto.getTrayNo()==null
              ||outStationByTrayCheckDto.getCell().size()==0)
          return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
      return ResponseEntity.success();
    }
}
