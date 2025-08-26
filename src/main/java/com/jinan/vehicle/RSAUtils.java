package com.jinan.vehicle;



import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Arrays;
import java.util.Base64;
import java.util.Map;

/**
 * RSA秘钥对生成器
 */
public class RSAUtils {

    // 生成 RSA 密钥对
//    public static Map<String,String> generateKeyPair() {
//        try {
//            KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
//            keyPairGenerator.initialize(2048);
//
//            KeyPair keyPair = keyPairGenerator.generateKeyPair();
//            // 获取公钥和私钥
//            PrivateKey privateKey = keyPair.getPrivate();
//            PublicKey publicKey = keyPair.getPublic();
//
//            // Base64 编码输出密钥
//            String encodedPublicKey = Base64.getEncoder().encodeToString(publicKey.getEncoded());
//            String encodedPrivateKey = Base64.getEncoder().encodeToString(privateKey.getEncoded());
//
//            // 输出 Base64 编码后的密钥
//            System.out.println("公钥 (Base64): " + encodedPublicKey);
//            System.out.println("私钥 (Base64): " + encodedPrivateKey);
//
//            return Map.of("publicKey", encodedPublicKey, "privateKey", encodedPrivateKey);
//        } catch (NoSuchAlgorithmException e) {
//            throw new RuntimeException(e);
//        }
//    }

    // 将密钥从 Base64 字符串解码为 PrivateKey 对象
    public static PrivateKey decodePrivateKey(String privateKeyBase64) throws Exception {
        byte[] decodedKey = Base64.getDecoder().decode(privateKeyBase64);
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(decodedKey);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        return keyFactory.generatePrivate(keySpec);
    }

    // 将密钥从 Base64 字符串解码为 PublicKey 对象
    public static PublicKey decodePublicKey(String publicKeyBase64) throws Exception {
        byte[] decodedKey = Base64.getDecoder().decode(publicKeyBase64);
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(decodedKey);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        return keyFactory.generatePublic(keySpec);
    }

    // 将字节数组转换为 Base64 编码的字符串
    public static String encodeBase64(byte[] data) {
        return Base64.getEncoder().encodeToString(data);
    }

    // 使用私钥进行加密
    public static String encryptWithPrivateKey(String message, String privateKeyBase64) throws Exception {
        PrivateKey privateKey = decodePrivateKey(privateKeyBase64);

        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.ENCRYPT_MODE, privateKey);  // 使用私钥加密
        byte[] encryptedMessage = cipher.doFinal(message.getBytes());
        return encodeBase64(encryptedMessage);
    }

    // 使用公钥进行解密
    public static String decryptWithPublicKey(String encryptedMessageBase64, String publicKeyBase64) throws Exception {
        PublicKey publicKey = decodePublicKey(publicKeyBase64);

        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.DECRYPT_MODE, publicKey);  // 使用公钥解密
        byte[] encryptedMessage = Base64.getDecoder().decode(encryptedMessageBase64);
        byte[] decryptedMessage = cipher.doFinal(encryptedMessage);
        return new String(decryptedMessage);
    }

    // 使用公钥进行加密
    public static String encryptWithPublicKey(String message, String publicKeyBase64) throws Exception {
        PublicKey publicKey = decodePublicKey(publicKeyBase64);

        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.ENCRYPT_MODE, publicKey);  // 使用私钥加密
        byte[] encryptedMessage = cipher.doFinal(message.getBytes());
        return encodeBase64(encryptedMessage);
    }

    // 使用私钥进行解密
    public static String decryptWithPrivateKey(String encryptedMessageBase64, String privateKeyBase64) throws Exception {
        PrivateKey privateKey = decodePrivateKey(privateKeyBase64);

        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.DECRYPT_MODE, privateKey);  // 使用私钥解密
        byte[] encryptedMessage = Base64.getDecoder().decode(encryptedMessageBase64);
        byte[] decryptedMessage = cipher.doFinal(encryptedMessage);
        return new String(decryptedMessage);
    }

    // 使用私钥进行解密
    public static  byte[] decryptWithPrivateKey(byte[] encryptedMessage, String privateKeyBase64) throws Exception {
        PrivateKey privateKey = decodePrivateKey(privateKeyBase64);

        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.DECRYPT_MODE, privateKey);  // 使用私钥解密
        return cipher.doFinal(encryptedMessage);
    }

    // 检查私钥是否为 PKCS#8 格式
    public static boolean checkIfPrivateKeyIsPKCS8(String privateKeyBase64) {
        try {
            byte[] decodedKey = Base64.getDecoder().decode(privateKeyBase64);
            PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(decodedKey);
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            PrivateKey privateKey = keyFactory.generatePrivate(keySpec);

            // 如果没有抛出异常，说明私钥是 PKCS#8 格式
            return true;
        } catch (Exception e) {
            return false;
        }
    }


    // 公钥加密（混合加密）
    public static JSONObject hybridEncryptWithPublicKey(String plainText, String publicKeyBase64) throws Exception {
        // 1. 生成随机AES密钥 和 IV
        SecretKey secretKey = AESUtils.generateAESKey(256);  // 可以选择 128, 192 或 256 位
        IvParameterSpec iv = AESUtils.generateIV();

String AES_Key = "xISC8Lp/ZjFq4BSq0kHxdyowuc/2wu75I+C3a/pyMVQ=";
String ivSS = "3BuqT3Mru0kCFwqtghx44g==";
   secretKey = new javax.crypto.spec.SecretKeySpec(Base64.getDecoder().decode(AES_Key), "AES");
            iv = new IvParameterSpec(Base64.getDecoder().decode(ivSS));

        System.out.println("plainText: " + plainText);
        System.out.println("AES密钥: " + (secretKey.getEncoded()));
        System.out.println("IV: " + Base64.getEncoder().encodeToString(iv.getIV()));

        // 2. 用AES加密数据
        String encryptedData = AESUtils.encrypt(plainText, secretKey, iv);

        //3. 用RSA加密AES密钥
        String secretKeyBase64 = Base64.getEncoder().encodeToString(secretKey.getEncoded());
        String aesKey = encryptWithPublicKey(secretKeyBase64,publicKeyBase64);

        //4. 将IV转成字符串
        String ivStr = Base64.getEncoder().encodeToString(iv.getIV());

        System.out.println("加密AES密钥: " + aesKey);
        System.out.println("IV: " + ivStr);
        System.out.println("encryptedData: " + encryptedData);

        // 返回结果
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("iv", ivStr);
        jsonObject.put("encryptedKey", aesKey);
        jsonObject.put("encryptedData", encryptedData);

        System.out.println("返回结果: " + JSONUtil.toJsonStr(jsonObject));
        return jsonObject;
    }

    // 私钥加密（混合加密）
    public static JSONObject hybridEncryptWithPrivateKey(String plainText, String publicKeyBase64) throws Exception {
        // 1. 生成随机AES密钥 和 IV
        SecretKey secretKey = AESUtils.generateAESKey(256);  // 可以选择 128, 192 或 256 位
        IvParameterSpec iv = AESUtils.generateIV();

        // 2. 用AES加密数据
        String encryptedData = AESUtils.encrypt(plainText, secretKey, iv);

        //3. 用RSA加密AES密钥
        String secretKeyBase64 = Base64.getEncoder().encodeToString(secretKey.getEncoded());
        String aesKey = encryptWithPrivateKey(secretKeyBase64,publicKeyBase64);

        //4. 将IV转成字符串
        String ivStr = Base64.getEncoder().encodeToString(iv.getIV());


        // 返回结果
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("iv", ivStr);
        jsonObject.put("encryptedKey", aesKey);
        jsonObject.put("encryptedData", encryptedData);
        return jsonObject;
    }

    //公钥解密（混合解密）
    public static String hybridDecryptWithPublicKey(JSONObject encryptedData, String privateKeyBase64) throws Exception {
        // 1. 用RSA解密AES密钥
        String encryptedKey = encryptedData.getStr("encryptedKey");
        String aeskeyString = decryptWithPublicKey(encryptedKey,privateKeyBase64);

        //2. 用AES解密数据
        String ivStr = encryptedData.getStr("iv");
        IvParameterSpec iv = new IvParameterSpec(Base64.getDecoder().decode(ivStr));

        String encryptedDataStr = encryptedData.getStr("encryptedData");
        SecretKeySpec aesSecret = new SecretKeySpec(Base64.getDecoder().decode(aeskeyString),"AES");
        String res = AESUtils.decrypt(encryptedDataStr,aesSecret,iv);

        return res;
    }

    //私钥解密（混合解密）
    public static String hybridDecryptWithPrivateKey(JSONObject encryptedData, String privateKeyBase64) throws Exception {
        // 1. 用RSA解密AES密钥
        String encryptedKey = encryptedData.getStr("encryptedKey");
        String aeskeyString = decryptWithPrivateKey(encryptedKey,privateKeyBase64);

        //2. 用AES解密数据
        String ivStr = encryptedData.getStr("iv");
        IvParameterSpec iv = new IvParameterSpec(Base64.getDecoder().decode(ivStr));

        String encryptedDataStr = encryptedData.getStr("encryptedData");
        SecretKeySpec aesSecret = new SecretKeySpec(Base64.getDecoder().decode(aeskeyString),"AES");
        String res = AESUtils.decrypt(encryptedDataStr,aesSecret,iv);

        return res;
    }
}
