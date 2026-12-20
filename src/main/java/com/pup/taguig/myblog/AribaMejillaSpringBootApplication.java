package com.pup.taguig.myblog;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.pup.taguig.myblog.repository")
public class AribaMejillaSpringBootApplication {

    public static void main(String[] args) {
        SpringApplication.run(AribaMejillaSpringBootApplication.class, args);
    }
}
