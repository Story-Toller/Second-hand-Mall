package com.alex.shopping.util;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * @author story
 * @version 1.0
 * @date 14/09/2021 21:08
 */
public class CookieUtils {
    public static final String DOMAIN="localhost";
    public static final int DEFAULT_AGE=60*60*24*365;

    /**
     * 设置cookie 有效期默认365day
     * @param key
     * @param value
     * @param response
     */
    public static void  setCookie(String key, String value, HttpServletResponse response){
        setCookie(key,value,DEFAULT_AGE,response);
    }

    /**
     * 设置cookie
     * @param key  关键字
     * @param value  值
     * @param age 有效期
     * @param response
     */
    public static void  setCookie(String key, String value, int age,HttpServletResponse response){
        Cookie cookie = new Cookie(key,value);
        cookie.setDomain(DOMAIN);
        cookie.setPath("/");
        cookie.setMaxAge(age);
        response.addCookie(cookie);
    }

    /**
     * 获取cookie
     * @param key
     * @param request
     * @return
     */
    public static Cookie getCookie(String key, HttpServletRequest request){
        if (request.getCookies()==null){
            return null;
        }
        for (Cookie cookie : request.getCookies()) {
            if (cookie.getName().equals(key)){
                return cookie;
            }
        }

        return null;
    }

    /**
     * 删除cookie
     * @param key
     * @param response
     */
    public static void deleteCookie(String key,HttpServletResponse response){
       setCookie(key,"",0,response);
    }
}
