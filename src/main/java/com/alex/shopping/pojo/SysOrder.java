package com.alex.shopping.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SysOrder {
    @TableId(type = IdType.ASSIGN_ID)
    private String orderId;
    //消费金额
    private BigDecimal cost;
    //状态
    private int status;
    //购买者
    private String buyerId;
    //快递id
    private String transportNum;
    //农资产品id
    private String productId;
    //    数量
    private int number;
//    订单创建时间
    private Date createTime;
//    出售者id
    private String businessId;
}
