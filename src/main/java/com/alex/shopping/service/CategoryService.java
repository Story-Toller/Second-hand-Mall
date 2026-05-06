package com.alex.shopping.service;

import com.alex.shopping.pojo.Category;
import com.alex.shopping.response.Result;

public interface CategoryService {
    Result listCategoryAdmin();

    Result addCategory(Category category);

    Result deleteCategory(String categoryId);

    Result updateCategory(Category category);

    Result listCategoryBusiness();

    Result getRecommendCategories();
}
