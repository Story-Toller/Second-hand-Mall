package com.alex.shopping.controller;

import com.alex.shopping.pojo.Product;
import com.alex.shopping.response.Result;
import com.alex.shopping.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/product")
public class ProductController {
    @Autowired
    private ProductService productService;

    /**
     * 获取商品
     * @return
     */
    @GetMapping("/list")
    public Result list(){
        return productService.list();
    }


    /**
     * 管理员获取商品信息
     * @param page
     * @param size
     * @param name
     * @return
     */
    @GetMapping("/list/admin/{page}/{size}")
    public Result listAdmin(@PathVariable("page") int page,@PathVariable("size")int size,
                            @RequestParam(value = "name",required = false)String name,
                            @RequestParam(value="email",required=false)String email){
        return  productService.listAdmin(page,size,name,email);
    }
    /**
     * 管理员获取审核商品信息
     * @param page
     * @param size
     * @param name
     * @return
     */
    @GetMapping("/list/examine/{page}/{size}")
    public Result listAdminExamine(@PathVariable("page") int page,@PathVariable("size")int size,
                            @RequestParam(value = "name",required = false)String name,
                            @RequestParam(value="email",required=false)String email){
        return  productService.listAdminExamine(page,size,name,email);
    }

    /**
     * 强制下架商品
     * @param productId
     * @return
     */
    @PutMapping("/force/{productId}")
    public Result forceDown(@PathVariable("productId")String productId){
        return productService.forceDown(productId);
    }

    /**
     * 审核通过
     * @param productId
     * @return
     */
    @PostMapping("/examine_on/{productId}")
    public Result examineOn(@PathVariable("productId")String productId){
        return productService.examineOn(productId);
    }

    /**
     * 审核失败
     * @param productId
     * @return
     */
    @PostMapping("/examine_off/{productId}")
    public Result examineOff(@PathVariable("productId")String productId){
        return productService.examineOff(productId);
    }
    /**
     * 添加产品
     * @param product
     * @return
     */
    @PostMapping("/add")
    public Result addProduct(@RequestBody Product product){
       return productService.addProduct(product);

    }

    /**
     * 更新产品信息
     * @param product
     * @return
     */
    @PostMapping("/update")
    public Result updateProduct(@RequestBody Product product){
        return  productService.updateProduct(product);
    }

    /**
     * 删除产品
     * @param productId
     * @return
     */
    @DeleteMapping("/delete/{productId}")
    public Result deleteProduct(@PathVariable("productId") String productId){
        return productService.deleteProductById(productId);
    }

    /**
     * 上架商品
     * @param productId
     * @return
     */
    @PutMapping("/examine/{productId}")
    public Result examineProduct(@PathVariable("productId") String productId){
        return productService.examineProductById(productId);
    }

    /**
     * 下架产品
     * @param productId
     * @return
     */
    @PutMapping("/undoExamine/{productId}")
    public Result undoExamineProduct(@PathVariable("productId") String productId){
        return productService.undoExamineProductById(productId);
    }


    /**
     * 更新库存
     * @param productId
     * @param num
     * @return
     */
    @PostMapping("/add_stock/{productId}/{num}")
    public Result addStock(@PathVariable("productId") String productId,@PathVariable("num")int num){
        return productService.addStock(productId,num);

    }
}
