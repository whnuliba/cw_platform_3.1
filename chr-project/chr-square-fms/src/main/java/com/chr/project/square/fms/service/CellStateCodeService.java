package com.chr.project.square.fms.service;

import com.chr.base.BaseService;
import com.chr.project.square.fms.entity.CellStateCode;

import java.util.List;

/**
 * ClassName CellStateCodeService
 * Description
 * Create by 王浩
 * Date 2021/9/13 20:51
 */
public interface CellStateCodeService  extends BaseService<CellStateCode> {
    List<CellStateCode> selectAll();
}
