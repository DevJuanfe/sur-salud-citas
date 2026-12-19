package com.sursalud.citas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

/**
 * Punto de entrada del sistema de gestion de citas medicas de la clinica Sur Salud.
 */
@SpringBootApplication
public class SurSaludCitasApplication {

    public static void main(String[] args) {
        // Los servidores cloud suelen operar en UTC; la clinica opera en hora de Colombia.
        TimeZone.setDefault(TimeZone.getTimeZone("America/Bogota"));
        SpringApplication.run(SurSaludCitasApplication.class, args);
    }
}
