package com.alex.shopping.mapper;

import com.alex.shopping.pojo.Image;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Component;

@Mapper
@Component
public interface ImageMapper extends BaseMapper<Image> {
}
