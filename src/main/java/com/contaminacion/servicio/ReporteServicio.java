package com.contaminacion.servicio;

import com.contaminacion.modelo.Alerta;
import com.contaminacion.modelo.Medicion;
import com.contaminacion.modelo.Reporte;
import com.contaminacion.modelo.Zona;
import com.contaminacion.modelo.datos.Contaminantes;
import com.contaminacion.repositorio.ReporteRepositorio;
import com.contaminacion.servicio.AnalisisServicio.TipoContaminante;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Servicio de reportes: genera el resumen ejecutivo, lo persiste y produce las
 * exportaciones en TXT y CSV. Traduce exportarReporte/exportarReporteCSV de C.
 */
@Service
public class ReporteServicio {

    private final ReporteRepositorio repositorio;
    private final ZonaServicio zonaServicio;
    private final MedicionServicio medicionServicio;
    private final AlertaServicio alertaServicio;
    private final AnalisisServicio analisisServicio;

    public ReporteServicio(ReporteRepositorio repositorio,
                           ZonaServicio zonaServicio,
                           MedicionServicio medicionServicio,
                           AlertaServicio alertaServicio,
                           AnalisisServicio analisisServicio) {
        this.repositorio = repositorio;
        this.zonaServicio = zonaServicio;
        this.medicionServicio = medicionServicio;
        this.alertaServicio = alertaServicio;
        this.analisisServicio = analisisServicio;
    }

    public List<Reporte> listar() {
        return repositorio.leerTodos();
    }

    /** Construye un reporte con el estado actual del sistema y lo persiste. */
    public Reporte generarReporte() {
        List<Zona> zonas = zonaServicio.listar();
        List<Medicion> mediciones = medicionServicio.listarActivas();
        List<Alerta> alertas = alertaServicio.listar();

        float sumaPM25 = 0, sumaCO2 = 0;
        for (Medicion m : mediciones) {
            sumaPM25 += m.getNiveles().getPm25();
            sumaCO2 += m.getNiveles().getCo2();
        }
        int cont = mediciones.size();

        Reporte reporte = new Reporte();
        List<Reporte> historial = repositorio.leerTodos();
        reporte.setId(historial.stream()
                .map(Reporte::getId)
                .filter(id -> id != null)
                .mapToInt(Integer::intValue)
                .max()
                .orElse(0) + 1);
        reporte.setNumeroZonasMonitoreadas(zonas.size());
        reporte.setNumeroMediciones(cont);
        reporte.setNumeroAlertasEmitidas(alertas.size());
        reporte.setPromedioGeneralPM25(cont > 0 ? sumaPM25 / cont : 0);
        reporte.setPromedioGeneralCO2(cont > 0 ? sumaCO2 / cont : 0);
        reporte.setConclusiones(generarConclusiones(alertas.size()));

        historial.add(reporte);
        repositorio.guardarTodos(historial);
        return reporte;
    }

    /** Conclusiones automáticas según el número de alertas (idéntico a C). */
    private String generarConclusiones(int numAlertas) {
        if (numAlertas == 0) {
            return "Calidad del aire en niveles aceptables en todas las zonas";
        } else if (numAlertas < 5) {
            return "Algunas zonas presentan niveles elevados. Monitoreo continuo requerido";
        } else {
            return "ATENCIÓN: Múltiples alertas activas. Medidas urgentes necesarias";
        }
    }

    /** Genera el reporte en texto plano (reporte_contaminacion.txt en C). */
    public String generarReporteTxt(Reporte reporte) {
        List<Zona> zonas = zonaServicio.listar();
        List<Alerta> alertas = alertaServicio.listar();
        StringBuilder sb = new StringBuilder();
        String linea = "========================================================================\n";

        sb.append(linea);
        sb.append("   REPORTE GENERAL DE CONTAMINACIÓN DEL AIRE\n");
        sb.append(linea);
        sb.append("Reporte ID: ").append(reporte.getId()).append('\n');
        sb.append("Fecha: ").append(reporte.getFechaFormateada()).append("\n\n");
        sb.append("RESUMEN EJECUTIVO:\n");
        sb.append("  Zonas monitoreadas: ").append(reporte.getNumeroZonasMonitoreadas()).append('\n');
        sb.append("  Total de mediciones: ").append(reporte.getNumeroMediciones()).append('\n');
        sb.append("  Alertas emitidas: ").append(reporte.getNumeroAlertasEmitidas()).append("\n\n");
        sb.append("PROMEDIOS GENERALES:\n");
        sb.append(String.format("  PM2.5: %.2f µg/m³ (Límite OMS: %.2f)%n",
                reporte.getPromedioGeneralPM25(), Contaminantes.LIMITE_PM25));
        sb.append(String.format("  CO2:   %.2f ppm (Límite OMS: %.2f)%n%n",
                reporte.getPromedioGeneralCO2(), Contaminantes.LIMITE_CO2));
        sb.append("CONCLUSIONES:\n  ").append(reporte.getConclusiones()).append("\n\n");

        sb.append(linea).append("DETALLE POR ZONAS:\n").append(linea).append('\n');
        for (Zona z : zonas) {
            sb.append("ZONA: ").append(z.getNombre())
              .append(" (ID: ").append(z.getId()).append(")\n");
            sb.append("  Ubicación: ").append(z.getUbicacion()).append('\n');
            sb.append("  Tipo: ").append(z.getTipoTexto())
              .append(" | Población: ").append(z.getPoblacion()).append('\n');
            float promPM25 = analisisServicio.calcularPromedio(z.getId(), TipoContaminante.PM25);
            if (promPM25 >= 0) {
                sb.append(String.format("  Promedio PM2.5: %.2f µg/m³%n", promPM25));
                sb.append(String.format("  Promedio CO2:   %.2f ppm%n",
                        analisisServicio.calcularPromedio(z.getId(), TipoContaminante.CO2)));
            }
            sb.append('\n');
        }

        sb.append(linea).append("ALERTAS ACTIVAS:\n").append(linea).append('\n');
        for (Alerta a : alertas) {
            sb.append("Alerta #").append(a.getId())
              .append(" [").append(a.getGravedadTexto()).append("]\n");
            sb.append("  Zona: ").append(a.getNombreZona())
              .append(" | Contaminante: ").append(a.getTipoContaminante()).append('\n');
            sb.append(String.format("  Nivel: %.2f | Límite: %.2f%n",
                    a.getNivelActual(), a.getNivelLimite()));
            sb.append("  Acción recomendada: ").append(a.getRecomendacion()).append("\n\n");
        }
        sb.append(linea).append("Fin del reporte\n");
        return sb.toString();
    }

    /** Exporta las mediciones en formato CSV (mediciones_contaminacion.csv en C). */
    public String exportarMedicionesCsv() {
        List<Zona> zonas = zonaServicio.listar();
        StringBuilder sb = new StringBuilder();
        sb.append("ID_Medicion,ID_Zona,Zona,Fecha,PM2.5,PM10,CO2,SO2,NO2,")
          .append("Temperatura,Viento,Humedad,Densidad_Trafico,AQI,Categoria\n");

        for (Medicion m : medicionServicio.listarActivas()) {
            String nombreZona = zonas.stream()
                    .filter(z -> z.getId() != null && z.getId().equals(m.getIdZona()))
                    .map(Zona::getNombre).findFirst().orElse("Desconocida");
            Contaminantes n = m.getNiveles();
            int aqi = n.calcularAQI();
            sb.append(String.format("%d,%d,%s,%s,%.2f,%.2f,%.2f,%.2f,%.2f,%.1f,%.1f,%.1f,%s,%d,%s%n",
                    m.getId(), m.getIdZona(), nombreZona, m.getFechaFormateada(),
                    n.getPm25(), n.getPm10(), n.getCo2(), n.getSo2(), n.getNo2(),
                    m.getClima().getTemperatura(), m.getClima().getVelocidadViento(),
                    m.getClima().getHumedad(),
                    m.getFactoresSociales().getDensidadTraficoTexto(),
                    aqi, n.getCategoriaAQI()));
        }
        return sb.toString();
    }

    /** Exporta las zonas en formato CSV (zonas_monitoreo.csv en C). */
    public String exportarZonasCsv() {
        StringBuilder sb = new StringBuilder();
        sb.append("ID,Nombre,Ubicacion,Poblacion,Tipo,Promedio_PM2.5,Promedio_CO2\n");
        for (Zona z : zonaServicio.listar()) {
            float promPM25 = analisisServicio.calcularPromedio(z.getId(), TipoContaminante.PM25);
            float promCO2 = analisisServicio.calcularPromedio(z.getId(), TipoContaminante.CO2);
            sb.append(String.format("%d,%s,%s,%d,%s,%.2f,%.2f%n",
                    z.getId(), z.getNombre(), z.getUbicacion(), z.getPoblacion(),
                    z.getTipoTexto(),
                    promPM25 >= 0 ? promPM25 : 0,
                    promCO2 >= 0 ? promCO2 : 0));
        }
        return sb.toString();
    }

    /** Exporta las alertas en formato CSV (alertas_emitidas.csv en C). */
    public String exportarAlertasCsv() {
        StringBuilder sb = new StringBuilder();
        sb.append("ID,Zona,Contaminante,Nivel_Actual,Limite,Exceso_Porcentaje,")
          .append("Gravedad,Fecha,Recomendacion\n");
        for (Alerta a : alertaServicio.listar()) {
            sb.append(String.format("%d,%s,%s,%.2f,%.2f,%.2f,%s,%s,%s%n",
                    a.getId(), a.getNombreZona(), a.getTipoContaminante(),
                    a.getNivelActual(), a.getNivelLimite(), a.getExcesoPorcentaje(),
                    a.getGravedadTexto(), a.getFechaFormateada(), a.getRecomendacion()));
        }
        return sb.toString();
    }
}
