package com.accuweather;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = "com.accuweather")
public class TestAutomationApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(TestAutomationApplication.class, args);
    }
}
