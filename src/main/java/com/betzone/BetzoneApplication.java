package com.betzone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class BetzoneApplication {

    public static void main(String[] args) {
        SpringApplication.run(BetzoneApplication.class, args);
    }
}
