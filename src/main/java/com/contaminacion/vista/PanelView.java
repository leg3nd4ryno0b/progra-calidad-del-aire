package com.contaminacion.vista;

import com.contaminacion.modelo.Medicion;
import com.contaminacion.modelo.Zona;
import com.contaminacion.servicio.AlertaServicio;
import com.contaminacion.servicio.MedicionServicio;
import com.contaminacion.servicio.ZonaServicio;
import com.contaminacion.vista.componentes.AqiBadge;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.Comparator;
import java.util.List;

/**
 * Panel general (home). Muestra indicadores clave del sistema:
 * número de zonas, mediciones, alertas y el peor AQI actual.
 */
@Route(value = "", layout = MainLayout.class)
@PageTitle("Panel | Calidad del Aire")
public class PanelView extends VerticalLayout {

    public PanelView(ZonaServicio zonaServicio,
                     MedicionServicio medicionServicio,
                     AlertaServicio alertaServicio) {
        setSizeFull();
        setPadding(true);

        List<Zona> zonas = zonaServicio.listar();
        List<Medicion> mediciones = medicionServicio.listarActivas();
        int totalAlertas = alertaServicio.listar().size();

        int peorAqi = mediciones.stream()
                .map(Medicion::getAQI)
                .max(Comparator.naturalOrder())
                .orElse(0);

        add(new H2("Panel general del sistema"));

        FlexLayout kpis = new FlexLayout();
        kpis.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        kpis.getStyle().set("gap", "1rem");
        kpis.add(
                kpi(String.valueOf(zonas.size()), "Zonas registradas",
                        zonas.size() >= 5 ? "var(--aqi-buena)" : "var(--aqi-daniina)"),
                kpi(String.valueOf(mediciones.size()), "Mediciones activas", "var(--lumo-primary-color)"),
                kpi(String.valueOf(totalAlertas), "Alertas emitidas",
                        totalAlertas == 0 ? "var(--aqi-buena)" : "var(--aqi-muy-daniina)"),
                kpiAqi(peorAqi));
        add(kpis);

        if (zonas.size() < 5) {
            Paragraph p = new Paragraph("La consigna requiere un mínimo de 5 zonas. "
                    + "Registre las zonas faltantes en la sección \"Zonas\".");
            p.getStyle().set("color", "var(--aqi-daniina)").set("font-weight", "600");
            add(p);
        }

        Paragraph descripcion = new Paragraph(
                "Sistema Integral de Gestión y Predicción de Contaminación del Aire en Zonas "
                + "Urbanas. Monitorea PM2.5, PM10, CO2, SO2 y NO2, los compara con los límites "
                + "de la OMS, predice los niveles de las próximas 24 horas, emite alertas "
                + "preventivas con recomendaciones de mitigación y exporta reportes en TXT y CSV.");
        descripcion.getStyle().set("max-width", "720px")
                .set("color", "var(--lumo-secondary-text-color)");
        add(descripcion);
    }

    private Div kpi(String valor, String etiqueta, String color) {
        Div card = new Div();
        card.addClassName("kpi-card");
        card.setWidth("220px");
        Span v = new Span(valor);
        v.addClassName("kpi-value");
        v.getStyle().set("color", color);
        Div l = new Div(new Span(etiqueta));
        l.addClassName("kpi-label");
        card.add(v, l);
        return card;
    }

    private Div kpiAqi(int aqi) {
        Div card = new Div();
        card.addClassName("kpi-card");
        card.setWidth("220px");
        Span v = new Span(String.valueOf(aqi));
        v.addClassName("kpi-value");
        v.getStyle().set("color", AqiBadge.colorDe(aqi));
        Div l = new Div(new Span("Peor AQI actual · " + AqiBadge.categoriaDe(aqi)));
        l.addClassName("kpi-label");
        card.add(v, l);
        return card;
    }
}
