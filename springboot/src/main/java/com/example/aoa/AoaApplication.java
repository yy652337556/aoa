package com.example.aoa;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.aoa.mapper")
public class AoaApplication {

    public static void main(String[] args) {
        SpringApplication.run(AoaApplication.class, args);
    }

}
