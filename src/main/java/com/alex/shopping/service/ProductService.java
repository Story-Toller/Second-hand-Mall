package com.alex.shopping.service;

import com.alex.shopping.pojo.Product;
import com.alex.shopping.response.Result;

import java.util.Date;

public interface ProductService {
    Result list();

    Result addProduct(Product product);

    Result updateProduct(Product product);


    Result deleteProductById(String productId);

    Result examineProductById(String productId);

    Result undoExamineProductById(String productId);

    Result addStock(String productId, int num);

    Result listAdmin(int page, int size, String name,String email);

    Result forceDown(String productId);

    Result listAdminExamine(int page, int size, String name, String email);

    Result examineOn(String productId);

    Result examineOff(String productId);

    Result getProductsProtal(int page, int size,String productName);

    Result getProductDetailById(String productId);

    Result hotProduct(int page, int size, Date start, Date end);

    Result categorySearch(int page,int size,String categoryId, int way);
}
