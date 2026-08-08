package com.chr.idgen;

/**
 * @Class MachineIdService
 * @author: wanghao
 * @Date:2022/1/5 8:25
 * @Version 1.0
 */
public interface MachineIdService {
    /**
     * 生成MachineId的方法
     *
     * @return machineId 机器码
     */
    Long getMachineId();
    long workId();

}
