package com.contaminacion;

import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.theme.Theme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la aplicación.
 * Sistema Integral de Gestión y Predicción de Contaminación del Aire en Zonas Urbanas.
 * Migración a Java 21 + Vaadin del programa original de Programación 1 escrito en C.
 */
@SpringBootApplication
@Theme("contaminacion")
public class Application implements AppShellConfigurator {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
