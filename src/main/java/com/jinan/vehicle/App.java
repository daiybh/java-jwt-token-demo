package com.jinan.vehicle;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

import static com.jinan.vehicle.RSAUtils.encryptWithPublicKey;
import static com.jinan.vehicle.RSAUtils.hybridDecryptWithPublicKey;

/**
 * Hello world!
 *
 */
public class App {
    public static void main(String[] args) {
        System.out.println("xxxxx Hello World!");

        // 从监管端获取的认证信息（示例值）
        String appKey = "4Wg8Qrnn";
        String appSecret = "aaf805ea1db2c6e8e0421009329bc95224190039";
        String publicKey = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEApT8diL98JFGXgE3svYCVBhNRxWDKUMJvkWqR3ELIHaW5KkLgSc01RJ6MMfE58XJF1O0jg1td+PXE3QYInh5BH5zVltNcgwK20/ZaSYBlJMWVsOzg6FpLuUN0bu4KRLFZdnCY3QW9tAyoAF6cbMx6WjoxTgfmLMNHTouMopnZSDLEJeWCOSklqW7JBWRtNgRvqeXlfC8O1L8eQHAUtj57t33PLs/HMTWWV1bSPEUHnH6ecUzv/Y1ZOsIS2zdnviwogmTjTMlA+Vwlj6CaERWT8gZd5KRfD9GOIH/xdDJOWueu46LQv2D2kV/t/vq+SvUH1Y/MhnwZiNyG1oTmH9qhLwIDAQAB";

        System.out.println("=== 济南市重点用车单位 JWT Token 生成演示 ===");

        try {
           /* // 1. 生成 JWT Token
            String jwtToken = JwtTokenGenerator.generateJwtTokenWithCurrentTime(appSecret, appKey);
            System.out.println("生成的 JWT Token:");
            System.out.println(jwtToken);
            System.out.println();

            String jwtTokenX = JwtTokenGenerator.generateJwtTokenWithCurrentTimeX(appSecret, appKey);
            System.out.println("XXX生成的 JWT Token:");
            System.out.println(jwtTokenX);
            System.out.println();*/

            String jwtTokenD = getAppKeyToken(appSecret, appKey, System.currentTimeMillis() + "");
            System.out.println("DDD生成的 JWT Token:");
            System.out.println(jwtTokenD);
            System.out.println();


            HashMap<String, Object> data = new HashMap<>();
            data.put("enterpriseNumber", "913701260761536797001P");
            data.put("enterpriseName", "山东叶华纸制品包装有限公司");
            data.put("enterpriseCreditCode", "913701260761536797");
            data.put("industry", "95");
            data.put("industryBranches", "39");
            data.put("performanceType", "1");
            data.put("productionAreaId", "370102");
            data.put("productionAddress", "商河县经开区汇源街37号");
            data.put("longitude", 117.139707);
            data.put("latitude", 37.150797);
            data.put("legalPersonName", "应文军");
            data.put("handlerName", "汝超");
            data.put("handlerPhoneNumber", "18354151166");
            data.put("cargoEntranceExitCount", "1");
            data.put("gateCount", "1");
            data.put("transportVehicleCount", "20");
            data.put("onSiteTransportVehicleCount", "0");
            data.put("nonRoadMobileMachineryCount", "0");
            data.put("uploadTime", System.currentTimeMillis());

            JSONObject params = RSAUtils.hybridEncryptWithPublicKey(JSONUtil.toJsonStr(data), publicKey);
            HttpRequest httpRequest = HttpUtil.createPost("https://test.vacs.someray.com/api/open/v1/enterprise/save");
            String respStr = httpRequest.auth(jwtTokenD).body(JSONUtil.toJsonStr(params)).timeout(6000).execute().body();
            JSONObject respJson = JSONUtil.parseObj(respStr);
            String decryptData = hybridDecryptWithPublicKey(respJson, publicKey);
            System.out.println(decryptData);
        } catch (Exception e) {
            System.err.println("发生错误: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static String getAppKeyToken(String appSecret, String appKey, String timeStamp) { //  定义要包含在 token  中的用户信息
        Map<String, Object> userPayload = new HashMap<>();

        userPayload.put("iss", appKey);

        userPayload.put("iat", timeStamp);
        SignatureAlgorithm alg = SignatureAlgorithm.HS256;
        //  生成 token
        String token = Jwts.builder()
                .setClaims(userPayload)
                .signWith(alg, appSecret)
                .compact();
        return token;
    }


}
