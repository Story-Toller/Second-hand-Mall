package com.alex.shopping.mapper;

import com.alex.shopping.pojo.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;

@SpringBootTest
public class UserMapperTest {
    @Autowired
    UserMapper userMapper;

    public static void main(String[] args) {
        BigDecimal x=new BigDecimal(187.2);
        BigDecimal y=new BigDecimal(183.3);
        BigDecimal subtract = x.subtract(y);
        System.out.println(subtract.setScale(2, RoundingMode.HALF_UP));
    }
    @Test
    public void test(){

        User user=new User();
//        user.setId("2");
        user.setBalance(new BigDecimal("1.25"));
        user.setPassword("2");
        user.setAddress("2");
        user.setEmail("2");
        user.setMobile("2");
        user.setUserName("2");
        user.setStatus(2);
        user.setIdentityCode("2");
        user.setCreateTime(new Date());
        userMapper.insert(user);
    }

    @Test
    public void test1(){
        userMapper.selectList(null).stream().forEach(System.out::println);
    }
}
