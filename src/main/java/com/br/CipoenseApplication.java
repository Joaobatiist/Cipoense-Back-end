package com.br;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync // Análise da IA em segundo plano
public class CipoenseApplication {

    public static void main(String[] args) {
        SpringApplication.run(CipoenseApplication.class, args);
    }
}
