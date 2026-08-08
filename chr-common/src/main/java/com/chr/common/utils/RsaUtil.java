package com.chr.common.utils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.Base64Utils;

import java.nio.charset.StandardCharsets;
//import org.springframework.util.Base64Utils;
//import javax.crypto.Cipher;
//import java.security.*;
//import java.security.spec.PKCS8EncodedKeySpec;
//import java.security.spec.X509EncodedKeySpec;

/**
 * ClassName RsaUtil
 * Description
 * Create by 王浩
 * Date 2021/4/3 16:18
 */

@Component
public class RsaUtil {
    @Value("${RSA.privateKey}")
    private String privateKey;
    @Value("${RSA.publicKey}")
    private String publicKey;
    public String Decrypt(String data) throws Exception {
        return  CryptoHelper.decryptByPrivateKey(data,privateKey);
    }
    public String Encrypt(String data) throws Exception {
        String key = Base64Utils.encodeToString(CryptoHelper.encryptByPublicKey(data.getBytes(StandardCharsets.UTF_8),publicKey));
        // return CryptoHelper.getEncryptStr(data,privateKey);
        return key;
    }


    public String Decrypt(String data,String privateKey) throws Exception {
        return  CryptoHelper.decryptByPrivateKey(data,privateKey);
    }
    public String Encrypt(String data,String publicKey) throws Exception {
        String key = Base64Utils.encodeToString(CryptoHelper.encryptByPublicKey(data.getBytes(StandardCharsets.UTF_8),publicKey));
        // return CryptoHelper.getEncryptStr(data,privateKey);
        return key;
    }

    public String getPublicKey() {
        return publicKey;
    }

//    //生成秘钥对
//    public static KeyPair getKeyPair() throws Exception {
//        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
//        keyPairGenerator.initialize(2048);
//        KeyPair keyPair = keyPairGenerator.generateKeyPair();
//        return keyPair;
//    }
//
//    //获取公钥(Base64编码)
//    static String getPublicKey(KeyPair keyPair) {
//        PublicKey publicKey = keyPair.getPublic();
//        byte[] bytes = publicKey.getEncoded();
//        return new BASE64Encoder().encode((bytes));
//    }
//
//    //获取私钥(Base64编码)
//    static String getPrivateKey(KeyPair keyPair) {
//        PrivateKey privateKey = keyPair.getPrivate();
//        byte[] bytes = privateKey.getEncoded();
//        return new BASE64Encoder().encode((bytes));
//    }
//
//    //将Base64编码后的公钥转换成PublicKey对象
//    static PublicKey string2PublicKey(String pubStr) throws Exception {
//        byte[] keyBytes = new BASE64Decoder().decodeBuffer((pubStr));
//        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);
//        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
//        return keyFactory.generatePublic(keySpec);
//    }
//
//    //将Base64编码后的私钥转换成PrivateKey对象
//    static PrivateKey string2PrivateKey(String priStr) throws Exception {
//        byte[] keyBytes = new BASE64Decoder().decodeBuffer((priStr));
//        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
//        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
//        return keyFactory.generatePrivate(keySpec);
//    }
//
//    //公钥加密
//    public static String publicEncrypt(String content, String publicKeyStr) throws Exception {
//        PublicKey publicKey = RsaUtil.string2PublicKey(publicKeyStr);
//        Cipher cipher = Cipher.getInstance("RSA");
//        cipher.init(Cipher.ENCRYPT_MODE, publicKey);
//        byte[] bytes = cipher.doFinal(content.getBytes());
//        return Base64Utils.encodeToString(bytes);
//       // return new BASE64Encoder().encode(bytes);
//    }
//
//    //私钥解密
//    public static String privateDecrypt(String content, String privateKeyStr) throws Exception {
//        PrivateKey privateKey = RsaUtil.string2PrivateKey(privateKeyStr);
//        Cipher cipher = Cipher.getInstance("RSA");
//        cipher.init(Cipher.DECRYPT_MODE, privateKey);
//        //byte[] bytes = cipher.doFinal(new BASE64Decoder().decodeBuffer(content));
//        byte[] bytes = cipher.doFinal(Base64Utils.decodeFromString(content));
//        return new String(bytes);
//    }
}
