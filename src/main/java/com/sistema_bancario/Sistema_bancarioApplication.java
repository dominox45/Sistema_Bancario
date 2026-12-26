package com.sistema_bancario;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class Sistema_bancarioApplication {

    public static void main(String[] args) {
        SpringApplication.run(Sistema_bancarioApplication.class, args);
    }

}
