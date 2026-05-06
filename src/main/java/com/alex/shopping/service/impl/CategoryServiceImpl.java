package com.alex.shopping.service.impl;

import com.alex.shopping.mapper.CategoryMapper;
import com.alex.shopping.pojo.Category;
import com.alex.shopping.response.Result;
import com.alex.shopping.service.CategoryService;
import com.alex.shopping.util.Constants;
import com.alex.shopping.util.Utils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@Service
@Transactional
public class CategoryServiceImpl implements CategoryService {
    @Autowired
    private CategoryMapper categoryMapper;
    /**
     * 管理员获取分类
     * @return
     */
    @Override
    public Result listCategoryAdmin() {
        List<Category> categories = categoryMapper.selectList(null);
        return Result.SUCCESS("获取成功").setData(categories);
    }

    @Override
    public Result addCategory(Category category) {
        QueryWrapper<Category> wrapper=new QueryWrapper<>();
        wrapper.eq("name",category.getName());
        Category category1 = categoryMapper.selectOne(wrapper);
        if (category1 == null){
            categoryMapper.insert(category);
            return Result.SUCCESS("添加成功");
        }
        return Result.FAILED("添加失败，分类名重复");
    }

    @Override
    public Result deleteCategory(String categoryId) {
        int num = categoryMapper.deleteById(categoryId);
        if (num >0){
            return Result.SUCCESS("删除成功");
        }
        return Result.FAILED("删除失败");
    }

    @Override
    public Result updateCategory(Category category) {
        if (Utils.isNull(category.getCategoryId())){
            return Result.FAILED("更新失败");
        }
        categoryMapper.updateById(category);
        return Result.SUCCESS("更新成功");
    }

    @Override
    public Result listCategoryBusiness() {
        QueryWrapper<Category> wrapper=new QueryWrapper<>();
        wrapper.eq("show_status", Constants.CategoryStatus.NORMAL);
        List<Category> categories = categoryMapper.selectList(wrapper);
        List<HashMap<String,String>> response=new ArrayList<>();
        categories.forEach(x->{
            HashMap<String,String> map=new HashMap<>();
            map.put("categoryId", x.getCategoryId());
            map.put("value", x.getName()+"("+x.getProductUnit()+")");
            response.add(map);
        });
        return Result.SUCCESS("获取成功").setData(response);
    }

    @Override
    public Result getRecommendCategories() {
        QueryWrapper<Category> wrapper=new QueryWrapper<>();
        wrapper.eq("show_status",Constants.CategoryStatus.NORMAL);
        wrapper.eq("nav_status",Constants.CategoryStatus.NORMAL);
        wrapper.last("limit 10");
        List<Category> categories = categoryMapper.selectList(wrapper);
        return Result.SUCCESS("获取成功").setData(categories);
    }
}
