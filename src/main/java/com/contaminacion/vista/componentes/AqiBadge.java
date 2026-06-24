package com.contaminacion.vista.componentes;

import com.contaminacion.modelo.datos.Contaminantes;
import com.vaadin.flow.component.html.Span;

/**
 * Utilidad de presentación para mostrar el AQI con color según su categoría.
 * Centraliza el mapeo categoría -> color usado en varias vistas.
 */
public final class AqiBadge {

    private AqiBadge() {}

    /** Crea una "pastilla" coloreada con el AQI y su categoría. */
    public static Span crear(int aqi) {
        String categoria = categoriaDe(aqi);
        Span span = new Span(aqi + " · " + categoria);
        span.addClassName("aqi-pill");
        span.getStyle().set("background", colorDe(aqi));
        return span;
    }

    public static String categoriaDe(int aqi) {
        if (aqi <= 50) return "Buena";
        if (aqi <= 100) return "Moderada";
        if (aqi <= 150) return "Dañina (sensibles)";
        if (aqi <= 200) return "Dañina";
        if (aqi <= 300) return "Muy dañina";
        return "Peligrosa";
    }

    public static String colorDe(int aqi) {
        if (aqi <= 50) return "var(--aqi-buena)";
        if (aqi <= 100) return "var(--aqi-moderada)";
        if (aqi <= 150) return "var(--aqi-sensible)";
        if (aqi <= 200) return "var(--aqi-daniina)";
        if (aqi <= 300) return "var(--aqi-muy-daniina)";
        return "var(--aqi-peligrosa)";
    }

    public static int aqiDe(Contaminantes c) {
        return c != null ? c.calcularAQI() : 0;
    }
}
