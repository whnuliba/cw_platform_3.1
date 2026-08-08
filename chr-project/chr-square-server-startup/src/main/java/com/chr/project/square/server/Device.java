package com.chr.project.square.server;

import com.chr.common.result.ResponseEntity;

/**
 * @author wanghao
 * @date 2021/6/28 13:22
 * VERSION 1.0
 */
public  interface Device {
    public ResponseEntity<Object> parse(Object jsonStr);
}
