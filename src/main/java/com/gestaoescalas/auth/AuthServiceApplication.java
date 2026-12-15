package com.gestaoescalas.auth;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Classe principal responsável pela inicialização do auth-service.
 *
 * Configura o Spring Boot e habilita a varredura automática
 * de classes que utilizam ConfigurationProperties.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class AuthServiceApplication{

    public static void main(String[] args){

        SpringApplication.run(AuthServiceApplication.class, args);
    }
}