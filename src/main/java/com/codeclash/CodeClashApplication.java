package com.codeclash;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CodeClashApplication {
    public static void main(String[] args) {
        SpringApplication.run(CodeClashApplication.class, args);
    }
}
