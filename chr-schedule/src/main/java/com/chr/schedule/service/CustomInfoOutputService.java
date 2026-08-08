package com.chr.schedule.service;

import com.chr.common.result.Result;
import com.chr.schedule.dto.CustomInfoOutputDto;
import com.chr.schedule.entity.CustomInfoOutput;

import java.util.List;

/**
 * @Class CustomInfoOutputService
 * @author: wanghao
 * @Date:2022/5/19 9:01
 * @Version 1.0
 */
public interface CustomInfoOutputService {

    Result<Integer> save(CustomInfoOutputDto customInfoOutputDto);


    Result<List<CustomInfoOutput>> query(CustomInfoOutputDto customInfoOutputDto);

}
