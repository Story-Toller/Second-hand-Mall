package com.alex.shopping.service;

import com.alex.shopping.response.Result;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public interface ImageService {
    Result uploadImage(MultipartFile file);

    void viewIamge(String imageId, HttpServletResponse response) throws IOException;
}
