package com.alex.shopping.controller;

import com.alex.shopping.pojo.Category;
import com.alex.shopping.response.Result;
import com.alex.shopping.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/category")
public class CategoryController {
    @Autowired
    CategoryService categoryService;

    /**
     * 获取所有分类
     * @return
     */
    @GetMapping("/list/admin")
    public Result listCategoryAdmin(){
        return categoryService.listCategoryAdmin();
    }

    /**
     * 商家获取分类
     * @return
     */
    @GetMapping("/list/business")
    public Result listCategoryBusiness(){
        return categoryService.listCategoryBusiness();
    }

    /**
     * 添加分类
     * @param category
     * @return
     */
    @PostMapping("/add")
    public Result addCategory(@RequestBody Category category){
        return categoryService.addCategory(category);
    }

    /**
     * 删除分类
     * @param categoryId
     * @return
     */
    @DeleteMapping("/delete/{categoryId}")
    public Result deleteCategory(@PathVariable("categoryId") String categoryId){
        return categoryService.deleteCategory(categoryId);
    }

    /**
     * 更新分类
     * @param category
     * @return
     */
    @PostMapping("/update")
    public Result updateCategory(@RequestBody Category category){
        return  categoryService.updateCategory(category);
    }
}
