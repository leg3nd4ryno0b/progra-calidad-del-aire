package com.contaminacion.servicio;

import com.contaminacion.modelo.Medicion;
import com.contaminacion.modelo.Prediccion;
import com.contaminacion.modelo.Zona;
import com.contaminacion.modelo.datos.Contaminantes;
import com.contaminacion.modelo.datos.DatosClimaticos;
import com.contaminacion.modelo.datos.FactoresSociales;
import com.contaminacion.repositorio.PrediccionRepositorio;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Servicio de análisis: promedios históricos, factores climáticos/sociales y
 * predicción a 24 horas. Traduce fielmente los algoritmos del programa en C
 * (calcularFactorClimatico, calcularFactorSocial, calcularPromedioContaminante,
 * calcularPrediccion).
 */
@Service
public class AnalisisServicio {

    /** Días para el cálculo de promedios históricos (DIAS_HISTORICO en C). */
    public static final int DIAS_HISTORICO = 30;

    private final MedicionServicio medicionServicio;
    private final PrediccionRepositorio prediccionRepositorio;

    public AnalisisServicio(MedicionServicio medicionServicio,
                            PrediccionRepositorio prediccionRepositorio) {
        this.medicionServicio = medicionServicio;
        this.prediccionRepositorio = prediccionRepositorio;
    }

    // ── Validación de fecha reciente (validarFechaReciente en C) ───────────
    public boolean esFechaReciente(LocalDate fecha, int diasLimite) {
        if (fecha == null) return false;
        long dias = ChronoUnit.DAYS.between(fecha, LocalDate.now());
        return dias >= 0 && dias <= diasLimite;
    }

    // ── Factor climático (calcularFactorClimatico en C) ───────────────────
    public float calcularFactorClimatico(DatosClimaticos clima) {
        float factor = 1.0f;

        // Viento bajo retiene contaminantes; viento fuerte los dispersa
        if (clima.getVelocidadViento() < 10) factor *= 1.15f;
        else if (clima.getVelocidadViento() < 20) factor *= 1.05f;
        else if (clima.getVelocidadViento() > 40) factor *= 0.85f;

        // Humedad alta retiene partículas
        if (clima.getHumedad() > 70) factor *= 1.10f;
        else if (clima.getHumedad() < 30) factor *= 0.95f;

        // Temperatura: frío => inversión térmica; calor => más reacciones químicas
        if (clima.getTemperatura() < 10) factor *= 1.12f;
        else if (clima.getTemperatura() > 30) factor *= 1.08f;

        return factor;
    }

    // ── Factor social (calcularFactorSocial en C) ─────────────────────────
    public float calcularFactorSocial(FactoresSociales factores, Zona.TipoZona tipoZona) {
        float factor = 1.0f;

        // Densidad de tráfico
        switch (factores.getDensidadTrafico()) {
            case ALTA -> factor *= 1.25f;
            case MEDIA -> factor *= 1.10f;
            case BAJA -> factor *= 0.85f;
        }

        // Días festivos => menos tráfico
        if (factores.isEsDiaFestivo()) factor *= 0.70f;

        // Horas pico (7-9 y 17-19)
        int hora = factores.getHoraDelDia();
        if ((hora >= 7 && hora <= 9) || (hora >= 17 && hora <= 19)) {
            factor *= 1.20f;
        }

        // Tipo de zona
        if (tipoZona != null) {
            switch (tipoZona) {
                case INDUSTRIAL -> factor *= 1.30f;
                case COMERCIAL -> factor *= 1.15f;
                case RESIDENCIAL -> factor *= 0.90f;
                case MIXTA -> { /* sin ajuste */ }
            }
        }

        return factor;
    }

    // ── Promedio histórico de un contaminante (calcularPromedioContaminante) ──
    public enum TipoContaminante { PM25, PM10, CO2, SO2, NO2 }

    /**
     * Promedio del contaminante en los últimos 30 días para una zona.
     * Devuelve -1 si no hay mediciones (igual que el retorno -1 en C).
     */
    public float calcularPromedio(int idZona, TipoContaminante tipo) {
        float suma = 0;
        int contador = 0;
        for (Medicion m : medicionServicio.listarPorZona(idZona)) {
            if (!esFechaReciente(m.getFecha(), DIAS_HISTORICO)) continue;
            Contaminantes n = m.getNiveles();
            suma += switch (tipo) {
                case PM25 -> n.getPm25();
                case PM10 -> n.getPm10();
                case CO2 -> n.getCo2();
                case SO2 -> n.getSo2();
                case NO2 -> n.getNo2();
            };
            contador++;
        }
        if (contador == 0) return -1f;
        return suma / contador;
    }

    /** Resultado de promedios de una zona para mostrar en la interfaz. */
    public record PromedioZona(Zona zona, float pm25, float pm10, float co2,
                               float so2, float no2, boolean hayDatos) {
        public boolean excedePm25() { return pm25 > Contaminantes.LIMITE_PM25; }
        public boolean excedePm10() { return pm10 > Contaminantes.LIMITE_PM10; }
        public boolean excedeCo2()  { return co2  > Contaminantes.LIMITE_CO2;  }
        public boolean excedeSo2()  { return so2  > Contaminantes.LIMITE_SO2;  }
        public boolean excedeNo2()  { return no2  > Contaminantes.LIMITE_NO2;  }
    }

    public List<PromedioZona> calcularPromediosHistoricos(List<Zona> zonas) {
        List<PromedioZona> resultado = new ArrayList<>();
        for (Zona z : zonas) {
            float pm25 = calcularPromedio(z.getId(), TipoContaminante.PM25);
            boolean hayDatos = pm25 >= 0;
            resultado.add(new PromedioZona(
                    z,
                    Math.max(pm25, 0),
                    Math.max(calcularPromedio(z.getId(), TipoContaminante.PM10), 0),
                    Math.max(calcularPromedio(z.getId(), TipoContaminante.CO2), 0),
                    Math.max(calcularPromedio(z.getId(), TipoContaminante.SO2), 0),
                    Math.max(calcularPromedio(z.getId(), TipoContaminante.NO2), 0),
                    hayDatos));
        }
        return resultado;
    }

    // ── Predicción a 24 horas (calcularPrediccion en C) ───────────────────
    /**
     * Predicción de niveles para la zona usando promedio ponderado de las
     * últimas 5 mediciones (más peso a las recientes) ajustado por los factores
     * climáticos y sociales, más un 3% por tendencia. Devuelve null si no hay
     * al menos 2 mediciones, igual que el "idZona = -1" del C.
     */
    public Prediccion calcularPrediccion(Zona zona) {
        // Mediciones de la zona ordenadas de más antigua a más reciente
        List<Medicion> mediciones = medicionServicio.listarPorZona(zona.getId());
        // Recorremos de la más reciente hacia atrás, tomando hasta 5
        List<Medicion> recientes = mediciones.stream()
                .sorted(Comparator.comparing(Medicion::getFecha).reversed())
                .limit(5)
                .toList();

        if (recientes.size() < 2) {
            return null; // datos insuficientes
        }

        float sumaPM25 = 0, sumaPM10 = 0, sumaCO2 = 0, sumaSO2 = 0, sumaNO2 = 0;
        float sumaFactorClim = 0, sumaFactorSoc = 0, pesoTotal = 0;
        int contador = 0;

        for (Medicion m : recientes) {
            float peso = 5.0f - contador; // 5,4,3,2,1
            Contaminantes n = m.getNiveles();
            sumaPM25 += n.getPm25() * peso;
            sumaPM10 += n.getPm10() * peso;
            sumaCO2  += n.getCo2()  * peso;
            sumaSO2  += n.getSo2()  * peso;
            sumaNO2  += n.getNo2()  * peso;
            sumaFactorClim += calcularFactorClimatico(m.getClima()) * peso;
            sumaFactorSoc  += calcularFactorSocial(m.getFactoresSociales(), zona.getTipo()) * peso;
            pesoTotal += peso;
            contador++;
        }

        float factorClim = sumaFactorClim / pesoTotal;
        float factorSoc = sumaFactorSoc / pesoTotal;
        float factorCombinado = (factorClim + factorSoc) / 2.0f;

        Contaminantes predichos = new Contaminantes();
        // Se satura al rango válido de cada setter para no lanzar excepción.
        predichos.setPm25(clamp(ajustar(sumaPM25 / pesoTotal, factorCombinado), 0, 500));
        predichos.setPm10(clamp(ajustar(sumaPM10 / pesoTotal, factorCombinado), 0, 600));
        predichos.setCo2(clamp(ajustar(sumaCO2 / pesoTotal, factorCombinado), 300, 5000));
        predichos.setSo2(clamp(ajustar(sumaSO2 / pesoTotal, factorCombinado), 0, 500));
        predichos.setNo2(clamp(ajustar(sumaNO2 / pesoTotal, factorCombinado), 0, 400));

        Prediccion pred = new Prediccion();
        pred.setIdZona(zona.getId());
        pred.setNombreZona(zona.getNombre());
        pred.setHorasProyeccion(24);
        pred.setNivelesPredichos(predichos);
        pred.setAqi(predichos.calcularAQI());
        pred.setRiesgoAlto(predichos.hayExcesoCualquiera());
        pred.setFecha(LocalDate.now());
        return pred;
    }

    /** Aplica factor combinado y el 3% de incremento por tendencia. */
    private float ajustar(float base, float factorCombinado) {
        return base * factorCombinado * 1.03f;
    }

    /** Satura un valor al rango [min, max]. */
    private float clamp(float valor, float min, float max) {
        if (valor < min) return min;
        if (valor > max) return max;
        return valor;
    }

    /** Genera y persiste predicciones para todas las zonas que tengan datos. */
    public List<Prediccion> predecirTodas(List<Zona> zonas) {
        List<Prediccion> predicciones = new ArrayList<>();
        for (Zona z : zonas) {
            Prediccion p = calcularPrediccion(z);
            if (p != null) {
                predicciones.add(p);
            }
        }
        if (!predicciones.isEmpty()) {
            List<Prediccion> historial = prediccionRepositorio.leerTodos();
            int idBase = historial.stream().mapToInt(Prediccion::getId).max().orElse(0);
            for (Prediccion p : predicciones) {
                p.setId(++idBase);
                historial.add(p);
            }
            prediccionRepositorio.guardarTodos(historial);
        }
        return predicciones;
    }
}
