package com.contaminacion.servicio;

import com.contaminacion.modelo.Alerta;
import com.contaminacion.modelo.Medicion;
import com.contaminacion.modelo.Zona;
import com.contaminacion.modelo.datos.Contaminantes;
import com.contaminacion.repositorio.AlertaRepositorio;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Servicio de alertas preventivas y generación de recomendaciones de mitigación.
 * Traduce generarAlertas / verificarYEmitirAlerta / generarRecomendaciones de C.
 */
@Service
public class AlertaServicio {

    private final AlertaRepositorio repositorio;
    private final ZonaServicio zonaServicio;
    private final MedicionServicio medicionServicio;

    public AlertaServicio(AlertaRepositorio repositorio,
                          ZonaServicio zonaServicio,
                          MedicionServicio medicionServicio) {
        this.repositorio = repositorio;
        this.zonaServicio = zonaServicio;
        this.medicionServicio = medicionServicio;
    }

    public List<Alerta> listar() {
        return repositorio.leerTodos();
    }

    /**
     * Analiza la medición más reciente de cada zona y emite alertas para los
     * contaminantes que excedan el límite OMS. Devuelve las alertas generadas.
     */
    public List<Alerta> generarAlertas() {
        List<Zona> zonas = zonaServicio.listar();
        List<Alerta> historial = repositorio.leerTodos();
        int idBase = historial.stream()
                .map(Alerta::getId)
                .filter(id -> id != null)
                .mapToInt(Integer::intValue)
                .max()
                .orElse(0);
        List<Alerta> nuevas = new ArrayList<>();

        for (Zona zona : zonas) {
            Optional<Medicion> ultimaOpt = medicionServicio.listarPorZona(zona.getId()).stream()
                    .max(Comparator.comparing(Medicion::getFecha));
            if (ultimaOpt.isEmpty()) continue;

            Contaminantes n = ultimaOpt.get().getNiveles();

            idBase = evaluar(nuevas, idBase, zona, "PM2.5", n.getPm25(), Contaminantes.LIMITE_PM25);
            idBase = evaluar(nuevas, idBase, zona, "PM10", n.getPm10(), Contaminantes.LIMITE_PM10);
            idBase = evaluar(nuevas, idBase, zona, "CO2", n.getCo2(), Contaminantes.LIMITE_CO2);
            idBase = evaluar(nuevas, idBase, zona, "SO2", n.getSo2(), Contaminantes.LIMITE_SO2);
            idBase = evaluar(nuevas, idBase, zona, "NO2", n.getNo2(), Contaminantes.LIMITE_NO2);
        }

        if (!nuevas.isEmpty()) {
            historial.addAll(nuevas);
            repositorio.guardarTodos(historial);
        }
        return nuevas;
    }

    private int evaluar(List<Alerta> acumulador, int idBase, Zona zona,
                        String tipo, float nivel, float limite) {
        if (nivel > limite) {
            Alerta alerta = new Alerta(++idBase, zona.getId(), zona.getNombre(),
                    tipo, nivel, limite);
            alerta.setRecomendacion(generarRecomendacion(tipo, alerta.getExcesoPorcentaje()));
            acumulador.add(alerta);
        }
        return idBase;
    }

    /**
     * Genera una recomendación de mitigación según el contaminante y el nivel de
     * exceso porcentual. Réplica exacta de generarRecomendaciones() de C.
     */
    public String generarRecomendacion(String tipoContaminante, float excesoPorcentaje) {
        boolean leve = excesoPorcentaje < 20;
        boolean medio = excesoPorcentaje < 50;

        return switch (tipoContaminante) {
            case "PM2.5", "PM10" -> leve
                    ? "Reducir circulación vehicular en horas pico"
                    : medio
                    ? "Suspender actividades al aire libre, usar mascarillas"
                    : "ALERTA MÁXIMA: Cerrar industrias, suspender transporte";
            case "CO2" -> leve
                    ? "Promover uso de transporte público y bicicletas"
                    : medio
                    ? "Restringir vehículos particulares, aumentar áreas verdes"
                    : "CRÍTICO: Cerrar fábricas, limitar tráfico vehicular";
            case "SO2" -> leve
                    ? "Monitorear emisiones industriales"
                    : medio
                    ? "Reducir producción industrial al 50%"
                    : "URGENTE: Cierre temporal de plantas industriales";
            case "NO2" -> leve
                    ? "Control de emisiones vehiculares diésel"
                    : medio
                    ? "Prohibir circulación de vehículos diésel antiguos"
                    : "EMERGENCIA: Restricción total de vehículos de combustión";
            default -> "Monitoreo continuo recomendado";
        };
    }
}
