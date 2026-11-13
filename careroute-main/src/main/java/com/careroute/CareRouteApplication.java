package com.careroute;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CareRouteApplication {

    public static void main(String[] args) {
        SpringApplication.run(CareRouteApplication.class, args);
        System.out.println("==================================================");
        System.out.println("  CareRoute Emergency Hospital Backend Started!   ");
        System.out.println("  Server URL: http://localhost:8080              ");
        System.out.println("==================================================");
    }
}