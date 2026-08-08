package com.chr.base.device;
import lombok.Data;
/**
 * @author wanghao
 * @date 2021/6/26 9:51
 * VERSION 1.0
 */
@Data
public class DeviceTicket {
private String ip;//mes下发设备的IP
private String code;//mes下发设备的编码
private int type; //过程数据是0，结果数据是1
}
