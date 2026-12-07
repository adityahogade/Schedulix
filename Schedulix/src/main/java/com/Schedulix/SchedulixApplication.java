package com.Schedulix;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SchedulixApplication {

    public static void main(String[] args) {
        SpringApplication.run(SchedulixApplication.class, args);
    }
}
