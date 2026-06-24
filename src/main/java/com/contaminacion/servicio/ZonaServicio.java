package com.contaminacion.servicio;

import com.contaminacion.excepciones.EntidadNoEncontradaException;
import com.contaminacion.excepciones.ValidacionException;
import com.contaminacion.modelo.Zona;
import com.contaminacion.repositorio.ZonaRepositorio;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Servicio de gestión de zonas de monitoreo.
 * Encapsula la lógica de las funciones registrarZona/editarZona/eliminarZona/obtenerZonas de C.
 */
@Service
public class ZonaServicio {

    /** Mínimo de zonas requerido por la consigna. */
    public static final int MIN_ZONAS_REQUERIDAS = 5;
    /** Máximo de zonas (equivalente a MAX_ZONAS en C). */
    public static final int MAX_ZONAS = 10;

    private final ZonaRepositorio repositorio;

    public ZonaServicio(ZonaRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    public List<Zona> listar() {
        return repositorio.leerTodos();
    }

    public Optional<Zona> buscarPorId(int id) {
        return listar().stream().filter(z -> z.getId() != null && z.getId() == id).findFirst();
    }

    public Zona obtenerPorId(int id) {
        return buscarPorId(id).orElseThrow(
                () -> new EntidadNoEncontradaException("No existe la zona con ID " + id));
    }

    /** Registra una zona nueva asignando un ID autoincremental. */
    public Zona registrar(Zona zona) {
        List<Zona> zonas = listar();
        if (zonas.size() >= MAX_ZONAS) {
            throw new ValidacionException(
                    "Se alcanzó el máximo de " + MAX_ZONAS + " zonas registradas");
        }
        validar(zona);
        zona.setId(siguienteId(zonas));
        zonas.add(zona);
        repositorio.guardarTodos(zonas);
        return zona;
    }

    /** Edita una zona existente. */
    public Zona editar(Zona zona) {
        validar(zona);
        List<Zona> zonas = listar();
        boolean encontrada = false;
        for (int i = 0; i < zonas.size(); i++) {
            if (zonas.get(i).getId() != null && zonas.get(i).getId().equals(zona.getId())) {
                zonas.set(i, zona);
                encontrada = true;
                break;
            }
        }
        if (!encontrada) {
            throw new EntidadNoEncontradaException("No existe la zona con ID " + zona.getId());
        }
        repositorio.guardarTodos(zonas);
        return zona;
    }

    /** Elimina una zona por ID. */
    public void eliminar(int id) {
        List<Zona> zonas = listar();
        boolean removido = zonas.removeIf(z -> z.getId() != null && z.getId() == id);
        if (!removido) {
            throw new EntidadNoEncontradaException("No existe la zona con ID " + id);
        }
        repositorio.guardarTodos(zonas);
    }

    /** Indica cuántas zonas faltan para cumplir el mínimo de la consigna. */
    public int zonasFaltantes() {
        return Math.max(0, MIN_ZONAS_REQUERIDAS - listar().size());
    }

    public boolean cumpleMinimoZonas() {
        return zonasFaltantes() == 0;
    }

    // ── Helpers privados ──────────────────────────────────────────────────
    private int siguienteId(List<Zona> zonas) {
        return zonas.stream()
                .map(Zona::getId)
                .filter(id -> id != null)
                .mapToInt(Integer::intValue)
                .max()
                .orElse(0) + 1;
    }

    /** Validación adicional de negocio (los setters de Zona ya validan campos). */
    private void validar(Zona zona) {
        if (zona == null) {
            throw new ValidacionException("La zona no puede ser nula");
        }
        if (zona.getTipo() == null) {
            throw new ValidacionException("Debe seleccionar el tipo de zona");
        }
        if (zona.getNombre() == null || zona.getNombre().isBlank()) {
            throw new ValidacionException("El nombre de la zona es obligatorio");
        }
        if (zona.getUbicacion() == null || zona.getUbicacion().isBlank()) {
            throw new ValidacionException("La ubicación de la zona es obligatoria");
        }
    }
}
