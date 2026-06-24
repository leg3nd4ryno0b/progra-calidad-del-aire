package com.contaminacion.vista;

import com.contaminacion.modelo.datos.Contaminantes;
import com.contaminacion.servicio.AnalisisServicio;
import com.contaminacion.servicio.AnalisisServicio.PromedioZona;
import com.contaminacion.servicio.ZonaServicio;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/**
 * Vista de promedios históricos (últimos 30 días) comparados con los límites OMS.
 * Equivale a calcularPromediosHistoricos/compararConLimitesOMS del programa en C.
 */
@Route(value = "promedios", layout = MainLayout.class)
@PageTitle("Promedios | Calidad del Aire")
public class PromediosView extends VerticalLayout {

    public PromediosView(ZonaServicio zonaServicio, AnalisisServicio analisisServicio) {
        setSizeFull();
        setPadding(true);
        add(new H2("Promedios históricos (últimos 30 días)"));

        Paragraph limites = new Paragraph(String.format(
                "Límites OMS — PM2.5: %.0f µg/m³ · PM10: %.0f µg/m³ · CO2: %.0f ppm · "
                + "SO2: %.0f µg/m³ · NO2: %.0f µg/m³",
                Contaminantes.LIMITE_PM25, Contaminantes.LIMITE_PM10, Contaminantes.LIMITE_CO2,
                Contaminantes.LIMITE_SO2, Contaminantes.LIMITE_NO2));
        limites.getStyle().set("color", "var(--lumo-secondary-text-color)");
        add(limites);

        Grid<PromedioZona> grid = new Grid<>(PromedioZona.class, false);
        grid.addColumn(p -> p.zona().getNombre()).setHeader("Zona").setAutoWidth(true);
        grid.addComponentColumn(p -> celda(p.pm25(), p.excedePm25(), p.hayDatos()))
                .setHeader("PM2.5").setAutoWidth(true);
        grid.addComponentColumn(p -> celda(p.pm10(), p.excedePm10(), p.hayDatos()))
                .setHeader("PM10").setAutoWidth(true);
        grid.addComponentColumn(p -> celda(p.co2(), p.excedeCo2(), p.hayDatos()))
                .setHeader("CO2").setAutoWidth(true);
        grid.addComponentColumn(p -> celda(p.so2(), p.excedeSo2(), p.hayDatos()))
                .setHeader("SO2").setAutoWidth(true);
        grid.addComponentColumn(p -> celda(p.no2(), p.excedeNo2(), p.hayDatos()))
                .setHeader("NO2").setAutoWidth(true);
        grid.setSizeFull();

        grid.setItems(analisisServicio.calcularPromediosHistoricos(zonaServicio.listar()));
        add(grid);
    }

    private Span celda(float valor, boolean excede, boolean hayDatos) {
        if (!hayDatos) {
            Span s = new Span("sin datos");
            s.getStyle().set("color", "var(--lumo-tertiary-text-color)");
            return s;
        }
        Span s = new Span(String.format("%.2f", valor));
        s.getStyle().set("font-weight", "600")
                .set("color", excede ? "var(--aqi-daniina)" : "var(--aqi-buena)");
        if (excede) s.setText(s.getText() + " ⚠");
        return s;
    }
}
