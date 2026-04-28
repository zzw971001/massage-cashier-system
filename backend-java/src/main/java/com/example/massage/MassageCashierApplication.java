package com.example.massage;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan("com.example.massage.mapper")
@SpringBootApplication
public class MassageCashierApplication {

    public static void main(String[] args) {
        SpringApplication.run(MassageCashierApplication.class, args);
    }
}
