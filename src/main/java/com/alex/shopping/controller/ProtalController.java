package com.alex.shopping.controller;

import com.alex.shopping.response.Result;
import com.alex.shopping.service.CategoryService;
import com.alex.shopping.service.NoticeService;
import com.alex.shopping.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.xml.crypto.Data;
import java.util.Date;

@RestController
@RequestMapping("/protal")
public class ProtalController {

    @Autowired
    private CategoryService categoryService;
    @Autowired
    private NoticeService noticeService;
    @Autowired
    private ProductService productService;
    /**
     * 获取推荐分类
     * @return
     */
    @GetMapping("/recommend_categories")
    public Result getRecommendCategories(){
        return categoryService.getRecommendCategories();
    }

    /**
     * 获取最新公告
     * @return
     */
    @GetMapping("/recommend_notice")
    public Result getRecommendNotice(){
        return noticeService.getRecommendNotice();
    }

    @GetMapping("/products/{page}/{size}")
    public Result getProducts(@PathVariable("page")int page, @PathVariable("size")int size,
                              @RequestParam(value = "productName",required = false)String productName){
        return productService.getProductsProtal(page,size,productName);
    }

    /**
     * 获取商品细节
     * @param productId
     * @return
     */
    @GetMapping("/product_detail/{productId}")
    public Result getProductDetailById(@PathVariable("productId")String productId){
        return productService.getProductDetailById(productId);
    }


    /**
     * 热销商品
     * @param page
     * @param size
     * @param start
     * @param end
     * @return
     */
    @GetMapping("/hotProduct/{page}/{size}/{start}/{end}")
    public Result hotProduct(@PathVariable("page")int page, @PathVariable("size")int size, @PathVariable("start") Date start,@PathVariable("end") Date end) {
        return productService.hotProduct(page,size,start,end);
    }

    @GetMapping("/category/search/{page}/{size}/{categoryId}/{way}")
    public Result categorySearch(@PathVariable("page")int page,@PathVariable("size")int size,@PathVariable("categoryId")String categoryId,@PathVariable("way")int way){
        return productService.categorySearch(page,size,categoryId,way);
    }

    @GetMapping("/notice/{page}/{size}")
    public Result getNotices(@PathVariable("page")int page,@PathVariable("size")int size){
        return noticeService.getNotice(page,size);

    }

    @GetMapping("/notice/{noticeId}")
    public Result getNoticeById(@PathVariable("noticeId")String noticeId){
        return noticeService.getNoticeById(noticeId);
    }
}
