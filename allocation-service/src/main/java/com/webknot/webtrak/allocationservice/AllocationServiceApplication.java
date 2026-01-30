package com.webknot.webtrak.allocationservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
//jvm starts to execute here

@SpringBootApplication //starting point of sb application
@EnableScheduling //enables job schedulers like cron jobs
public class AllocationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AllocationServiceApplication.class, args);
    }
}
