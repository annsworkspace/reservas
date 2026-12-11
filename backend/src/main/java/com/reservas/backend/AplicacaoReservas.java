package com.reservas.backend;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@OpenAPIDefinition(info = @Info(
    title = "API de Reservas",
    version = "v1",
    description = "Reserva de salas, equipamentos e veículos"))
@SpringBootApplication
public class AplicacaoReservas {

    public static void main(String[] args) {
        SpringApplication.run(AplicacaoReservas.class, args);
    }
}
