package com.alex.shopping.service.impl;

import com.alex.shopping.mapper.OrderMapper;
import com.alex.shopping.mapper.ProductMapper;
import com.alex.shopping.mapper.UserMapper;
import com.alex.shopping.pojo.SysOrder;
import com.alex.shopping.pojo.Product;
import com.alex.shopping.pojo.User;
import com.alex.shopping.response.Result;
import com.alex.shopping.service.OrderService;
import com.alex.shopping.service.UserService;
import com.alex.shopping.util.Constants;
import com.alex.shopping.util.Utils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private UserService userService;
    @Autowired
    private UserMapper userMapper;
    @Override
    public Result createOrder(String productId, int num) {
        if (!userService.isBuyerLogin()){
            return Result.FAILED("请登录");
        }

        if(num<=0){
            return Result.FAILED("数量必须>0");
        }

        Product product = productMapper.selectById(productId);
        if (product==null){
            return Result.FAILED("不存在该产品");
        }

        //库存检查
        if (product.getStock()-num<0){
            return Result.FAILED("库存不足");
        }

        //余额检查
        User loginUser = userService.getLoginUser();
        User buyer = userMapper.selectById(loginUser.getUserId());
        if (product.getPrice().multiply(new BigDecimal(num)).subtract(buyer.getBalance()).compareTo(BigDecimal.ZERO)>0){
            return Result.FAILED("余额不足，请充值");
        }

        //快递地址检查
        if (Utils.isNull(buyer.getAddress())){
            return Result.FAILED("请完善收获地址");
        }
        //更新库存
        product.setStock(product.getStock()-num);
        product.setSold(product.getSold()+num);
        productMapper.updateById(product);




        SysOrder order=new SysOrder();
        order.setStatus(Constants.OrderStatus.BUY);
        order.setNumber(num);
        order.setProductId(productId);
        order.setCost(product.getPrice().multiply(new BigDecimal(num)));
        order.setCreateTime(new Date());
        order.setBuyerId(userService.getLoginUser().getUserId());
        order.setBusinessId(product.getUserId());

        //更新余额
        buyer.setBalance(buyer.getBalance().subtract(order.getCost()));
        userMapper.updateById(buyer);

        int insert = orderMapper.insert(order);
        if (insert>0){
            return Result.SUCCESS("创建订单成功");
        }

        return Result.FAILED("创建订单失败");

    }

    @Override
    public Result getBuyerOrder(int page, int size) {
        if (!userService.isBuyerLogin()) {
            return Result.FAILED("请登录");
        }
        Page<SysOrder> page1=new Page<>(page,size);
        QueryWrapper<SysOrder> wrapper=new QueryWrapper<>();
        wrapper.orderByDesc("create_time");
        wrapper.eq("buyer_id",userService.getLoginUser().getUserId());
        Page<SysOrder> sysOrderPage = orderMapper.selectPage(page1, wrapper);
        Page<HashMap<String,String>> response=new Page<>();
        response.setSize(sysOrderPage.getSize());
        response.setTotal(sysOrderPage.getTotal());
        response.setCurrent(response.getCurrent());
        List<HashMap<String,String>> list=new ArrayList<>();
        sysOrderPage.getRecords().forEach(x->{
            HashMap<String,String> map=new HashMap();
            map.put("orderId",x.getOrderId());
            map.put("productName",productMapper.selectById(x.getProductId()).getName());
            map.put("transportNum",x.getTransportNum());
            map.put("status",String.valueOf(x.getStatus()));
            map.put("createTime",x.getCreateTime().toString());
            map.put("number",String.valueOf(x.getNumber()));
            map.put("cost",String.valueOf(x.getCost()));
            list.add(map);
        });
        response.setRecords(list);
        return Result.SUCCESS("获取成功").setData(response);
    }

    @Override
    public Result cancelOrder(String orderId) {
        if (!userService.isBuyerLogin()) {
            return Result.FAILED("请登录");
        }

        SysOrder sysOrder = orderMapper.selectById(orderId);
        if (sysOrder==null){
            return Result.FAILED("不存在该订单");
        }

        if (sysOrder.getStatus()!=Constants.OrderStatus.BUY){
            return Result.FAILED("该状态下不可取消");
        }

        //取消订单
        sysOrder.setStatus(Constants.OrderStatus.FAILED);

        //回退价格
        User user = userService.getUserByEmail(userService.getLoginUser().getEmail());
        user.setBalance(user.getBalance().add(sysOrder.getCost()));

        //返回库存
        Product product = productMapper.selectById(sysOrder.getProductId());
        product.setSold(product.getSold()-sysOrder.getNumber());
        product.setStock(product.getStock()+sysOrder.getNumber());

        productMapper.updateById(product);
        userMapper.updateById(user);
        orderMapper.updateById(sysOrder);
        return Result.SUCCESS("退订成功");
    }

    @Override
    public Result getBusinessOrder(int page, int size) {
        if (!userService.isBusinessLogin()) {
            return Result.FAILED("请登录");
        }

        Page<SysOrder> page1=new Page<>(page,size);
        QueryWrapper<SysOrder> wrapper=new QueryWrapper<>();
        wrapper.orderByAsc("status");
        wrapper.orderByDesc("create_time");
        wrapper.eq("business_id",userService.getLoginUser().getUserId());
        Page<SysOrder> sysOrderPage = orderMapper.selectPage(page1, wrapper);
        Page<HashMap<String,String>> response=new Page<>();
        response.setSize(sysOrderPage.getSize());
        response.setTotal(sysOrderPage.getTotal());
        response.setCurrent(response.getCurrent());
        List<HashMap<String,String>> list=new ArrayList<>();
        sysOrderPage.getRecords().forEach(x->{
            HashMap<String,String> map=new HashMap();
            map.put("orderId",x.getOrderId());
            map.put("productName",productMapper.selectById(x.getProductId()).getName());
            map.put("transportNum",x.getTransportNum());
            map.put("status",String.valueOf(x.getStatus()));
            map.put("createTime",x.getCreateTime().toString());
            map.put("number",String.valueOf(x.getNumber()));
            map.put("cost",String.valueOf(x.getCost()));
            list.add(map);
        });
        response.setRecords(list);
        return Result.SUCCESS("获取成功").setData(response);
    }

    @Override
    public Result transport(String transportNum, String orderId) {
        if (!userService.isBusinessLogin()) {
            return Result.FAILED("请登录");
        }

        SysOrder sysOrder = orderMapper.selectById(orderId);
        if (sysOrder==null){
            return Result.FAILED("不存在该订单");
        }

        if (!sysOrder.getBusinessId().equals(userService.getLoginUser().getUserId())){
            return Result.FAILED("权限不够");
        }

        if (sysOrder.getStatus()!=Constants.OrderStatus.BUY&&sysOrder.getStatus()!=Constants.OrderStatus.TRANSPORT){
            return Result.FAILED("该状态下不能发货");
        }
        sysOrder.setTransportNum(transportNum);
        sysOrder.setStatus(Constants.OrderStatus.TRANSPORT);
        orderMapper.updateById(sysOrder);
        return Result.SUCCESS("发货成功");
    }

    @Override
    public Result getBuyerIndex() {
        if (!userService.isBuyerLogin()) {
            return Result.FAILED("请登录");
        }

        User loginUser = userService.getLoginUser();
        QueryWrapper<SysOrder> wrapper=new QueryWrapper<>();
        wrapper.eq("buyer_id",loginUser.getUserId());
        List<SysOrder> sysOrders = orderMapper.selectList(wrapper);
        int allOrder=0;
        int buyOrder=0;
        int transportOrder=0;
        int finishedOrder=0;
        for (SysOrder order:sysOrders){
            allOrder++;
            if (order.getStatus()==Constants.OrderStatus.BUY){
                buyOrder++;
            }else if (order.getStatus()==Constants.OrderStatus.TRANSPORT){
                transportOrder++;
            }else if (order.getStatus()==Constants.OrderStatus.FINISHED){
                finishedOrder++;
            }
        }
        HashMap<String,Integer> map=new HashMap<>();
        map.put("allOrder",allOrder);
        map.put("buyOrder",buyOrder);
        map.put("transportOrder",transportOrder);
        map.put("finishedOrder",finishedOrder);
        return Result.SUCCESS("获取成功").setData(map);
    }

    @Override
    public Result getAddress(String orderId) {
        if (userService.getLoginUser()==null){
            return Result.FAILED("请登录");
        }

        SysOrder order = orderMapper.selectById(orderId);
        User user = userMapper.selectById(order.getBuyerId());
        return Result.SUCCESS().setData(user.getAddress());
    }

    @Override
    public Result finishedOrder(String orderId) {
        if (!userService.isBuyerLogin()){
            return Result.FAILED("未授权");
        }

        SysOrder order = orderMapper.selectById(orderId);

        order.setStatus(Constants.OrderStatus.FINISHED);
        User user = userMapper.selectById(order.getBusinessId());
        user.setBalance(user.getBalance().add(order.getCost()));

        orderMapper.updateById(order);
        userMapper.updateById(user);
        return Result.SUCCESS("完成");
    }
}
