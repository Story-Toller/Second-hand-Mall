package com.alex.shopping.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Category {
    @TableId(type = IdType.ASSIGN_ID)
    private String categoryId;
    private String name;
    private String productUnit;
    private int navStatus;
    private int showStatus;
    private String description;
}
