package com.example.logitrack;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@SpringBootApplication
@EnableAspectJAutoProxy
public class LogitrackServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(LogitrackServiceApplication.class, args);
    }
}
