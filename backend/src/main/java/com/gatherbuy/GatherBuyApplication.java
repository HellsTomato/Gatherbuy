package com.gatherbuy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class GatherBuyApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatherBuyApplication.class, args);
    }
}
