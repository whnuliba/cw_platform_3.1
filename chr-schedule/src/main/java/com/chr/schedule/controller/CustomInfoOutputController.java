package com.chr.schedule.controller;

import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.schedule.dto.CustomInfoOutputDto;
import com.chr.schedule.entity.CustomInfoOutput;
import com.chr.schedule.service.CustomInfoOutputService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Class CustomInfoOutputContrller
 * @author: wanghao
 * @Date:2022/5/19 9:35
 * @Version 1.0
 */
@RestController
@RequestMapping("custom-item")
public class CustomInfoOutputController {
    @Autowired
    private CustomInfoOutputService customInfoOutputService;

    @PostMapping("guest/save")
   public ResponseEntity save(@RequestBody CustomInfoOutputDto customInfoOutputDto){
      Result result = customInfoOutputService.save(customInfoOutputDto);
      return ResponseEntity.success();
   }
    @PostMapping("guest/query")
    public ResponseEntity query(@RequestBody CustomInfoOutputDto customInfoOutputDto){
        Result<List<CustomInfoOutput>> result = customInfoOutputService.query(customInfoOutputDto);
        if(!result.isSuccess()){
            return ResponseEntity.error();
        }
        return ResponseEntity.success(result.getData());
    }
}
