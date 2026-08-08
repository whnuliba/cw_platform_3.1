package com.chr.external.common;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.UnsupportedEncodingException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Random;
/**
 * AESUtils
 * 2023/3/21 9:26
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * chr-platform
 */
/**
 * @ClassName: AESUtils
 * @Description: AES 对称算法加密/解密工具类
 */
public class IAMAESUtils {

    /**
     * 加解密统一编码方式
     */
    private final static String ENCODING = "UTF-8";

    /**
     * 加解密方式
     */
    private final static String ALGORITHM  = "AES";

    /**
     *加密模式及填充方式
     */
    private final static String PATTERN = "AES/ECB/pkcs5padding";

    /** 秘钥生成来源 */
    public static final String ALLCHAR = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";

    /**
     * 16位秘钥生成方法
     * @return
     * @throws NoSuchAlgorithmException
     * @throws UnsupportedEncodingException
     */
    public static String generateAESKey() throws NoSuchAlgorithmException, UnsupportedEncodingException {
        StringBuffer sb = new StringBuffer();
        Random random = new Random();
        for (int i = 0; i < 16; i++) {
            sb.append(ALLCHAR.charAt(random.nextInt(ALLCHAR.length())));
        }
        return sb.toString();
    }
    /**
     * AES加密
     * @param 需加密字符串
     * @param 加密秘钥
     * @return 密文：加密后进行Base64编码
     * @throws Exception
     */
    public static String encrypt(String plainText, String key) throws Exception {
        SecretKey secretKey = new SecretKeySpec(key.getBytes(ENCODING), ALGORITHM);
        // AES加密采用pkcs5padding填充
        Cipher cipher = Cipher.getInstance(PATTERN);
        //用密匙初始化Cipher对象
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);
        //执行加密操作
        byte[] encryptData = cipher.doFinal(plainText.getBytes(ENCODING));
        return Base64.getEncoder().encodeToString(encryptData);
    }


    /**
     * AES解密
     * @param 需解密的密文（encrypt的返回值）
     * @param 加密秘钥
     * @return 解密后的密码明文
     * @throws Exception
     */
    public static String decrypt(String plainText, String key) throws Exception {
        SecretKey secretKey = new SecretKeySpec(key.getBytes(ENCODING), ALGORITHM);
        // 获取 AES 密码器
        Cipher cipher = Cipher.getInstance(PATTERN);
        // 初始化密码器（解密模型）
        cipher.init(Cipher.DECRYPT_MODE, secretKey);
        // 解密数据, 返回明文
        byte[] encryptData = cipher.doFinal(Base64.getDecoder().decode(plainText));
        return new String(encryptData,ENCODING);
    }

    public static void main(String[] args) throws Exception {
        //需要加密的数据
        String str="iam*3290";
        //16位加密秘钥
        String key="791d75c47e409280";
        System.out.println("key:"+key);
        //对数据进行加密
        String encryptStr= encrypt(str,key);
        System.out.println("encryptStr:"+encryptStr);
        //对数据进行解密
        String decryptStr=decrypt(encryptStr,key);
        System.out.println("decryptStr:"+decryptStr);
    }

}