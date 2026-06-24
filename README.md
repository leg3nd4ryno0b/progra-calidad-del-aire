# Sistema Integral de Gestión y Predicción de Contaminación del Aire en Zonas Urbanas

Migración a **Java 21 + Vaadin** del programa original de **Programación 1 (ISWZ1102)** escrito en C.
Aplica POO completa: abstracción, encapsulamiento, herencia, polimorfismo, genéricos, excepciones propias y validaciones.

---

## Stack tecnológico

| Componente | Versión | Rol |
|------------|---------|-----|
| Java | 21 (LTS) | Lenguaje |
| Spring Boot | 3.3.5 | Inyección de dependencias y arranque |
| Vaadin Flow | 24.5.3 | Interfaz gráfica (100% Java, sin HTML/JS) |
| Maven | 3.9+ | Construcción |

---

## Cómo ejecutar

Requisitos: **JDK 21** y conexión a internet la primera vez (descarga de dependencias).

```bash
# 1. Entrar a la carpeta del proyecto
cd sistema-contaminacion-aire

# 2. Ejecutar en modo desarrollo (abre el navegador solo)
./mvnw spring-boot:run        # Linux / macOS
mvnw.cmd spring-boot:run      # Windows
```

Luego abrir: **http://localhost:8080**

Para generar un `.jar` ejecutable de producción:

```bash
./mvnw clean package -Pproduction
java -jar target/sistema-contaminacion-aire-1.0.0.jar
```

> La primera ejecución carga automáticamente **5 zonas de ejemplo** con mediciones
> (clase `CargadorDatosIniciales`) para cumplir el mínimo de la consigna y poder
> probar de inmediato promedios, predicciones y alertas. Si ya hay datos guardados
> en `datos/`, no vuelve a sembrar.

---

## Estructura de paquetes

```
com.contaminacion
├── Application.java                Punto de entrada Spring Boot
├── CargadorDatosIniciales.java     Siembra datos demo en el primer arranque
│
├── modelo/                         ENTIDADES (herencia + polimorfismo)
│   ├── EntidadBase.java            Clase abstracta base (id + getDescripcion abstracto)
│   ├── Zona.java                   extends EntidadBase, enum TipoZona
│   ├── Medicion.java               extends EntidadBase, composición de datos
│   ├── Prediccion.java             extends EntidadBase
│   ├── Alerta.java                 extends EntidadBase, enum Gravedad polimórfico
│   ├── Reporte.java                extends EntidadBase
│   └── datos/                      OBJETOS DE VALOR (encapsulamiento + validación)
│       ├── Contaminantes.java      Límites OMS, cálculo de AQI
│       ├── DatosClimaticos.java
│       └── FactoresSociales.java   enums DensidadTrafico y Estacion
│
├── excepciones/                    JERARQUÍA DE EXCEPCIONES (herencia)
│   ├── ContaminacionException.java        (base)
│   ├── ValidacionException.java
│   ├── EntidadNoEncontradaException.java
│   ├── DatosInsuficientesException.java
│   └── PersistenciaException.java
│
├── repositorio/                    PERSISTENCIA (abstracción + genéricos)
│   ├── RepositorioBase<T>.java     Genérico abstracto; serializa a archivos .dat
│   ├── ZonaRepositorio.java        → datos/zonas.dat
│   ├── MedicionRepositorio.java    → datos/mediciones.dat
│   ├── AlertaRepositorio.java      → datos/alertas.dat
│   ├── PrediccionRepositorio.java  → datos/predicciones.dat
│   └── ReporteRepositorio.java     → datos/reportes.dat
│
├── servicio/                       LÓGICA DE NEGOCIO (todo el código del C)
│   ├── ZonaServicio.java           CRUD + regla de mínimo 5 zonas
│   ├── MedicionServicio.java       CRUD + eliminación lógica (campo activa)
│   ├── AnalisisServicio.java       Factores climático/social, promedios 30 días, predicción 24h
│   ├── AlertaServicio.java         Alertas preventivas + recomendaciones de mitigación
│   └── ReporteServicio.java        Reporte TXT + exportación CSV
│
└── vista/                          INTERFAZ GRÁFICA (Vaadin)
    ├── MainLayout.java             Menú lateral (equivale a menuPrincipal del C)
    ├── PanelView.java              Panel con KPIs (ruta "/")
    ├── ZonaView.java               Gestión de zonas
    ├── MedicionView.java           Gestión de mediciones
    ├── PromediosView.java          Promedios históricos vs límites OMS
    ├── PrediccionView.java         Predicción de 24 horas
    ├── AlertaView.java             Alertas y recomendaciones
    ├── ReporteView.java            Reportes y descargas TXT/CSV
    └── componentes/AqiBadge.java   Utilidad visual de color por AQI
```

---

## Correspondencia con el programa original en C

| Función en C | Equivalente en Java |
|--------------|---------------------|
| `registrarZona / editarZona / eliminarZona / obtenerZonas` | `ZonaServicio` + `ZonaView` |
| `registrarMedicion / editar / eliminar` (campo `activa`) | `MedicionServicio` + `MedicionView` |
| `calcularAQI` (peor ratio × 100) | `Contaminantes.calcularAQI()` |
| `calcularFactorClimatico` | `AnalisisServicio.calcularFactorClimatico()` |
| `calcularFactorSocial` | `AnalisisServicio.calcularFactorSocial()` |
| `calcularPromedioContaminante` (30 días) | `AnalisisServicio.calcularPromedio()` |
| `calcularPrediccion` (ponderado + factores + 3%) | `AnalisisServicio.calcularPrediccion()` |
| `generarAlertas / verificarYEmitirAlerta` | `AlertaServicio.generarAlertas()` |
| `generarRecomendaciones` | `AlertaServicio.generarRecomendacion()` |
| `exportarReporte` (TXT) | `ReporteServicio.generarReporteTxt()` |
| `exportarReporteCSV` (3 CSV) | `ReporteServicio.exportar*Csv()` |
| Archivos `.dat` con `fwrite/fread` | `RepositorioBase<T>` (serialización Java) |

---

## Requerimientos funcionales de la consigna — cobertura

- ✔ **Monitoreo actual**: niveles por zona comparados con límites OMS (Panel, Mediciones).
- ✔ **Predicción 24 h**: promedio ponderado ajustado por clima y factores sociales (Predicción).
- ✔ **Alertas preventivas**: cuando un contaminante excede el límite, con gravedad por % de exceso.
- ✔ **Promedios históricos 30 días** vs OMS (Promedios).
- ✔ **Recomendaciones de mitigación** por contaminante y nivel de exceso.
- ✔ **Exportación de datos**: reporte TXT + 3 archivos CSV descargables.
- ✔ **Mínimo 5 zonas**: validado y sembrado automáticamente.

---

## Límites OMS usados (constantes en `Contaminantes`)

| Contaminante | Límite |
|--------------|--------|
| PM2.5 | 15.0 µg/m³ |
| PM10 | 45.0 µg/m³ |
| CO2 | 4000.0 ppm |
| SO2 | 40.0 µg/m³ |
| NO2 | 25.0 µg/m³ |

---

**ISWZ1102 – Programación 1 · Resultado de carrera RC2**
