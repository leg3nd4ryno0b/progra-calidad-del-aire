package com.contaminacion;

import com.contaminacion.modelo.Medicion;
import com.contaminacion.modelo.Zona;
import com.contaminacion.modelo.datos.Contaminantes;
import com.contaminacion.modelo.datos.DatosClimaticos;
import com.contaminacion.modelo.datos.FactoresSociales;
import com.contaminacion.servicio.MedicionServicio;
import com.contaminacion.servicio.ZonaServicio;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Carga datos de ejemplo la PRIMERA vez que se ejecuta la aplicación, para que
 * el sistema arranque ya con las 5 zonas mínimas requeridas por la consigna y
 * algunas mediciones que permitan probar promedios, predicciones y alertas.
 *
 * Si ya existen zonas (porque se persistieron en datos/zonas.dat), no hace nada.
 */
@Component
public class CargadorDatosIniciales implements CommandLineRunner {

    private final ZonaServicio zonaServicio;
    private final MedicionServicio medicionServicio;

    public CargadorDatosIniciales(ZonaServicio zonaServicio, MedicionServicio medicionServicio) {
        this.zonaServicio = zonaServicio;
        this.medicionServicio = medicionServicio;
    }

    @Override
    public void run(String... args) {
        if (!zonaServicio.listar().isEmpty()) {
            return; // ya hay datos persistidos
        }

        Zona centro = zonaServicio.registrar(new Zona(0, "Centro Histórico",
                "Av. Pichincha y Olmedo", 85000, Zona.TipoZona.COMERCIAL));
        Zona industrial = zonaServicio.registrar(new Zona(0, "Parque Industrial",
                "Calderón, vía norte", 42000, Zona.TipoZona.INDUSTRIAL));
        Zona norte = zonaServicio.registrar(new Zona(0, "La Carolina",
                "Av. Amazonas y NN.UU.", 120000, Zona.TipoZona.MIXTA));
        Zona sur = zonaServicio.registrar(new Zona(0, "Quitumbe",
                "Av. Cóndor Ñan", 200000, Zona.TipoZona.RESIDENCIAL));
        Zona valle = zonaServicio.registrar(new Zona(0, "Cumbayá",
                "Vía Interoceánica", 65000, Zona.TipoZona.RESIDENCIAL));

        // Varias mediciones por zona en días recientes (para promedios y predicción)
        sembrarMediciones(centro, new float[][]{
                {18, 50, 3800, 35, 28}, {20, 55, 4100, 42, 30}, {17, 48, 3700, 33, 26}});
        sembrarMediciones(industrial, new float[][]{
                {35, 80, 4600, 60, 45}, {38, 85, 4800, 65, 48}, {40, 90, 5000, 70, 50}});
        sembrarMediciones(norte, new float[][]{
                {14, 40, 3500, 20, 22}, {16, 44, 3900, 28, 24}, {15, 42, 3600, 25, 23}});
        sembrarMediciones(sur, new float[][]{
                {12, 38, 3300, 18, 19}, {13, 40, 3400, 22, 21}, {11, 35, 3200, 16, 18}});
        sembrarMediciones(valle, new float[][]{
                {9, 30, 3100, 12, 15}, {10, 32, 3000, 14, 16}, {8, 28, 2900, 10, 14}});
    }

    private void sembrarMediciones(Zona zona, float[][] valores) {
        int diasAtras = valores.length;
        for (float[] v : valores) {
            Medicion m = new Medicion();
            m.setIdZona(zona.getId());
            m.setFecha(LocalDate.now().minusDays(diasAtras--));
            m.setNiveles(new Contaminantes(v[0], v[1], v[2], v[3], v[4]));
            m.setClima(new DatosClimaticos(15f, 12f, 65f));
            m.setFactoresSociales(new FactoresSociales(
                    FactoresSociales.DensidadTrafico.MEDIA, false, 8,
                    FactoresSociales.Estacion.INVIERNO));
            medicionServicio.registrar(m);
        }
    }
}
