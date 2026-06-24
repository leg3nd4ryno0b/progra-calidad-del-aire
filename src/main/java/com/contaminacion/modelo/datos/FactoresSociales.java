package com.contaminacion.modelo.datos;

import java.io.Serializable;

/**
 * Factores sociales y culturales que influyen en los niveles de contaminación.
 * Aplica ENCAPSULAMIENTO: atributos privados con validación.
 */
public class FactoresSociales implements Serializable {

    private static final long serialVersionUID = 1L;

    public enum DensidadTrafico { ALTA, MEDIA, BAJA }
    public enum Estacion { VERANO, INVIERNO, PRIMAVERA, OTONO }

    private DensidadTrafico densidadTrafico;
    private boolean esDiaFestivo;
    private int horaDelDia;   // 0-23
    private Estacion estacion;

    public FactoresSociales() {
        this.densidadTrafico = DensidadTrafico.MEDIA;
        this.esDiaFestivo = false;
        this.horaDelDia = 12;
        this.estacion = Estacion.VERANO;
    }

    public FactoresSociales(DensidadTrafico densidadTrafico, boolean esDiaFestivo,
                             int horaDelDia, Estacion estacion) {
        this.densidadTrafico = densidadTrafico;
        this.esDiaFestivo = esDiaFestivo;
        setHoraDelDia(horaDelDia);
        this.estacion = estacion;
    }

    public DensidadTrafico getDensidadTrafico() { return densidadTrafico; }
    public void setDensidadTrafico(DensidadTrafico densidadTrafico) {
        this.densidadTrafico = densidadTrafico;
    }

    public boolean isEsDiaFestivo() { return esDiaFestivo; }
    public void setEsDiaFestivo(boolean esDiaFestivo) { this.esDiaFestivo = esDiaFestivo; }

    public int getHoraDelDia() { return horaDelDia; }
    public void setHoraDelDia(int horaDelDia) {
        if (horaDelDia < 0 || horaDelDia > 23)
            throw new IllegalArgumentException("Hora del día fuera de rango (0-23)");
        this.horaDelDia = horaDelDia;
    }

    public Estacion getEstacion() { return estacion; }
    public void setEstacion(Estacion estacion) { this.estacion = estacion; }

    /** Convierte DensidadTrafico enum a texto legible */
    public String getDensidadTraficoTexto() {
        return switch (densidadTrafico) {
            case ALTA -> "Alta";
            case MEDIA -> "Media";
            case BAJA -> "Baja";
        };
    }

    public String getEstacionTexto() {
        return switch (estacion) {
            case VERANO -> "Verano";
            case INVIERNO -> "Invierno";
            case PRIMAVERA -> "Primavera";
            case OTONO -> "Otoño";
        };
    }

    @Override
    public String toString() {
        return String.format("Tráfico: %s | Festivo: %s | Hora: %dh | Estación: %s",
                getDensidadTraficoTexto(),
                esDiaFestivo ? "Sí" : "No",
                horaDelDia,
                getEstacionTexto());
    }
}
