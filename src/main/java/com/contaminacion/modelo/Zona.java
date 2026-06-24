package com.contaminacion.modelo;

import org.springframework.data.mongodb.core.mapping.Document;
/**
 * Zona de monitoreo de contaminación.
 * Aplica HERENCIA: extiende EntidadBase.
 * Aplica ENCAPSULAMIENTO: atributos privados.
 * Aplica POLIMORFISMO: implementa getDescripcion().
 */
@Document(collection = "zonas")
public class Zona extends EntidadBase {

    private static final long serialVersionUID = 1L;

    public enum TipoZona {
        RESIDENCIAL, INDUSTRIAL, COMERCIAL, MIXTA;

        public String getTexto() {
            return switch (this) {
                case RESIDENCIAL -> "Residencial";
                case INDUSTRIAL  -> "Industrial";
                case COMERCIAL   -> "Comercial";
                case MIXTA       -> "Mixta";
            };
        }
    }

    private String nombre;
    private String ubicacion;
    private int    poblacion;
    private TipoZona tipo;

    public Zona() { super(); }

    public Zona(int id, String nombre, String ubicacion, int poblacion, TipoZona tipo) {
        super(id);
        setNombre(nombre);
        setUbicacion(ubicacion);
        setPoblacion(poblacion);
        this.tipo = tipo;
    }

    // ── Getters / Setters ─────────────────────────────────────────────────
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank())
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        this.nombre = nombre.trim();
    }

    public String getUbicacion() { return ubicacion; }
    public void setUbicacion(String ubicacion) {
        if (ubicacion == null || ubicacion.isBlank())
            throw new IllegalArgumentException("La ubicación no puede estar vacía");
        this.ubicacion = ubicacion.trim();
    }

    public int getPoblacion() { return poblacion; }
    public void setPoblacion(int poblacion) {
        if (poblacion < 100 || poblacion > 10_000_000)
            throw new IllegalArgumentException("Población fuera de rango (100 - 10,000,000)");
        this.poblacion = poblacion;
    }

    public TipoZona getTipo() { return tipo; }
    public void setTipo(TipoZona tipo) { this.tipo = tipo; }
    public String getTipoTexto() { return tipo != null ? tipo.getTexto() : ""; }

    // ── Implementación polimórfica ────────────────────────────────────────
    @Override
    public String getDescripcion() {
        return String.format("[%d] %s - %s (%s, Pob: %,d)",
                getId(), nombre, ubicacion, getTipoTexto(), poblacion);
    }
}
