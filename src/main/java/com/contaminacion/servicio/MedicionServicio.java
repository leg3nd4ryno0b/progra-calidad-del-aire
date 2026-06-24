package com.contaminacion.servicio;

import com.contaminacion.excepciones.EntidadNoEncontradaException;
import com.contaminacion.excepciones.ValidacionException;
import com.contaminacion.modelo.Medicion;
import com.contaminacion.repositorio.MedicionRepositorio;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

/**
 * Servicio de gestión de mediciones de contaminación.
 * Encapsula registrarMedicion/editarMedicion/eliminarMedicion/obtenerMediciones de C.
 * La eliminación es lógica (campo "activa"), igual que en el programa original.
 */
@Service
public class MedicionServicio {

    /** Máximo de mediciones por zona (últimos 30 días) según la consigna. */
    public static final int MAX_MEDICIONES_POR_ZONA = 30;

    private final MedicionRepositorio repositorio;
    private final ZonaServicio zonaServicio;

    public MedicionServicio(MedicionRepositorio repositorio, ZonaServicio zonaServicio) {
        this.repositorio = repositorio;
        this.zonaServicio = zonaServicio;
    }

    /** Todas las mediciones (incluidas las descartadas). */
    public List<Medicion> listarTodas() {
        return repositorio.leerTodos();
    }

    /** Solo mediciones activas. */
    public List<Medicion> listarActivas() {
        return listarTodas().stream().filter(Medicion::isActiva).toList();
    }

    public List<Medicion> listarPorZona(int idZona) {
        return listarTodas().stream()
                .filter(m -> m.getIdZona() == idZona && m.isActiva())
                .sorted(Comparator.comparing(Medicion::getFecha))
                .toList();
    }

    public Medicion obtenerPorId(int id) {
        return listarTodas().stream().filter(m -> m.getId() != null && m.getId() == id).findFirst()
                .orElseThrow(() -> new EntidadNoEncontradaException(
                        "No existe la medición con ID " + id));
    }

    public Medicion registrar(Medicion medicion) {
        validar(medicion);
        List<Medicion> mediciones = listarTodas();
        medicion.setId(siguienteId(mediciones));
        medicion.setActiva(true);
        mediciones.add(medicion);
        repositorio.guardarTodos(mediciones);
        return medicion;
    }

    public Medicion editar(Medicion medicion) {
        validar(medicion);
        List<Medicion> mediciones = listarTodas();
        boolean encontrada = false;
        for (int i = 0; i < mediciones.size(); i++) {
            if (mediciones.get(i).getId() != null && mediciones.get(i).getId().equals(medicion.getId())) {
                mediciones.set(i, medicion);
                encontrada = true;
                break;
            }
        }
        if (!encontrada) {
            throw new EntidadNoEncontradaException(
                    "No existe la medición con ID " + medicion.getId());
        }
        repositorio.guardarTodos(mediciones);
        return medicion;
    }

    /** Eliminación lógica: marca la medición como inactiva (activa = false). */
    public void eliminar(int id) {
        List<Medicion> mediciones = listarTodas();
        Medicion objetivo = mediciones.stream().filter(m -> m.getId() != null && m.getId() == id).findFirst()
                .orElseThrow(() -> new EntidadNoEncontradaException(
                        "No existe la medición con ID " + id));
        objetivo.setActiva(false);
        repositorio.guardarTodos(mediciones);
    }

    // ── Helpers ───────────────────────────────────────────────────────────
    private int siguienteId(List<Medicion> mediciones) {
        return mediciones.stream()
                .map(Medicion::getId)
                .filter(id -> id != null)
                .mapToInt(Integer::intValue)
                .max()
                .orElse(0) + 1;
    }

    private void validar(Medicion medicion) {
        if (medicion == null) {
            throw new ValidacionException("La medición no puede ser nula");
        }
        if (medicion.getFecha() == null) {
            throw new ValidacionException("La fecha de la medición es obligatoria");
        }
        if (zonaServicio.buscarPorId(medicion.getIdZona()).isEmpty()) {
            throw new ValidacionException(
                    "La zona indicada (ID " + medicion.getIdZona() + ") no existe");
        }
        if (medicion.getNiveles() == null) {
            throw new ValidacionException("Los niveles de contaminantes son obligatorios");
        }
    }
}
