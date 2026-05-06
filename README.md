# 基于Springboot+Vue的二手商城交易平台闲置物品商城(源码+数据库+论文+讲解视频)

**博客地址：
[https://blog.csdn.net/m0_46479461?type=blog](https://blog.csdn.net/m0_46479461/article/details/159165268?ops_request_misc=elastic_search_misc&request_id=04b95eac8b2dc422ec40848b372be932&biz_id=0&utm_medium=distribute.pc_search_result.none-task-blog-2~all~ElasticSearch~search_v2-3-159165268-null-null.nonecase&utm_term=二手&spm=1018.2226.3001.4450)**

**视频演示：
[https://www.bilibili.com/video/BV15mR4BqEDe/?spm_id_from=333.1387.upload.video_card.click](https://www.bilibili.com/video/BV15mR4BqEDe/?spm_id_from=333.1387.upload.video_card.click)**

**毕业设计所有选题地址：
[https://blog.csdn.net/m0_46479461?type=blog](https://blog.csdn.net/m0_46479461?type=blog)**



## 接毕业设计和论文

### 作者微信：TELLER-STORY QQ：480644915 (支持部署调试、支持代做毕设)

### 接javaweb、python、小程序、H5、APP、各种管理系统等开发

### 选题+开题报告+任务书+程序定制+安装调试+论文+答辩ppt



# 基于Springboot+Vue的二手商城交易平台闲置物品商城(源码+数据库+论文+讲解视频)

## 1，需求分析

> 本次开发的二手交易平台系统的用户共分为3个角色：`买家`、`卖家`、`系统管理员`。



> 系统的功能主页分为6个模块：`用户管理`、`分类管理`、`二手商品管理`、`公告管理`、`订单管理`和`统计管理`。

**用户管理模块**：主要是对用户的信息管理，其中包括登录（用户）、注册、封禁用户（系统管理员）、解禁用户（系统管理员）、重置用户密码（系统管理员）、查询用户（系统管理员），充值（买家）、提现（买家）和修改个人信息（用户）。

**分类管理**：主要是针对二手商品中的类别进行管理，卖家只能通过指定的分类进行商品的创建已经上架等等。其中包括添加类别（系统管理员）、修改类别（系统管理员）和删除类别（系统管理员）。

**二手商品管理**：主要是对系统的二手商品进行管理，其中包括添加二手商品（卖家）、删除二手商品（卖家）、上架二手商品（卖家）、下架二手商品（卖家、系统管理员）和审核二手商品（系统管理员）。

**公告管理**：主要是对系统的公告系统进行管理，其中包括发布公告（系统管理员）、删除公告（系统管理员）和查询公告（用户）。

**订单管理**：是对买家和卖家的交易进行信息管理，其中包括发起订单（买家）、删除订单（买家、卖家）、查询订单（用户）和更新订单状态（卖家）。

**统计管理**：是对买家和卖家的订单信息进行统计管理。其中包括日消费统计（买家）、月消费统计（买家）、年消费统计（买家）、日收入统计（卖家）、月收入统计（卖家）、年收入统计（卖家）。


### 1.1业务角色定义

**业务角色表**

| 编号 | 业务角色   | 说明                                                         |
| ---- | ---------- | ------------------------------------------------------------ |
| 1    | 游客       | 可以浏览门户网站，并进行账号的注册申请                       |
| 2    | 用户       | 已经注册账号的买家，可以进行充值、购买商品、统计消费等等     |
| 3    | 商家       | 已经注册帐号的卖家，可以创建二手商品，上架、下架、统计商品销售情况等等 |
| 4    | 系统管理员 | 对所有用户进行管理，负责商家的审核、销售产品的审核以及销售种类的扩展等等 |

**说明**：

业务角色表是对本系统的角色进行说明。本系统总共有3种角色分别为买家（用户）、卖家（商家、用户）、系统管理员，每个角色有不同的权限。并且1个帐号只能拥有一个角色。

## 二、技术栈
### 后端技术

| 技术           | 说明                | 官网                                           |
| -------------- | ------------------- | ---------------------------------------------- |
| SpringBoot     | Web应用开发框架     | https://spring.io/projects/spring-boot         |
| SpringSecurity | 认证和授权框架      | https://spring.io/projects/spring-security     |
| MyBatis        | ORM框架             | http://www.mybatis.org/mybatis-3/zh/index.html |
| Druid          | 数据库连接池        | https://github.com/alibaba/druid               |
| JWT            | JWT登录支持         | https://github.com/jwtk/jjwt                   |
| Lombok         | Java语言增强库      | https://github.com/rzwitserloot/lombok         |
| PageHelper     | MyBatis物理分页插件 | http://git.oschina.net/free/Mybatis_PageHelper |

### 前端技术

| 技术       | 说明             | 官网                                                    |
| ---------- | ---------------- | ------------------------------------------------------- |
| Vue        | 前端框架         | https://vuejs.org/                                      |
| Vue-router | 路由框架         | https://router.vuejs.org/                               |
| Vuex       | 全局状态管理框架 | https://vuex.vuejs.org/                                 |
| Element    | 前端UI框架       | https://element.eleme.io                                |
| Axios      | 前端HTTP框架     | 📣 有源码 [获取源码](https://note.youdao.com/s/czjbp31B) |

## 三、环境介绍
基础环境 :IDEA/eclipse, JDK 1.8, Mysql8.0, Node.js(14.21), Maven3.6, Vscode

所有项目以及源代码本人均调试运行无问题 可支持远程调试运行

## 四、页面截图
### 1、商城界面
![contents](./picture/01.png)

![contents](./picture/02.png)

![contents](./picture/03.png)

![contents](./picture/04.png)



### 2、后台管理页面

![contents](./picture/05.png)

![contents](./picture/06.png)

![contents](./picture/07.png)

![contents](./picture/08.png)

![contents](./picture/09.png)

![contents](./picture/10.png)

![contents](./picture/11.png)

![contents](./picture/12.png)

## 五、浏览地址
- 前台访问路径：http://localhost:8080/
  story/123456 
- 后台访问路径：http://localhost:8888/
  admin/123456

## 六、安装教程

1. 使用Navicat或者其它工具，在mysql中创建对应名称的数据库，并执行项目的sql
2. 使用IDEA/Eclipse导入ruoyi-master项目，导入时，若为maven项目请选择maven; 等待依赖下载完成
3. 修改resources目录下面application.yml里面的数据库配置, 文件路径配置
4. Application.java启动后端项目
5. vscode或idea打开ruoyi-ui项目
6. 在编译器中打开terminal，执行npm install 依赖下载完成后执行 npm run dev,执行成功后会显示前台访问地址



