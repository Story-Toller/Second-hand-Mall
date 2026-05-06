package com.alex.shopping.util;

import java.util.Scanner;
import java.util.Stack;

public class Main {
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        String s=in.nextLine();
        Stack<Integer> stack=new Stack<>();
        int length=0;
        for (int i=0,start=0;i<s.length();i++){
            if (s.charAt(i)=='('){
                stack.add(i);
            }else {
                if (!stack.isEmpty()){
                    stack.pop();
                    if (stack.isEmpty()){
                        length=Math.max(length,i-start+1);
                    }else {
                        length=Math.max(length,i-stack.peek());
                    }
                }else {
                    start=i+1;
                }
            }
        }
        System.out.println(length);
    }
}
