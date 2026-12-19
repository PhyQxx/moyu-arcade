package com.moyuarcade.server;

import org.apache.ibatis.annotations.Mapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "com.moyuarcade")
@MapperScan(basePackages = "com.moyuarcade.app", annotationClass = Mapper.class)
@EnableScheduling
public class MoyuArcadeApplication {
    public static void main(String[] args) {
        SpringApplication.run(MoyuArcadeApplication.class, args);
    }
}
