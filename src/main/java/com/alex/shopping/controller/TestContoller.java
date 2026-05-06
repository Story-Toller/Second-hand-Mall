package com.alex.shopping.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.sql.SQLOutput;
import java.util.*;


/**
 * @author story
 * @version 1.0
 * @date 27/03/2022 19:45
 */
@RestController
public class TestContoller {
    @GetMapping("/test")
    public String test(){return "test";}

    public static void main(String[] args) {

      Object o=new Object();

    }

    public static Integer[] sort(Integer[] numbers,boolean isDesc){
        if (isDesc){
            return Arrays.stream(numbers).sorted((x,y)->Integer.compare(y,x)).toArray(Integer[]::new);
        }
        return Arrays.stream(numbers).sorted((x,y)->Integer.compare(x,y)).toArray(Integer[]::new);
    }
}


