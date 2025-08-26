package com.jinan.vehicle;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;


public class AESUtils {

    // 生成 AES 密钥
    public static SecretKey generateAESKey(int keySize) throws NoSuchAlgorithmException {
        KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
        keyGenerator.init(keySize);  // 支持 128, 192, 256 位
        return keyGenerator.generateKey();
    }

    // 生成随机的 IV (初始化向量)
    public static IvParameterSpec generateIV() {
        byte[] iv = new byte[16]; // AES 的 IV 长度为 16 字节
        new SecureRandom().nextBytes(iv);
        return new IvParameterSpec(iv);
    }

    // AES 加密
    public static String encrypt(String plainText, SecretKey secretKey, IvParameterSpec iv) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, iv);
        byte[] encryptedBytes = cipher.doFinal(plainText.getBytes());
        return Base64.getEncoder().encodeToString(encryptedBytes);
    }

    // AES 解密
    public static String decrypt(String encryptedText, SecretKey secretKey, IvParameterSpec iv) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, secretKey, iv);
        byte[] decryptedBytes = cipher.doFinal(Base64.getDecoder().decode(encryptedText));
        return new String(decryptedBytes, StandardCharsets.UTF_8);
    }

    // 拼接 IV 和 AES 密钥
    public static String concatenateIVAndAESKey(IvParameterSpec iv, SecretKey aesKey) {
        byte[] ivBytes = iv.getIV();
        byte[] aesKeyBytes = aesKey.getEncoded();
        byte[] concatenated = new byte[ivBytes.length + aesKeyBytes.length];
        System.arraycopy(ivBytes, 0, concatenated, 0, ivBytes.length);
        System.arraycopy(aesKeyBytes, 0, concatenated, ivBytes.length, aesKeyBytes.length);
        return Base64.getEncoder().encodeToString(concatenated);
    }

    // 从拼接的 IV 和 AES 密钥中提取 IV 和 AES 密钥
    public static Map<String,Object> extractIVAndAESKey(String concatenatedBase64) {
        byte[] concatenated = Base64.getDecoder().decode(concatenatedBase64);
        byte[] ivBytes = new byte[16]; // AES IV 长度为 16 字节
        byte[] aesKeyBytes = new byte[concatenated.length - 16];

        System.arraycopy(concatenated, 0, ivBytes, 0, 16); // 提取 IV
        System.arraycopy(concatenated, 16, aesKeyBytes, 0, aesKeyBytes.length); // 提取 AES 密钥

        IvParameterSpec iv = new IvParameterSpec(ivBytes);
        SecretKey aesKey = new javax.crypto.spec.SecretKeySpec(aesKeyBytes, "AES");
        Map<String,Object> map = new HashMap<>();
        map.put("iv",iv);
        map.put("aesKey",aesKey);
        return map;
    }


    // 示例：加密解密测试
    public static void main(String[] args) {
        try {
            String plainText = "This is a secret message.";

            // 生成密钥和 IV
            SecretKey secretKey = generateAESKey(128);  // 可以选择 128, 192 或 256 位
            IvParameterSpec iv = generateIV();

            
String AES_Key = "xISC8Lp/ZjFq4BSq0kHxdyowuc/2wu75I+C3a/pyMVQ=";
String ivSS = "3BuqT3Mru0kCFwqtghx44g==";
            secretKey = new javax.crypto.spec.SecretKeySpec(Base64.getDecoder().decode(AES_Key), "AES");
            iv = new IvParameterSpec(Base64.getDecoder().decode(ivSS));

            // 加密
            String encryptedText = encrypt(plainText, secretKey, iv);
            System.out.println("Encrypted: " + encryptedText);

            String aes = concatenateIVAndAESKey(iv, secretKey);

            System.out.println("aes: " + aes);

            Map<String,Object> aesMap = extractIVAndAESKey(aes);

            // 解密
            String decryptedText = decrypt(encryptedText, (SecretKey) aesMap.get("aesKey"), (IvParameterSpec) aesMap.get("iv"));
            System.out.println("Decrypted: " + decryptedText);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

