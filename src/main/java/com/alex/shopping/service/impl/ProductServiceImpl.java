package com.alex.shopping.service.impl;

import com.alex.shopping.mapper.CategoryMapper;
import com.alex.shopping.mapper.OrderMapper;
import com.alex.shopping.mapper.ProductMapper;
import com.alex.shopping.mapper.UserMapper;
import com.alex.shopping.pojo.Product;
import com.alex.shopping.pojo.SysOrder;
import com.alex.shopping.pojo.User;
import com.alex.shopping.response.Result;
import com.alex.shopping.service.OrderService;
import com.alex.shopping.service.ProductService;
import com.alex.shopping.service.UserService;
import com.alex.shopping.util.Constants;
import com.alex.shopping.util.Utils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.api.R;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {
    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private UserService userService;
    @Autowired
    private CategoryMapper categoryMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private OrderMapper orderMapper;
    @Override
    public Result list() {
        QueryWrapper<Product> wrapper=new QueryWrapper<>();
        //设置获取商品的人
        User loginUser = userService.getLoginUser();
        if (loginUser==null){
            return Result.FAILED("未登录");
        }
        wrapper.eq("user_id",loginUser.getUserId());

        List<Product> products = productMapper.selectList(wrapper);
        List<HashMap<String,String>> response=new ArrayList<>();
        products.forEach(x->{
            HashMap<String,String> map=new HashMap<>();
            map.put("productId",x.getProductId());
            map.put("name",x.getName());
            map.put("sold",String.valueOf(x.getSold()));
            map.put("stock",String.valueOf(x.getStock()));
            map.put("status",String.valueOf(x.getStatus()));
            map.put("description",x.getDescription());
            map.put("categoryName",categoryMapper.selectById(x.getCategoryId()).getName());
            map.put("imageUrl",x.getImageUrl());
            map.put("price",String.valueOf(x.getPrice()));
            response.add(map);
        });
        return Result.SUCCESS("获取成功").setData(response);
    }

    @Override
    public Result addProduct(Product product) {
        User loginUser = userService.getLoginUser();
        if (loginUser==null){
            return Result.FAILED("未登录");
        }
        product.setUserId(loginUser.getUserId());
        product.setSold(0);
        product.setStock(0);
        product.setStatus(Constants.ProductStatus.SHELVE);
        int insert = productMapper.insert(product);
        if (insert>0){
            return Result.SUCCESS("添加成功");
        }
        return Result.FAILED("添加失败");
    }

    @Override
    public Result updateProduct(Product product) {
        if (product.getStatus()==Constants.ProductStatus.SHELVING){
            return Result.FAILED("上架中不可更新信息");
        }
        if (product.getStatus()==Constants.ProductStatus.SHELVED){
            return Result.FAILED("上架后不可更新信息");
        }
        int i = productMapper.updateById(product);
        if (i>0){
            return Result.SUCCESS("更新成功");
        }
        return Result.FAILED("更新失败");
    }

    @Override
    public Result deleteProductById(String productId) {
        SysOrder order = orderMapper.selectOne(new QueryWrapper<SysOrder>().eq("product_id", productId));
        if (order!=null){
            return Result.FAILED("已有订单产生，不能删除");
        }

        int i = productMapper.deleteById(productId);
        if (i>0){
            return Result.SUCCESS("删除成功");
        }
        return Result.FAILED("删除失败");
    }

    @Override
    public Result examineProductById(String productId) {
        Product product = productMapper.selectById(productId);
        if (product==null||product.getStatus()!=Constants.ProductStatus.SHELVE){
            return Result.FAILED("商品上架失败");
        }
        //检查是否是自己的产品
        if (!checkUserProduct(product)){
            return Result.FAILED("权限不足");
        }
        product.setStatus(Constants.ProductStatus.SHELVING);
        productMapper.updateById(product);
        return Result.SUCCESS("申请上架成功");
    }

    @Override
    public Result undoExamineProductById(String productId) {
        Product product = productMapper.selectById(productId);
        if (product==null||product.getStatus()==Constants.ProductStatus.SHELVE){
            return Result.FAILED("下架失败");
        }
        //检查是否是自己的产品
        User loginUser = userService.getLoginUser();
        if (loginUser==null){
            return Result.FAILED("未登录");
        }

        //管理员不限制权限
        if (loginUser.getRoles()!=Constants.UserStatus.ADMIN){
            if (!checkUserProduct(product)){
                return Result.FAILED("权限不足");
            }
        }
        product.setStatus(Constants.ProductStatus.SHELVE);
        productMapper.updateById(product);
        return Result.SUCCESS("下架成功");
    }

    @Override
    public Result addStock(String productId, int num) {
        Product product = productMapper.selectById(productId);
        if (product==null){
            return Result.FAILED("添加库存失败");
        }
        if (!checkUserProduct(product)) {
            return Result.FAILED("权限不足");
        }
        if (product.getStatus()==Constants.ProductStatus.SHELVING){
            return Result.FAILED("上架中不可添加库存");
        }
        product.setStock(product.getStock()+num);
        productMapper.updateById(product);
        return Result.SUCCESS("添加库存成功");
    }

    @Override
    public Result listAdmin(int page, int size, String name,String email) {
        //检查登录是否是admin
        User loginUser = userService.getLoginUser();
        if (loginUser==null||loginUser.getRoles()!=Constants.UserStatus.ADMIN){
            return Result.FAILED("权限不足");
        }

        IPage<Product> productIPage=new Page<>(page,size);
        QueryWrapper<Product> wrapper=new QueryWrapper<>();
        if (!Utils.isNull(name)){
            wrapper.like("name",name);
        }

        if (!Utils.isNull(email)){
            User userByEmail = userService.getUserByEmail(email);
            if (userByEmail==null){
                return Result.FAILED("该用户不存在");
            }
            wrapper.eq("user_id",userByEmail.getUserId());

        }

        IPage<Product> productIPage1 = productMapper.selectPage(productIPage, wrapper);
        IPage<HashMap<String,String>> response=new Page<>();
        response.setPages(productIPage1.getPages());
        response.setCurrent(productIPage1.getCurrent());
        response.setSize(productIPage1.getSize());
        response.setTotal(productIPage1.getTotal());
        List<HashMap<String,String>> records=new ArrayList<>();
        productIPage1.getRecords().forEach(x->{
                HashMap<String,String> map=new HashMap<>();
                map.put("productId",x.getProductId());
                map.put("name",x.getName());
                map.put("sold",String.valueOf(x.getSold()));
                map.put("stock",String.valueOf(x.getStock()));
                map.put("status",String.valueOf(x.getStatus()));
                map.put("description",x.getDescription());
                map.put("categoryName",categoryMapper.selectById(x.getCategoryId()).getName());
                map.put("imageUrl",x.getImageUrl());
                map.put("price",String.valueOf(x.getPrice()));
                map.put("email",userMapper.selectById(x.getUserId()).getEmail());
                records.add(map);
        });
        response.setRecords(records);
        return Result.SUCCESS("获取成功").setData(response);
    }

    @Override
    public Result forceDown(String productId) {
        Product product = productMapper.selectById(productId);
        if (product==null){
            return Result.FAILED("下架失败");
        }

        product.setStatus(Constants.ProductStatus.FORCE_DOWN);
        productMapper.updateById(product);
        return Result.SUCCESS("强制下架成功");
    }

    @Override
    public Result listAdminExamine(int page, int size, String name, String email) {
        //检查登录是否是admin
        User loginUser = userService.getLoginUser();
        if (loginUser==null||loginUser.getRoles()!=Constants.UserStatus.ADMIN){
            return Result.FAILED("权限不足");
        }

        IPage<Product> productIPage=new Page<>(page,size);
        QueryWrapper<Product> wrapper=new QueryWrapper<>();
        if (!Utils.isNull(name)){
            wrapper.like("name",name);
        }

        if (!Utils.isNull(email)){
            User userByEmail = userService.getUserByEmail(email);
            if (userByEmail==null){
                return Result.FAILED("该用户不存在");
            }
            wrapper.eq("user_id",userByEmail.getUserId());

        }

        wrapper.eq("status",Constants.ProductStatus.SHELVING);
        IPage<Product> productIPage1 = productMapper.selectPage(productIPage, wrapper);
        IPage<HashMap<String,String>> response=new Page<>();
        response.setPages(productIPage1.getPages());
        response.setCurrent(productIPage1.getCurrent());
        response.setSize(productIPage1.getSize());
        response.setTotal(productIPage1.getTotal());
        List<HashMap<String,String>> records=new ArrayList<>();
        productIPage1.getRecords().forEach(x->{
            HashMap<String,String> map=new HashMap<>();
            map.put("productId",x.getProductId());
            map.put("name",x.getName());
            map.put("sold",String.valueOf(x.getSold()));
            map.put("stock",String.valueOf(x.getStock()));
            map.put("status",String.valueOf(x.getStatus()));
            map.put("description",x.getDescription());
            map.put("categoryName",categoryMapper.selectById(x.getCategoryId()).getName());
            map.put("imageUrl",x.getImageUrl());
            map.put("price",String.valueOf(x.getPrice()));
            map.put("email",userMapper.selectById(x.getUserId()).getEmail());
            records.add(map);
        });
        response.setRecords(records);
        return Result.SUCCESS("获取成功").setData(response);
    }

    @Override
    public Result examineOn(String productId) {
        if (updateStatus(productId, Constants.ProductStatus.SHELVED)) {
            return Result.SUCCESS("审核成功");
        }
        return Result.FAILED("审核失败");
    }
    private boolean updateStatus(String productId,int productStatus) {
        Product product = productMapper.selectById(productId);
        if (product==null){
            return false;
        }

        product.setStatus(productStatus);
        productMapper.updateById(product);
        return true;
    }

    @Override
    public Result examineOff(String productId) {
        if (updateStatus(productId, Constants.ProductStatus.SHELVE_FAILED)) {
            return Result.SUCCESS("审核成功");
        }
        return Result.FAILED("审核失败");
    }

    @Override
    public Result getProductsProtal(int page, int size, String productName) {
        Page<Product> productPage=new Page<>(page,size);
        QueryWrapper<Product> wrapper=new QueryWrapper<>();
        if (!Utils.isNull(productName)){
            wrapper.like("name",productName);
        }
        wrapper.eq("status",Constants.ProductStatus.SHELVED);
        Page<Product> selectPage = productMapper.selectPage(productPage, wrapper);
        return Result.SUCCESS().setData(selectPage);
    }

    @Override
    public Result getProductDetailById(String productId) {
        Product product = productMapper.selectById(productId);
        if (product==null){
            return Result.FAILED("获取失败，商品不存在");
        }

        return Result.SUCCESS("获取成功").setData(product);
    }

    @Override
    public Result hotProduct(int page, int size, Date start, Date end) {
        QueryWrapper<SysOrder> wrapper=new QueryWrapper<>();
        wrapper.select("product_id,sum(number) as counts");
        wrapper.ge("create_time",start);
        wrapper.le("create_time",end);
        wrapper.eq("status",Constants.OrderStatus.FINISHED);
        wrapper.groupBy("product_id");
        wrapper.orderByDesc("counts");
        wrapper.last("limit "+(page-1)*size+","+size);
        List<Map<String, Object>> maps = orderMapper.selectMaps(wrapper);

        if (maps==null){
            return Result.FAILED("暂无数据");
        }
        List<String> ids=new ArrayList<>();
        maps.stream().forEach(x->ids.add(x.get("product_id").toString()));
        List<Product> products = productMapper.selectBatchIds(ids);
        return Result.SUCCESS("获取成功").setData(products);
    }

    @Override
    public Result categorySearch(int page,int size,String categoryId, int way) {
        QueryWrapper<Product> wrapper=new QueryWrapper<>();
        wrapper.eq("category_id",categoryId);
        switch (way){
            case 0:break;
            case 1:wrapper.orderByDesc("sold");break;
            case 2:wrapper.orderByDesc("price");break;
            case 3:wrapper.orderByAsc("price");break;
        }
        Page<Product> iPage=new Page<>(page,size);
        Page<Product> productPage = productMapper.selectPage(iPage, wrapper);
        return Result.SUCCESS().setData(productPage);
    }

    private boolean checkUserProduct(Product product){
        User loginUser = userService.getLoginUser();
        if (loginUser==null){
            return false;
        }

        return loginUser.getUserId().equals(product.getUserId());
    }
}
