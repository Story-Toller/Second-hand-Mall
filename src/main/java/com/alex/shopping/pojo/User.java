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
public class User {
    @TableId(type=IdType.ASSIGN_ID)
    private String userId;
    private String userName;//用户名
    private String identityCode;//身份证号
    private String mobile;//手机号
    private int status;//状态  0:正常  1：封禁
    private BigDecimal balance;//钱包
    private String password;//密码
    private int roles; //0:admin 1:buyer 2:business
    private String email;//邮箱
    private String address;//收货地址
    private Date createTime;
    private String imageUrl;//头像地址
}
