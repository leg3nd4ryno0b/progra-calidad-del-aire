package com.contaminacion.modelo;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Alerta preventiva emitida cuando un contaminante excede el límite OMS.
 * Aplica HERENCIA y POLIMORFISMO. Equivalente a la struct Alerta de C.
 */
@Document(collection = "alertas")
public class Alerta extends EntidadBase {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /** Gravedad de la alerta según el porcentaje de exceso sobre el límite. */
    public enum Gravedad {
        MODERADA("Moderada"), ALTA("Alta"), CRITICA("Crítica");

        private final String texto;
        Gravedad(String texto) { this.texto = texto; }
        public String getTexto() { return texto; }

        /** POLIMORFISMO de comportamiento: deriva la gravedad del exceso porcentual. */
        public static Gravedad desdeExceso(float excesoPorcentaje) {
            if (excesoPorcentaje < 20) return MODERADA;
            if (excesoPorcentaje < 50) return ALTA;
            return CRITICA;
        }
    }

    private int idZona;
    private String nombreZona;
    private String tipoContaminante;   // PM2.5, PM10, CO2, SO2, NO2
    private float nivelActual;
    private float nivelLimite;
    private Gravedad gravedad;
    private String recomendacion;
    private LocalDate fecha;

    public Alerta() {
        this.fecha = LocalDate.now();
    }

    public Alerta(int id, int idZona, String nombreZona, String tipoContaminante,
                  float nivelActual, float nivelLimite) {
        super(id);
        this.idZona = idZona;
        this.nombreZona = nombreZona;
        this.tipoContaminante = tipoContaminante;
        this.nivelActual = nivelActual;
        this.nivelLimite = nivelLimite;
        this.fecha = LocalDate.now();
        this.gravedad = Gravedad.desdeExceso(getExcesoPorcentaje());
    }

    public int getIdZona() { return idZona; }
    public void setIdZona(int idZona) { this.idZona = idZona; }

    public String getNombreZona() { return nombreZona; }
    public void setNombreZona(String nombreZona) { this.nombreZona = nombreZona; }

    public String getTipoContaminante() { return tipoContaminante; }
    public void setTipoContaminante(String tipoContaminante) { this.tipoContaminante = tipoContaminante; }

    public float getNivelActual() { return nivelActual; }
    public void setNivelActual(float nivelActual) { this.nivelActual = nivelActual; }

    public float getNivelLimite() { return nivelLimite; }
    public void setNivelLimite(float nivelLimite) { this.nivelLimite = nivelLimite; }

    public Gravedad getGravedad() { return gravedad; }
    public void setGravedad(Gravedad gravedad) { this.gravedad = gravedad; }
    public String getGravedadTexto() { return gravedad != null ? gravedad.getTexto() : ""; }

    public String getRecomendacion() { return recomendacion; }
    public void setRecomendacion(String recomendacion) { this.recomendacion = recomendacion; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public String getFechaFormateada() { return fecha != null ? fecha.format(FORMATO) : ""; }

    /** Porcentaje en que el nivel actual supera al límite. */
    public float getExcesoPorcentaje() {
        if (nivelLimite == 0) return 0;
        return ((nivelActual - nivelLimite) / nivelLimite) * 100f;
    }

    @Override
    public String getDescripcion() {
        return String.format("Alerta #%d [%s] | %s en %s | %.2f vs %.2f (+%.1f%%)",
                getId(), getGravedadTexto(), tipoContaminante, nombreZona,
                nivelActual, nivelLimite, getExcesoPorcentaje());
    }
}
