package com.contaminacion.modelo;

import com.contaminacion.modelo.datos.Contaminantes;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Predicción de niveles de contaminación a 24 horas para una zona.
 * Aplica HERENCIA (extiende EntidadBase) y POLIMORFISMO (getDescripcion()).
 * Equivalente a la struct Prediccion del programa original en C.
 */
@Document(collection = "predicciones")
public class Prediccion extends EntidadBase {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private int idZona;
    private String nombreZona;
    private Contaminantes nivelesPredichos;
    private int horasProyeccion;   // 24 horas
    private boolean riesgoAlto;
    private int aqi;               // Índice de Calidad del Aire (0-500+)
    private LocalDate fecha;

    public Prediccion() {
        this.nivelesPredichos = new Contaminantes();
        this.horasProyeccion = 24;
        this.fecha = LocalDate.now();
    }

    public int getIdZona() { return idZona; }
    public void setIdZona(int idZona) { this.idZona = idZona; }

    public String getNombreZona() { return nombreZona; }
    public void setNombreZona(String nombreZona) { this.nombreZona = nombreZona; }

    public Contaminantes getNivelesPredichos() { return nivelesPredichos; }
    public void setNivelesPredichos(Contaminantes nivelesPredichos) { this.nivelesPredichos = nivelesPredichos; }

    public int getHorasProyeccion() { return horasProyeccion; }
    public void setHorasProyeccion(int horasProyeccion) { this.horasProyeccion = horasProyeccion; }

    public boolean isRiesgoAlto() { return riesgoAlto; }
    public void setRiesgoAlto(boolean riesgoAlto) { this.riesgoAlto = riesgoAlto; }

    public int getAqi() { return aqi; }
    public void setAqi(int aqi) { this.aqi = aqi; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public String getFechaFormateada() { return fecha != null ? fecha.format(FORMATO) : ""; }

    public String getCategoriaAQI() {
        return nivelesPredichos != null ? nivelesPredichos.getCategoriaAQI() : "";
    }

    @Override
    public String getDescripcion() {
        return String.format("Predicción Zona %s (%d) | %dh | AQI: %d (%s) | %s",
                nombreZona, idZona, horasProyeccion, aqi, getCategoriaAQI(),
                riesgoAlto ? "RIESGO ALTO" : "OK");
    }
}
