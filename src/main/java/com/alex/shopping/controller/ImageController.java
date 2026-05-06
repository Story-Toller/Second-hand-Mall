package com.alex.shopping.controller;

import com.alex.shopping.response.Result;
import com.alex.shopping.service.ImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@RestController
@RequestMapping("/image")
public class ImageController {
    @Autowired
    private ImageService imageService;
    /**
     * 单文件上传图片
     * @param file
     * @return
     */
    @PostMapping
    public Result uploadImage(@RequestParam("file") MultipartFile file){
        return imageService.uploadImage(file);
    }


    /**
     * 获取图片信息
     * @param imageId
     * @param response
     */
    @GetMapping("/{imageId}")
    public void viewImage(@PathVariable("imageId")String imageId, HttpServletResponse response){
        try {
            imageService.viewIamge(imageId,response);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
