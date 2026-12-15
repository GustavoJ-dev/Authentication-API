package com.gestaoescalas.auth.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.mysql.MySQLContainer;

/**
 * Configuração de infraestrutura utilizada nos testes de integração.
 *
 * Disponibiliza um container MySQL gerenciado pelo Testcontainers
 * e integrado ao contexto Spring através do ServiceConnection.
 */
@TestConfiguration
public class TestContainersConfiguration {

    /**
     * Cria e disponibiliza um container MySQL para os testes.
     *
     * @return container MySQL configurado com a imagem 8.4.13
     */
    @Bean
    @ServiceConnection
    public MySQLContainer mySQLContainer(){

        return new MySQLContainer("mysql:8.4.13");
    }
}
