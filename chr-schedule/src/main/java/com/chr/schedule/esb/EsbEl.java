package com.chr.schedule.esb;

import lombok.Data;

import java.io.Serializable;
import java.util.Map;

/**
 * @description: some desc
 * @className EsbEl
 * @author: wanghao
 * @email: wangh@chr-group.net
 * @date: 2022/10/8 13:06
 */
@Data
public class EsbEl implements Serializable {
    private Map<String,Object> variables;
    private Map<String,Object> el;
}
