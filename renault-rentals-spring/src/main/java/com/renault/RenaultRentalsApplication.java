package com.renault;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

@SpringBootApplication
@EnableMongoAuditing
public class RenaultRentalsApplication {
    public static void main(String[] args) {
        SpringApplication.run(RenaultRentalsApplication.class, args);
    }
}
