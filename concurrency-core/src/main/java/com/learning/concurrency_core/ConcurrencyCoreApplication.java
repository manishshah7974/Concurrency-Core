package com.learning.concurrency_core;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;

@SpringBootApplication
@EnableRetry
public class ConcurrencyCoreApplication {

    static void main(String[] args) {
        SpringApplication.run(ConcurrencyCoreApplication.class, args);
    }


}
