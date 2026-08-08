package com.chr.common;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @author wanghao
 * @date 2021/1/23 13:46
 * VERSION 1.0
 */
@Data
@AllArgsConstructor
public class ValueObject {
    private Object name;
    private Object value;
}
