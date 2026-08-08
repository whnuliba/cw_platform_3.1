package com.chr.project.square.wcs.common;

import com.chr.common.result.Page;

import java.util.List;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.project.square.wcs.common
 * @ClassName: PageList
 * @Author: "XGP"
 * @Description:
 * @Date: 2021/09/09 15:42
 * @Version: 1.0
 */
public class PageList {
    public static Page<Object> getReturnPage(List<Object> collect, int current, int pageSize) {
        int rightTotal = ((current + 1) * pageSize);
        int left = current * pageSize ;
        int right = collect.size() >= rightTotal ? rightTotal : collect.size() ;
        Page<Object> returnPage = new Page<>();
        returnPage.setData(collect.subList(left,right));
        returnPage.setCurrent(current);
        returnPage.setPageSize(pageSize);
        returnPage.setTotal(collect.size());
        return returnPage;
    }
}
