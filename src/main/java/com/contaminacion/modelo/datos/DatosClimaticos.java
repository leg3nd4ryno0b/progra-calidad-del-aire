package com.contaminacion.modelo.datos;

import java.io.Serializable;

/**
 * Datos climáticos asociados a una medición.
 * Aplica ENCAPSULAMIENTO: atributos privados con validación en setters.
 */
public class DatosClimaticos implements Serializable {

    private static final long serialVersionUID = 1L;

    private float temperatura;       // En grados Celsius (-20 a 50)
    private float velocidadViento;   // En km/h (0 a 150)
    private float humedad;           // En porcentaje (0-100)

    public DatosClimaticos() {}

    public DatosClimaticos(float temperatura, float velocidadViento, float humedad) {
        this.temperatura = temperatura;
        this.velocidadViento = velocidadViento;
        this.humedad = humedad;
    }

    public float getTemperatura() { return temperatura; }
    public void setTemperatura(float temperatura) {
        if (temperatura < -20 || temperatura > 50)
            throw new IllegalArgumentException("Temperatura fuera de rango (-20 a 50°C)");
        this.temperatura = temperatura;
    }

    public float getVelocidadViento() { return velocidadViento; }
    public void setVelocidadViento(float velocidadViento) {
        if (velocidadViento < 0 || velocidadViento > 150)
            throw new IllegalArgumentException("Velocidad del viento fuera de rango (0-150 km/h)");
        this.velocidadViento = velocidadViento;
    }

    public float getHumedad() { return humedad; }
    public void setHumedad(float humedad) {
        if (humedad < 0 || humedad > 100)
            throw new IllegalArgumentException("Humedad fuera de rango (0-100%)");
        this.humedad = humedad;
    }

    @Override
    public String toString() {
        return String.format("Temp: %.1f°C | Viento: %.1f km/h | Humedad: %.1f%%",
                temperatura, velocidadViento, humedad);
    }
}
