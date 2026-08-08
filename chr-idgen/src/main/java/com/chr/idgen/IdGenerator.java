package com.chr.idgen;

/**
 * @Class IdGenerator
 * @author: wanghao
 * @Date:2022/1/5 9:36
 * @Version 1.0
 */
public interface IdGenerator {
    Long getId() throws InterruptedException;
}
