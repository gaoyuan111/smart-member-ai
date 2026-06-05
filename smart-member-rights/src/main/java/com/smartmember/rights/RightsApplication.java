package com.smartmember.rights;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * 权益服务启动类
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.smartmember"})
@MapperScan("com.smartmember.rights.mapper")
public class RightsApplication {

    public static void main(String[] args) {
        SpringApplication.run(RightsApplication.class, args);
    }
}
