package com.alex.shopping.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;


/**
 * @author story
 * @version 1.0
 * @date 13/09/2021 13:17
 */

/**
 * swagger2 文档生成
 * 路径:ip:port/swagger-ui.html
 */
@Configuration
public class Swagger2Configuration {

//        版本号
    private static final String VERSION="1.0";

    /**
     * 接口
     * @return
     */
    @Bean
    public Docket userApi(){
        return new Docket(DocumentationType.SWAGGER_2)
                .apiInfo(userApiInfo())
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.alex.shopping.controller"))
                .paths(PathSelectors.any())
                .build()
                .groupName("接口");
    }
    private ApiInfo userApiInfo(){
        return new ApiInfoBuilder()
                .title("农资网络商城系统")
                .description("接口文档")
                .version(VERSION)
                .build();
    }

    /**
     * 管理员接口
     * @return
     */
    @Bean
    public Docket adminApi(){
        return new Docket(DocumentationType.SWAGGER_2)
                .apiInfo(adminApiInfo())
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.alex.shopping.controller.admin"))
                .paths(PathSelectors.any())
                .build()
                .groupName("管理员");
    }
    private ApiInfo adminApiInfo(){
        return new ApiInfoBuilder()
                .title("农资网络商城系统")
                .description("管理员接口文档")
                .version(VERSION)
                .build();
    }

}
