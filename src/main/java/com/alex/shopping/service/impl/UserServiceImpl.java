package com.alex.shopping.service.impl;

import com.alex.shopping.mapper.OrderMapper;
import com.alex.shopping.mapper.ProductMapper;
import com.alex.shopping.mapper.UserMapper;
import com.alex.shopping.pojo.Product;
import com.alex.shopping.pojo.SysOrder;
import com.alex.shopping.pojo.User;
import com.alex.shopping.response.Result;
import com.alex.shopping.service.UserService;
import com.alex.shopping.util.*;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sun.corba.se.spi.ior.ObjectKey;
import com.wf.captcha.SpecCaptcha;
import com.wf.captcha.base.Captcha;
import io.swagger.models.auth.In;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
@Transactional
public class UserServiceImpl implements UserService {
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private AsyncTaskService asyncTaskService;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Value("${shopping.user.resetPassword}")
    private String resetPassword;

    @Override
    public void createCaptcha(String captchaKey, HttpServletResponse response) throws IOException {
        if (captchaKey.isEmpty()||captchaKey.length()<13){
            return;
        }
        String key = captchaKey;
        // 设置请求头为输出图片类型
        response.setContentType("image/gif");
        response.setHeader("Pragma", "No-cache");
        response.setHeader("Cache-Control", "no-cache");
        response.setDateHeader("Expires", 0);

        // 三个参数分别为宽、高、位数
        SpecCaptcha specCaptcha = new SpecCaptcha(130, 40, Constants.User.CODE_NUMBER);
        // 设置类型，纯数字、纯字母、字母数字混合
        specCaptcha.setCharType(Captcha.TYPE_DEFAULT);

        //存进redis 有效期10minutes
        redisUtil.set(Constants.User.KEY_CAPTCHA_PRE+key,specCaptcha.text().toLowerCase());
        log.info("captchaKey:"+ Constants.User.KEY_CAPTCHA_PRE+key);

        redisUtil.expire(Constants.User.KEY_CAPTCHA_PRE+key,10, TimeUnit.MINUTES);
        log.info("captchaValue:"+redisUtil.get(Constants.User.KEY_CAPTCHA_PRE+key));
        // 输出图片流
        specCaptcha.out(response.getOutputStream());
    }

    @Override
    public Result login(User user, String code, String captchaKey, HttpServletResponse response) {
        //获取redis的图灵验证码并进行比对
        String captchaM=redisUtil.get(Constants.User.KEY_CAPTCHA_PRE+captchaKey);
        if (!captchaM.equals(code.toLowerCase())){
            return Result.FAILED("登录失败,验证码错误!");
        }
        //判断用户名
        if(user.getEmail()==null){
            return  Result.FAILED("用户帐号不可以为空!");
        }
        //判断密码
        if (user.getPassword().isEmpty()){
            return  Result.FAILED("密码不可以为空");
        }
        //检查登录
        User userDB=getUserByEmail(user.getEmail());
        if (userDB==null) {
            return Result.FAILED("用户名或密码错误！");
        }
        //验证
        if (!MD5.test(user.getEmail(),user.getPassword(),userDB.getPassword())){
            return Result.FAILED("用户名或密码错误!");
        }
        //判断帐号状态是否正常
        if (userDB.getStatus()==1){
            return Result.FAILED("账户被封禁中！");
        }
        //生成token

        String token = JwtUtil.createToken(ClaimUtils.userToClaim(userDB));

        System.out.println("token ttl:"+JwtUtil.getTokenBody(token).getExpiration().toString());
        log.info("token ttl:"+JwtUtil.getTokenBody(token).getExpiration().toString());
        //md5加密
        String tokenKey= DigestUtils.md5DigestAsHex(token.getBytes());

        //将密文保存在redis里面有效期2小时
        redisUtil.setEx(Constants.User.KEY_TOKEN_PRE+tokenKey,token,2,TimeUnit.HOURS);
        //写入cookie
        CookieUtils.setCookie(Constants.User.COOKIE_KEY,tokenKey,response);

        return Result.SUCCESS("登录成功!").setData(String.valueOf(userDB.getRoles()));
    }

    @Override
    public Result register(String code, User user) {
        //1检查验证码是否正确
        String codeDB="1234";
        //String codeDB=redisUtil.get(Constants.User.KEY_EMAIL_CODE_PRE+user.getEmail());
        if (codeDB==null||!code.equals(codeDB)){
            Result.FAILED("邮箱验证码错误，请重新发送!");
        }

        //2查询用户是否重复
        User userDB = getUserByEmail(user.getEmail());
        if (userDB!=null){
            return Result.FAILED("用户已存在");
        }
        //3创建新用户
        User newUser=createNewUser(user);


        //保存db
        userMapper.insert(newUser);

        return Result.SUCCESS("创建成功");
    }

    @Override
    public Result sendEmail(String email, HttpServletRequest request) {
        //1防止暴力请求
        String remoteAddr=null;
        if (request!=null){
            remoteAddr = request.getRemoteAddr();
        }

        if (remoteAddr!=null){
            log.info("remoteAddr:"+remoteAddr);
            remoteAddr.replaceAll(":","-");
        }
        Integer ipSendTimes=null;
        if (redisUtil.get(Constants.User.KEY_EMAIL_IP_PRE+remoteAddr)!=null){
            ipSendTimes = Integer.valueOf(redisUtil.get(Constants.User.KEY_EMAIL_IP_PRE+remoteAddr));
            if (ipSendTimes>10){//ip地址暴力发送
                return Result.FAILED("发送邮箱验证码太频繁!请稍后再试");
            }
        }

        if (redisUtil.get(Constants.User.KEY_EMAIL_Addr_PRE+email)!=null){//邮箱地址重复发送
            return Result.FAILED("发送邮箱验证码太频繁!请稍后再试");
        }
        //2验证邮箱
        if (!Utils.isEmailAddress(email)) {
            return Result.FAILED("邮箱地址不正确!");
        }
        //3发送验证码
        String code=Utils.getRandomString(Constants.User.CODE_NUMBER);
        //异步发送邮件
        try {
            asyncTaskService.sendVerifyCode(email,code);
        } catch (Exception e) {
            return Result.FAILED("验证码发送失败，请稍后重试！");
        }
        //4保存记录
        //发送记录
        if (ipSendTimes==null){
            ipSendTimes=0;
        }
        ipSendTimes++;
        //ip 1小时更新
        redisUtil.setEx(Constants.User.KEY_EMAIL_IP_PRE+remoteAddr,ipSendTimes.toString(),1,TimeUnit.HOURS);
        //验证码有效期30分钟
        redisUtil.setEx(Constants.User.KEY_EMAIL_Addr_PRE+email,"sended",1,TimeUnit.MINUTES);

        //保存验证码 有效期10分钟
        redisUtil.setEx(Constants.User.KEY_EMAIL_CODE_PRE+email,code,10,TimeUnit.MINUTES);
        return Result.SUCCESS("验证码发送成功!");
    }

    @Override
    public User getLoginUser() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        HttpServletRequest request=attributes.getRequest();
        Cookie cookie = CookieUtils.getCookie(Constants.User.COOKIE_KEY, request);
        if (cookie==null){
            return null;
        }
        String tokenKey=cookie.getValue();
        String token=redisUtil.get(Constants.User.KEY_TOKEN_PRE+tokenKey);
        try {
            if (token!=null){//redis里未过期
                if (!JwtUtil.isExpiration(token)){//token也未过期
                    return ClaimUtils.claimToUser(JwtUtil.getTokenBody(token));
                }
            }
        }catch (Exception e){
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public Result exit() {
        User user = getLoginUser();
        if (user==null){
            return Result.FAILED("退出失败");
        }

        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        HttpServletResponse response=attributes.getResponse();
        CookieUtils.deleteCookie(Constants.User.COOKIE_KEY,response);
        return Result.SUCCESS("退出成功");
    }

    @Override
    public Result listUsers(int page, int size, String userName, String email) {
        Page<User> pageDB=new Page<>(page,size);
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        //条件查询
        if (userName!=null){
            wrapper.like("user_name",userName);
        }
        if (email!=null) {
            wrapper.like("email",email);
        }
        IPage<User> userPage = userMapper.selectPage(pageDB, wrapper);
        if (userPage.getRecords().size()==0){
            return Result.FAILED("无数据");
        }

        return Result.SUCCESS("获取成功").setData(userPage);
    }

    @Override
    public Result banUserByEmail(String email) {
        User user = getUserByEmail(email);
        if (user==null||user.getRoles()==0){
            return Result.FAILED("封禁失败");
        }

        user.setStatus(Constants.User.STATUS_ABNORMAL);
        userMapper.updateById(user);
        return Result.SUCCESS("封禁成功");
    }

    @Override
    public Result removeBanUserByEmail(String email) {
        User user = getUserByEmail(email);
        if (user==null){
            return Result.FAILED("解禁失败");
        }
        user.setStatus(Constants.User.STATUS_NORMAL);
        userMapper.updateById(user);
        return Result.SUCCESS("解禁成功");
    }

    @Override
    public Result resetPassword(String email) {
        User user = getUserByEmail(email);
        if (user==null){
            return Result.FAILED("重置失败");
        }

        user.setPassword(resetPassword);//需要加密
        userMapper.updateById(user);
        return Result.SUCCESS("重置成功！重置密码为"+resetPassword);
    }

    @Override
    public Result checkToken() {
        User loginUser = getLoginUser();
        if (loginUser==null){
            return Result.FAILED("未登录");
        }
        return Result.SUCCESS().setData(loginUser);
    }

    /**
     * 通过邮箱获取单个用户
     * @param email
     * @return
     */
    @Override
    public User getUserByEmail(String email){
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("email",email);
        return userMapper.selectOne(wrapper);
    }

    @Override
    public boolean isBuyerLogin() {
        User loginUser = getLoginUser();
        if (loginUser==null){
            return false;
        }

        if (loginUser.getRoles()!=Constants.UserStatus.BUYER){
            return false;
        }
        return true;
    }

    @Override
    public boolean isBusinessLogin() {
        User loginUser = getLoginUser();
        if (loginUser==null){
            return false;
        }

        if (loginUser.getRoles()!=Constants.UserStatus.BUSINESS){
            return false;
        }
        return true;
    }

    @Override
    public boolean isAdminLogin() {
        User loginUser = getLoginUser();
        if (loginUser==null){
            return false;
        }

        if (loginUser.getRoles()!=Constants.UserStatus.ADMIN){
            return false;
        }
        return true;
    }

    @Override
    public Result getBusinessIndex() {
        if (!isBusinessLogin()){
            return Result.FAILED("请登录");
        }

        User loginUser = getLoginUser();

        List<Product> products = productMapper.selectList(new QueryWrapper<Product>().eq("user_id", loginUser.getUserId()));
        List<SysOrder> orders = orderMapper.selectList(new QueryWrapper<SysOrder>().eq("business_id", loginUser.getUserId()));

        int allProducts=0;
        int soldProducts=0;
        int allOrders=0;
        int buyOrders=0;

        for (Product product:products){
            allProducts++;
            if (product.getStatus()==Constants.ProductStatus.SHELVED){
                soldProducts++;
            }
        }
        for (SysOrder order:orders){
            allOrders++;
            if (order.getStatus()==Constants.OrderStatus.BUY){
                buyOrders++;
            }
        }

        Map<String,Integer> map=new HashMap<>();
        map.put("allProducts",allProducts);
        map.put("soldProducts",soldProducts);
        map.put("allOrders",allOrders);
        map.put("buyOrders",buyOrders);

        return Result.SUCCESS("获取成功").setData(map);
    }

    @Override
    public Result getAdminIndex() {
        if (!isAdminLogin()){
            return Result.FAILED("请登录");
        }
        Integer users = userMapper.selectCount(null);
        Integer products = productMapper.selectCount(null);
        Integer orders = orderMapper.selectCount(null);

        Map<String, Integer> map=new HashMap<>();
        map.put("users",users);
        map.put("products",products);
        map.put("orders",orders);
        return Result.SUCCESS("获取成功").setData(map);
    }

    @Override
    public Result buyerStatistic(Date start, Date end) {
        if (!isBuyerLogin()) {
            return Result.FAILED("请登录");
        }

        QueryWrapper<SysOrder> wrapper=new QueryWrapper<>();
        wrapper.eq("buyer_id",getLoginUser().getUserId());
        wrapper.ge("create_time",start);
        wrapper.le("create_time",end);
        List<SysOrder> sysOrders = orderMapper.selectList(wrapper);
        BigDecimal allCost=new BigDecimal("0");
        int buyOrders=0;
        int transportOrders=0;
        int finishedOrders=0;
        int allOrders=0;
        for (SysOrder order : sysOrders) {
            allOrders++;
            if (order.getStatus()==Constants.OrderStatus.FAILED){
                continue;
            }

            if (order.getStatus()==Constants.OrderStatus.BUY){
                buyOrders++;
            }else if (order.getStatus()==Constants.OrderStatus.TRANSPORT){
                transportOrders++;
            }else if (order.getStatus()==Constants.OrderStatus.FINISHED){
                finishedOrders++;
            }
            allCost=allCost.add(order.getCost());
        }

        HashMap<String,Object> map=new HashMap<>();
        map.put("start",start);
        map.put("end",end);
        map.put("buyOrders",String.valueOf(buyOrders));
        map.put("allOrders",String.valueOf(allOrders));
        map.put("transportOrders",String.valueOf(transportOrders));
        map.put("finishedOrders",String.valueOf(finishedOrders));
        map.put("allCost",allCost.toString());

        ArrayList<HashMap<String,Object>> response = new ArrayList<>();
        response.add(map);
        return Result.SUCCESS("获取成功").setData(response);
    }

    @Override
    public Result busniessStatistic(Date start, Date end) {
        if (!isBusinessLogin()) {
            return Result.FAILED("请登录");
        }

        QueryWrapper<SysOrder> wrapper=new QueryWrapper<>();
        wrapper.eq("business_id",getLoginUser().getUserId());
        wrapper.ge("create_time",start);
        wrapper.le("create_time",end);
        List<SysOrder> sysOrders = orderMapper.selectList(wrapper);
        BigDecimal allCost=new BigDecimal("0");
        int buyOrders=0;
        int transportOrders=0;
        int finishedOrders=0;
        int allOrders=0;
        BigDecimal income=new BigDecimal("0");
        for (SysOrder order : sysOrders) {
            allOrders++;
            if (order.getStatus()==Constants.OrderStatus.FAILED){
                continue;
            }

            if (order.getStatus()==Constants.OrderStatus.BUY){
                buyOrders++;
            }else if (order.getStatus()==Constants.OrderStatus.TRANSPORT){
                transportOrders++;
            }else if (order.getStatus()==Constants.OrderStatus.FINISHED){
                finishedOrders++;
                income=income.add(order.getCost());
            }
            allCost=allCost.add(order.getCost());
        }

        HashMap<String,Object> map=new HashMap<>();
        map.put("start",start);
        map.put("end",end);
        map.put("buyOrders",String.valueOf(buyOrders));
        map.put("allOrders",String.valueOf(allOrders));
        map.put("transportOrders",String.valueOf(transportOrders));
        map.put("finishedOrders",String.valueOf(finishedOrders));
        map.put("allCost",allCost.toString());
        map.put("income",income);

        ArrayList<HashMap<String,Object>> response = new ArrayList<>();
        response.add(map);
        return Result.SUCCESS("获取成功").setData(response);
    }

    @Override
    public Result busniessStatisticToProduct(Date start, Date end) {
        if (!isBusinessLogin()) {
            return Result.FAILED("请登录");
        }

        QueryWrapper<SysOrder> wrapper=new QueryWrapper<>();
        wrapper.select("product_id,sum(number) as counts");
        wrapper.eq("business_id",getLoginUser().getUserId());
        wrapper.ge("create_time",start);
        wrapper.le("create_time",end);
        wrapper.eq("status",Constants.OrderStatus.FINISHED);
        wrapper.groupBy("product_id");
        wrapper.orderByDesc("counts");
        wrapper.last("limit 10");


        List<Map<String, Object>> maps = orderMapper.selectMaps(wrapper);

        if (maps==null){
            return Result.FAILED("暂无数据");
        }
        List<Map<String,Object>> response=new ArrayList<>();
        for (Map map:maps){
            Map<String, Object> count=new HashMap<>();

            count.put("start",start);
            count.put("end",end);
            Product product = productMapper.selectById(map.get("product_id").toString());
            count.put("productName",product.getName());
            count.put("stock",product.getStock());
            count.put("counts",map.get("counts"));
            response.add(count);
        }
        return Result.SUCCESS("获取成功").setData(response);
    }

    @Override
    public Result getUserForLogin() {
        User loginUser = getLoginUser();
        if (loginUser==null){
            return Result.FAILED("未登录");
        }
        return Result.SUCCESS().setData(userMapper.selectById(loginUser.getUserId()));
    }

    @Override
    public Result updateUser(User user) {
        User loginUser = getLoginUser();
        if (loginUser==null){
            return Result.FAILED("未登录");
        }

        if (!user.getUserId().equals(loginUser.getUserId())){
            return  Result.FAILED("权限不足");
        }

        userMapper.updateById(user);
        return Result.SUCCESS("更新成功");
    }

    @Override
    public void init() {
        User admin=new User();
        String email="admin@qq.com";
        admin.setEmail(email);
        String password="admin";
        String md5=MD5.md5(email,password);
        admin.setPassword(md5);
        admin.setRoles(0);
        admin.setUserName("admin");
        admin.setCreateTime(new Date());
        userMapper.insert(admin);
    }

    @Override
    public Result deposit(BigDecimal depositNumber) {
        User loginUser = getLoginUser();
        if (loginUser==null){
            return Result.FAILED("请登录");
        }

        User user = userMapper.selectById(loginUser.getUserId());
        user.setBalance(user.getBalance().add(depositNumber));
        userMapper.updateById(user);
        return Result.SUCCESS("充值成功");
    }

    @Override
    public Result updatePassword(String password) {
        User loginUser = getLoginUser();
        if (loginUser==null){
            return Result.FAILED("请登录");
        }

        User user = userMapper.selectById(loginUser.getUserId());
        user.setPassword(MD5.md5(user.getEmail(),password));
        userMapper.updateById(user);
        return Result.SUCCESS("更新成功");
    }


    /**
     * 创建新用户,并给非必要条件取默认值
     * @param user
     * @return
     */
    private User createNewUser(User user){
        User newUser=new User();
        newUser.setRoles(user.getRoles());
        newUser.setStatus(Constants.User.STATUS_NORMAL);
        newUser.setUserName(user.getUserName());
        newUser.setEmail(user.getEmail());
        newUser.setPassword(MD5.md5(user.getEmail(),user.getPassword()));
        newUser.setBalance(new BigDecimal("0"));
        newUser.setCreateTime(new Date());
        return newUser;
    }
}
