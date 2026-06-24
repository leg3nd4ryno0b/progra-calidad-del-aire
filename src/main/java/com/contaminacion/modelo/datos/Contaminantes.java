package com.contaminacion.modelo.datos;

import java.io.Serializable;

/**
 * Niveles de contaminantes atmosféricos.
 * Contiene los límites de la OMS como constantes.
 * Aplica ENCAPSULAMIENTO con validación de rangos.
 */
public class Contaminantes implements Serializable {

    private static final long serialVersionUID = 1L;

    // ── Límites OMS (μg/m³ salvo CO2 en ppm) ──────────────────────────────
    public static final float LIMITE_PM25 = 15.0f;
    public static final float LIMITE_PM10 = 45.0f;
    public static final float LIMITE_CO2  = 4000.0f;
    public static final float LIMITE_SO2  = 40.0f;
    public static final float LIMITE_NO2  = 25.0f;

    private float pm25;  // Partículas finas (μg/m³)
    private float pm10;  // Partículas gruesas (μg/m³)
    private float co2;   // Dióxido de carbono (ppm)
    private float so2;   // Dióxido de azufre (μg/m³)
    private float no2;   // Dióxido de nitrógeno (μg/m³)

    public Contaminantes() {}

    public Contaminantes(float pm25, float pm10, float co2, float so2, float no2) {
        this.pm25 = pm25;
        this.pm10 = pm10;
        this.co2  = co2;
        this.so2  = so2;
        this.no2  = no2;
    }

    // ── Getters / Setters con validación ──────────────────────────────────
    public float getPm25() { return pm25; }
    public void setPm25(float pm25) {
        if (pm25 < 0 || pm25 > 500) throw new IllegalArgumentException("PM2.5 fuera de rango (0-500)");
        this.pm25 = pm25;
    }

    public float getPm10() { return pm10; }
    public void setPm10(float pm10) {
        if (pm10 < 0 || pm10 > 600) throw new IllegalArgumentException("PM10 fuera de rango (0-600)");
        this.pm10 = pm10;
    }

    public float getCo2() { return co2; }
    public void setCo2(float co2) {
        if (co2 < 300 || co2 > 5000) throw new IllegalArgumentException("CO2 fuera de rango (300-5000)");
        this.co2 = co2;
    }

    public float getSo2() { return so2; }
    public void setSo2(float so2) {
        if (so2 < 0 || so2 > 500) throw new IllegalArgumentException("SO2 fuera de rango (0-500)");
        this.so2 = so2;
    }

    public float getNo2() { return no2; }
    public void setNo2(float no2) {
        if (no2 < 0 || no2 > 400) throw new IllegalArgumentException("NO2 fuera de rango (0-400)");
        this.no2 = no2;
    }

    // ── Métodos de consulta ───────────────────────────────────────────────
    public boolean pm25ExcedeLimite() { return pm25 > LIMITE_PM25; }
    public boolean pm10ExcedeLimite() { return pm10 > LIMITE_PM10; }
    public boolean co2ExcedeLimite()  { return co2  > LIMITE_CO2;  }
    public boolean so2ExcedeLimite()  { return so2  > LIMITE_SO2;  }
    public boolean no2ExcedeLimite()  { return no2  > LIMITE_NO2;  }

    public boolean hayExcesoCualquiera() {
        return pm25ExcedeLimite() || pm10ExcedeLimite() ||
               co2ExcedeLimite()  || so2ExcedeLimite()  || no2ExcedeLimite();
    }

    /**
     * Calcula el AQI (Índice de Calidad del Aire) como el peor ratio vs límite OMS * 100.
     */
    public int calcularAQI() {
        float[] ratios = {
            pm25 / LIMITE_PM25,
            pm10 / LIMITE_PM10,
            co2  / LIMITE_CO2,
            so2  / LIMITE_SO2,
            no2  / LIMITE_NO2
        };
        float max = 0;
        for (float r : ratios) if (r > max) max = r;
        return (int)(max * 100);
    }

    public String getCategoriaAQI() {
        int aqi = calcularAQI();
        if (aqi <= 50)  return "Buena";
        if (aqi <= 100) return "Moderada";
        if (aqi <= 150) return "Dañina para grupos sensibles";
        if (aqi <= 200) return "Dañina";
        if (aqi <= 300) return "Muy dañina";
        return "Peligrosa";
    }

    @Override
    public String toString() {
        return String.format("PM2.5=%.2f | PM10=%.2f | CO2=%.2f | SO2=%.2f | NO2=%.2f",
                pm25, pm10, co2, so2, no2);
    }
}
