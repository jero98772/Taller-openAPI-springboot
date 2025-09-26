package com.example.tutorial;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Clase principal de la aplicación Spring Boot
 * 
 * @SpringBootApplication incluye:
 * - @Configuration: Define beans de configuración
 * - @EnableAutoConfiguration: Configuración automática basada en dependencias
 * - @ComponentScan: Escanea componentes en el paquete actual y subpaquetes
 */
@SpringBootApplication
public class TutorialApplication {

    public static void main(String[] args) {
        SpringApplication.run(TutorialApplication.class, args);
    }
}