package com.alex.shopping.util;

import com.alex.shopping.pojo.User;
import io.jsonwebtoken.Claims;

import java.util.HashMap;
import java.util.Map;

/**
 * @author story
 * @version 1.0
 * @date 14/09/2021 21:26
 */
public class ClaimUtils {
    public static final String USERID="id";
    public static final String USERNAME="userName";
    public static final String ROLES="roles";
    public static final String IMAGEURL="imageUrl";
    public static final String STATUS="status";
    public static final String EMAIL ="email";
    public static Map<String,Object> userToClaim(User user){
        Map<String,Object> claims=new HashMap<>();
        claims.put(USERID,user.getUserId());
        claims.put(USERNAME,user.getUserName());
        claims.put(ROLES,user.getRoles());
        claims.put(STATUS,user.getStatus());
        claims.put(EMAIL,user.getEmail());
        claims.put(IMAGEURL,user.getImageUrl());
        return claims;
    }

    public static User claimToUser(Claims claims){
        User user=new User();
        user.setUserId((String) claims.get(USERID));
        user.setUserName((String) claims.get(USERNAME));
        user.setRoles((Integer) claims.get(ROLES));
        user.setStatus((Integer) claims.get(STATUS));
        user.setEmail((String) claims.get(EMAIL));
        user.setImageUrl((String) claims.get(IMAGEURL));
        return user;
    }
}
