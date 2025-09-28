package com.example;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@EnableBatchProcessing
@SpringBootApplication
@MapperScan("com.example.mapper")
public class Main {
    public static void main(String[] args) {
        SpringApplication.run(Main.class,args);

    }
}