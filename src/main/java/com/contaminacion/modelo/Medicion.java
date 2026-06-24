package com.contaminacion.modelo;

import org.springframework.data.mongodb.core.mapping.Document;
import com.contaminacion.modelo.datos.Contaminantes;
import com.contaminacion.modelo.datos.DatosClimaticos;
import com.contaminacion.modelo.datos.FactoresSociales;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Medición de contaminación registrada en una zona.
 * Aplica HERENCIA: extiende EntidadBase.
 * Aplica COMPOSICIÓN: contiene Contaminantes, DatosClimaticos, FactoresSociales.
 * Aplica ENCAPSULAMIENTO y POLIMORFISMO.
 */
@Document(collection = "mediciones")
public class Medicion extends EntidadBase {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private int          idZona;
    private LocalDate    fecha;
    private Contaminantes niveles;
    private DatosClimaticos clima;
    private FactoresSociales factoresSociales;
    private boolean      activa;  // false = descartada/eliminada

    public Medicion() {
        super();
        this.niveles         = new Contaminantes();
        this.clima           = new DatosClimaticos();
        this.factoresSociales = new FactoresSociales();
        this.activa          = true;
        this.fecha           = LocalDate.now();
    }

    public Medicion(int id, int idZona, LocalDate fecha,
                    Contaminantes niveles, DatosClimaticos clima,
                    FactoresSociales factoresSociales) {
        super(id);
        this.idZona           = idZona;
        this.fecha            = fecha;
        this.niveles          = niveles;
        this.clima            = clima;
        this.factoresSociales = factoresSociales;
        this.activa           = true;
    }

    // ── Getters / Setters ─────────────────────────────────────────────────
    public int getIdZona() { return idZona; }
    public void setIdZona(int idZona) { this.idZona = idZona; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public String getFechaFormateada() { return fecha != null ? fecha.format(FORMATO) : ""; }

    public Contaminantes getNiveles() { return niveles; }
    public void setNiveles(Contaminantes niveles) { this.niveles = niveles; }

    public DatosClimaticos getClima() { return clima; }
    public void setClima(DatosClimaticos clima) { this.clima = clima; }

    public FactoresSociales getFactoresSociales() { return factoresSociales; }
    public void setFactoresSociales(FactoresSociales factoresSociales) {
        this.factoresSociales = factoresSociales;
    }

    public boolean isActiva() { return activa; }
    public void setActiva(boolean activa) { this.activa = activa; }

    /** Conveniencia: AQI delegado a Contaminantes */
    public int getAQI() { return niveles != null ? niveles.calcularAQI() : 0; }

    @Override
    public String getDescripcion() {
        return String.format("Medición #%d | Zona %d | %s | AQI: %d",
                getId(), idZona, getFechaFormateada(), getAQI());
    }
}
