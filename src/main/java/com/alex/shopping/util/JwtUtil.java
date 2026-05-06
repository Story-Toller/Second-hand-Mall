package com.alex.shopping.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.util.Date;
import java.util.Map;

/**
 * @author story
 * @version 1.0
 * @date 13/09/2021 22:34
 */
public class JwtUtil {

    private static String secret="shopping_alex-";

    private static Long ttl= Long.valueOf(Constants.TimeValue.HOUR);//1小时

    /**
     * 创建token
     * @param claims
     * @return
     */
    public static String createToken(Map<String,Object> claims){
        return createToken(claims,ttl);
    }

    /**
     * 创建只带id和以秒为单位过期时间的token
     * @param userId
     * @param second
     * @return
     */
    public static String createRefreshToken(String userId, int second) {
        Long nowMillis=System.currentTimeMillis();
        Date now=new Date(nowMillis);
        JwtBuilder builder= Jwts.builder()
                .setId(userId)
                .setIssuedAt(now)
                .signWith(SignatureAlgorithm.HS256, secret);

        if (second>0){
            builder.setExpiration(new Date(nowMillis+(second*1000L)));
        }

        return builder.compact();
    }

    /**
     * 创建自定过期时间的token
     * @param claims
     * @param ttl
     * @return
     */
    public static String createToken(Map<String,Object> claims,Long ttl){
        Long nowMillis=System.currentTimeMillis();
        Date now=new Date(nowMillis);
        JwtBuilder builder= Jwts.builder()
                .setIssuedAt(now)
                .signWith(SignatureAlgorithm.HS256, secret);
        if (claims!=null){
            builder.setClaims(claims);
        }

        if (ttl>0){
            builder.setExpiration(new Date(nowMillis+ttl*1000));
        }

        return builder.compact();

    }

    /**
     * 从token中获取用户名
     * @param token
     * @return
     */
    public static String getUserNameFromToken(String token){
        return getTokenBody(token).getSubject();
    }


    /**
     *  是否已过期
     * @param token
     * @return
     */
    public static boolean isExpiration(String token){
        return getTokenBody(token).getExpiration().before(new Date());
    }


    /**
     * 获取token中的信息
     * @param token
     * @return
     */
    public static Claims getTokenBody(String token){
        return Jwts.parser()
                .setSigningKey(secret)
                .parseClaimsJws(token)
                .getBody();

    }


}
