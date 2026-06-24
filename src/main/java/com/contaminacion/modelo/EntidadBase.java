package com.contaminacion.modelo;

import java.io.Serializable;
import org.springframework.data.annotation.Id;

/**
 * Clase abstracta base para todas las entidades del sistema.
 * Aplica ABSTRACCIÓN: define contrato común para todas las entidades.
 * Aplica ENCAPSULAMIENTO: atributos privados con getters/setters.
 */
public abstract class EntidadBase implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    private Integer id;

    protected EntidadBase() {}

    protected EntidadBase(int id) {
        this.id = id;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    /**
     * Método abstracto: cada entidad debe saber describirse.
     * Aplica POLIMORFISMO: cada subclase tiene su propia implementación.
     */
    public abstract String getDescripcion();

    @Override
    public String toString() {
        return getDescripcion();
    }
}
