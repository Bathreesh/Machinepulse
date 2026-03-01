package com.machinepulse;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MachinePulseApplication {

    public static void main(String[] args) {
        SpringApplication.run(MachinePulseApplication.class, args);
    }
}
