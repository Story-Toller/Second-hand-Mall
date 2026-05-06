package com.alex.shopping.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * @author story
 * @version 1.0
 * @date 27/03/2022 19:46
 */
@SpringBootTest
public class TestController {
    @Autowired
    TestContoller testContoller;
    @Test
    void test(){
        System.out.println(testContoller.test());
    }
}
