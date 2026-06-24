package com.contaminacion.modelo;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Reporte general del estado de la contaminación del aire.
 * Aplica HERENCIA y POLIMORFISMO. Equivalente a la struct Reporte de C.
 */
@Document(collection = "reportes")
public class Reporte extends EntidadBase {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private LocalDate fecha;
    private int numeroZonasMonitoreadas;
    private int numeroMediciones;
    private int numeroAlertasEmitidas;
    private float promedioGeneralPM25;
    private float promedioGeneralCO2;
    private String conclusiones;

    public Reporte() {
        this.fecha = LocalDate.now();
    }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public String getFechaFormateada() { return fecha != null ? fecha.format(FORMATO) : ""; }

    public int getNumeroZonasMonitoreadas() { return numeroZonasMonitoreadas; }
    public void setNumeroZonasMonitoreadas(int v) { this.numeroZonasMonitoreadas = v; }

    public int getNumeroMediciones() { return numeroMediciones; }
    public void setNumeroMediciones(int v) { this.numeroMediciones = v; }

    public int getNumeroAlertasEmitidas() { return numeroAlertasEmitidas; }
    public void setNumeroAlertasEmitidas(int v) { this.numeroAlertasEmitidas = v; }

    public float getPromedioGeneralPM25() { return promedioGeneralPM25; }
    public void setPromedioGeneralPM25(float v) { this.promedioGeneralPM25 = v; }

    public float getPromedioGeneralCO2() { return promedioGeneralCO2; }
    public void setPromedioGeneralCO2(float v) { this.promedioGeneralCO2 = v; }

    public String getConclusiones() { return conclusiones; }
    public void setConclusiones(String conclusiones) { this.conclusiones = conclusiones; }

    @Override
    public String getDescripcion() {
        return String.format("Reporte #%d | %s | Zonas: %d | Alertas: %d",
                getId(), getFechaFormateada(), numeroZonasMonitoreadas, numeroAlertasEmitidas);
    }
}
