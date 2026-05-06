package com.alex.shopping.util;

import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Utils {
    //邮箱正则表达式
    private static final String reg="^[A-Za-z\\d]+([-_.][A-Za-z\\d]+)*@([A-Za-z\\d]+[-.])+[A-Za-z\\d]{2,4}$";

    /**
     * 判断字符串是否为空
     * @param string
     * @return
     */
    public static boolean isNull(String string){
        if (string==null||"".equals(string)){
            return true;
        }
        return false;
    }

    /**
     * 验证邮箱完整性
     * @param email
     * @return
     */
    public static boolean isEmailAddress(String email){
        Pattern pattern=Pattern.compile(reg);
        Matcher matcher=pattern.matcher(email);

        return matcher.find();
    }

    /**
     * 生成随机字符串
     * @param length  随机字符串的个数
     * @return
     */
    public static String getRandomString(int length){
        String str="abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        Random random=new Random();
        StringBuffer sb=new StringBuffer();
        for(int i=0;i<length;i++){
            int number=random.nextInt(62);
            sb.append(str.charAt(number));
        }
        return sb.toString();
    }
}
