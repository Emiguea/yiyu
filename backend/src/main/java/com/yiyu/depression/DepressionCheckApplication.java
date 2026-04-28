package com.yiyu.depression;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.yiyu.depression.mapper")
public class DepressionCheckApplication {

    public static void main(String[] args) {
        SpringApplication.run(DepressionCheckApplication.class, args);
    }
}
