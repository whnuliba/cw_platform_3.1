package com.chr.tcp.protocol;

/**
 * @Author: wanghao
 * @Description: OTDataBaseFrame
 * @Date: Create in 10:46 2023/7/20
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public class OTDataBaseFrame {
    public byte[] FrameHeader = {0x7F,0x7F};

    /// <summary>
    /// 来源
    /// </summary>
    public byte[] SourceArea = new byte[1];

    /// <summary>
    /// 来源IP
    /// </summary>
    public byte[] SourceIP = new byte[4];
    /// <summary>
    /// 主命令码
    /// </summary>
    public byte[] MainCommandCode = new byte[1];
    /// <summary>
    /// 命令码
    /// </summary>
    public byte[] CommandCode = new byte[1];
    /// <summary>
    /// 动作类型码
    /// </summary>
    public byte[] ActionTypeCode  = new byte[1];
    /// <summary>
    /// 命令扩展码
    /// </summary>
    public byte[] CommandExtCode  = new byte[1];
    /// <summary>
    /// 数据长度
    /// </summary>
    public byte[] DataLength  = new byte[2];
    /// <summary>
    /// 数据
    /// </summary>
    public byte[] Data = new byte[0];

    /// <summary>
    /// 校验
    /// </summary>
    public byte[] CHK = new byte[2];

    /// <summary>
    /// 帧尾
    /// </summary>
    public byte[] FrameFooter = new byte[4];

}
