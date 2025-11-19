package com.ygv.sim;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class YGVSimApplication {
    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(YGVSimApplication.class);
        app.setHeadless(false);
        app.run(args);
    }
}
