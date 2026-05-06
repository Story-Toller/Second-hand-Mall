package com.alex.shopping.service;

import com.alex.shopping.pojo.User;
import com.alex.shopping.response.Result;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class UserServiceTest {
    @Autowired
    UserService userService;
    @Test
    public void test(){
        User user=new User();
        user.setUserName("test");
        user.setRoles(1);
        user.setEmail("test@qq.com");
        user.setPassword("123456");

        Result register = userService.register("1234", user);
        System.out.println(register.toString());
    }

    @Test
    public void sendEamil(){
        String email="807982639@qq.com";
        System.out.println(userService.sendEmail(email, null).toString());
    }
}
