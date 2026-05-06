package com.alex.shopping.pojo;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author story
 * @version 1.0
 * @date 12/09/2021 20:41
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
/**图片类*/
public class Image {
    @TableId(type = IdType.ASSIGN_ID)
    private String imageId;
    private String userId;
    private String name;
    private String path;
    private String url;
}
