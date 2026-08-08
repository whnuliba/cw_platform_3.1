package com.chr.common.utils;

/**
 * @Class ByteUtils
 * @author: wanghao
 * @Date:2021/12/21 15:11
 * @Version 1.0
 */
public class ByteUtils {
    public static byte[] int2Byte(int intValue){
        byte[] b=new byte[4];
        for(int i=0;i<4;i++){
            b[i]=(byte)(intValue>>8*(3-i) & 0xFF);
        }
        return b;
    }
    public static int byte2Int(byte[] b){
        int intValue=0;
        for(int i=0;i<b.length;i++){
            intValue +=(b[i] & 0xFF)<<(8*(3-i));
        }
        return intValue;
    }
    public static byte [] getSourceBytes(byte [] src1,byte [] src2){
        int l1 = src1.length;
        int l2 = src2.length;
        byte [] retBytes = new byte[l1+l2];
        System.arraycopy(src1, 0, retBytes, 0, l1);
        System.arraycopy(src2, 0, retBytes, l1, l2);
        return retBytes;
    }
    /**
     * Hex转byte,hex只能含两个字符，如果是一个字符byte高位会是0
     */
    public static byte hexTobyte(String hex) {
        return (byte)Integer.parseInt(hex, 16);
    }
    /**
     * Hex转byte[]，两种情况，Hex长度为奇数最后一个字符会被舍去
     */
    public static byte[] hexTobytes(String hex) {
        int len = hex.length();
        if (hex.length() < 1) {
            return null;
        } else {
            if(hex.length()<4){
                for(int i = 0;i<4-len;i++){
                    hex="0"+hex;
                }
            }
            byte[] result = new byte[hex.length() / 2];
            int j = 0;
            for(int i = 0; i < hex.length(); i+=2) {
                try {
                    result[j++] = (byte)Integer.parseInt(hex.substring(i,i+2), 16);
                }catch (Exception ex){
                    throw ex;
                }
            }
            return result;
        }
    }

    /**
     * byte转Hex
     */
    public static String byteToHex(byte b) {
        String hex = Integer.toHexString(b & 0xFF);
        if(hex.length() < 2) {
            hex = "0" + hex;
        }
        return hex;
    }
    /**
     * byte[]转Hex
     */
    public static String bytesToHex(byte[] b) {
        StringBuffer sb = new StringBuffer();
        for(int i = 0; i < b.length; i++) {
            String hex = Integer.toHexString(b[i] & 0xFF);
            if(hex.length() < 2) {
                hex = "0" + hex;
            }
            sb.append(hex.toUpperCase());
        }

        return sb.toString();
    }
}