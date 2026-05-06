package com.alex.shopping.controller;

import com.alex.shopping.pojo.SysOrder;
import com.alex.shopping.pojo.User;
import com.alex.shopping.response.Result;
import com.alex.shopping.service.OrderService;
import com.alex.shopping.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Date;

@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    private UserService userService;

    @Autowired
    private OrderService orderService;

    @GetMapping("/init")
    public void init(){
        userService.init();
    }

    /**
     * 获取图灵验证码
     * 有效时长10分钟
     * @param captchaKey 长度不低于13的key保证用户唯一
     * @param response 返回图片流
     * @return
     */
    @GetMapping("/captcha")
    public void getCaptcha(@RequestParam("captchaKey")String captchaKey, HttpServletResponse response){
        try {
            userService.createCaptcha(captchaKey,response);
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    @GetMapping("/buyer/index")
    public Result getBuyerIndex(){
        return orderService.getBuyerIndex();
    }

    @GetMapping("/business/index")
    public Result getBusinessIndex(){
        return userService.getBusinessIndex();
    }

    @GetMapping("/admin/index")
    public Result getAdminIndex(){
        return userService.getAdminIndex();
    }

    /**
     * 登录
     * @param user 用户
     * @param code  验证码
     * @param captchaKey  验证码标识
     * @param response
     * @return
     */
    @PostMapping("/{captchaKey}/{code}")
    public Result login(@RequestBody User user, @PathVariable("code") String code, @PathVariable String captchaKey, HttpServletResponse response){
        return userService.login(user,code,captchaKey,response);
    }

    /**
     * 注册
     * @param code 邮箱验证码
     * @param user
     * @return
     */
    @PostMapping("/register/{code}")
    public Result register(@PathVariable("code")String code,@RequestBody User user){

        return userService.register(code,user);
    }
    /**
     * 发送邮件
     * 有效期3分钟
     * @param email
     * @return
     */
    @GetMapping("/verify_code")
    public Result sendEmail(@RequestParam String email, HttpServletRequest request){
        return userService.sendEmail(email,request);
    }

    /**
     * 退出登录
     * @return
     */
    @DeleteMapping("/exit")
    public Result exit(){
        return userService.exit();
    }

    /**
     * 检查当前登录
     * @return
     */
    @GetMapping("/check_token")
    public Result checkToken(){
        return userService.checkToken();
    }

    @GetMapping("/info")
    public Result getUserForLogin(){
        return userService.getUserForLogin();
    }

    @PostMapping("/update")
    public Result updateUser(@RequestBody User user){
        return userService.updateUser(user);
    }

    /**
     * 获取用户信息
     * @return
     */
    @GetMapping("/list/{page}/{size}")
    public Result listUsers(@PathVariable("page")int page,@PathVariable("size")int size,
                            @RequestParam(value = "userName",required = false)String userName,
                            @RequestParam(value = "email",required = false)String email){
        return userService.listUsers(page,size,userName,email);
    }

    /**
     * 封禁用户
     * @param email
     * @return
     */
    @PostMapping("/ban/{email}")
    public Result banUserByEmail(@PathVariable("email") String email){
        return userService.banUserByEmail(email);
    }

    /**
     * 解禁用户
     * @param email
     * @return
     */
    @PostMapping("/removeBan/{email}")
    public Result removeBanUserByEmail(@PathVariable("email") String email){
        return userService.removeBanUserByEmail(email);
    }

    @PutMapping("/reset/{email}")
    public Result resetPassword(@PathVariable("email")String email){
        return userService.resetPassword(email);
    }

    @PostMapping("/buyer/statistic/{start}/{end}")
    public Result buyerStatistic(@PathVariable("start")Date start,@PathVariable("end")Date end){
        System.out.println("start:"+start.toString());
        System.out.println("end:"+end.toString());
        return userService.buyerStatistic(start,end);
    }

    @PostMapping("/business/statistic/{start}/{end}")
    public Result businessStatistic(@PathVariable("start")Date start,@PathVariable("end")Date end){
        System.out.println("start:"+start.toString());
        System.out.println("end:"+end.toString());
        return userService.busniessStatistic(start,end);
    }
    @PostMapping("/business/statistic/product/{start}/{end}")
    public Result businessStatisticToProduct(@PathVariable("start")Date start,@PathVariable("end")Date end){
        return userService.busniessStatisticToProduct(start,end);
    }

    @PostMapping("/deposit")
    public Result deposit(@RequestBody BigDecimal depositNumber){
        return userService.deposit(depositNumber);
    }

    @PutMapping("/password")
    public Result updatePassword(@RequestBody String password){
        return userService.updatePassword(password);
    }
}
