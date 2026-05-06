package com.alex.shopping.mapper;

import com.alex.shopping.pojo.SysOrder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class OrderMapperTest {
    @Autowired
    OrderMapper orderMapper;
    @Test
    public void test(){
        SysOrder order=new SysOrder();

        orderMapper.insert(order);

    }
}
