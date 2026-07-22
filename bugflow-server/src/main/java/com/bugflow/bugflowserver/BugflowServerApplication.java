package com.bugflow.bugflowserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication

public class BugflowServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(
                BugflowServerApplication.class,
                args
        );
    }

}