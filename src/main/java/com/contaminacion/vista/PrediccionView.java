package com.contaminacion.vista;

import com.contaminacion.modelo.Prediccion;
import com.contaminacion.modelo.datos.Contaminantes;
import com.contaminacion.servicio.AnalisisServicio;
import com.contaminacion.servicio.ZonaServicio;
import com.contaminacion.vista.componentes.AqiBadge;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.List;

/**
 * Vista de predicción a 24 horas. Equivale a predecirNivelesFuturos del programa en C.
 * Usa promedio ponderado de las últimas mediciones ajustado por factores
 * climáticos y sociales.
 */
@Route(value = "prediccion", layout = MainLayout.class)
@PageTitle("Predicción | Calidad del Aire")
public class PrediccionView extends VerticalLayout {

    private final ZonaServicio zonaServicio;
    private final AnalisisServicio analisisServicio;
    private final Grid<Prediccion> grid = new Grid<>(Prediccion.class, false);

    public PrediccionView(ZonaServicio zonaServicio, AnalisisServicio analisisServicio) {
        this.zonaServicio = zonaServicio;
        this.analisisServicio = analisisServicio;
        setSizeFull();
        setPadding(true);

        H2 titulo = new H2("Predicción de niveles (próximas 24 horas)");
        Button calcular = new Button("Calcular predicciones", VaadinIcon.PLAY.create(),
                e -> calcular());
        calcular.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout barra = new HorizontalLayout(titulo, calcular);
        barra.setWidthFull();
        barra.setDefaultVerticalComponentAlignment(Alignment.CENTER);
        barra.expand(titulo);

        Paragraph nota = new Paragraph("Algoritmo: promedio ponderado de las últimas 5 "
                + "mediciones (mayor peso a las recientes), ajustado por factores climáticos "
                + "y sociales, más un 3% por tendencia. Requiere al menos 2 mediciones por zona.");
        nota.getStyle().set("color", "var(--lumo-secondary-text-color)");

        configurarGrid();
        add(barra, nota, grid);
    }

    private void configurarGrid() {
        grid.addColumn(Prediccion::getNombreZona).setHeader("Zona").setAutoWidth(true);
        grid.addComponentColumn(p -> AqiBadge.crear(p.getAqi()))
                .setHeader("AQI previsto").setAutoWidth(true);
        grid.addComponentColumn(p -> nivel(p.getNivelesPredichos().getPm25(), Contaminantes.LIMITE_PM25))
                .setHeader("PM2.5").setAutoWidth(true);
        grid.addComponentColumn(p -> nivel(p.getNivelesPredichos().getPm10(), Contaminantes.LIMITE_PM10))
                .setHeader("PM10").setAutoWidth(true);
        grid.addComponentColumn(p -> nivel(p.getNivelesPredichos().getCo2(), Contaminantes.LIMITE_CO2))
                .setHeader("CO2").setAutoWidth(true);
        grid.addComponentColumn(p -> nivel(p.getNivelesPredichos().getSo2(), Contaminantes.LIMITE_SO2))
                .setHeader("SO2").setAutoWidth(true);
        grid.addComponentColumn(p -> nivel(p.getNivelesPredichos().getNo2(), Contaminantes.LIMITE_NO2))
                .setHeader("NO2").setAutoWidth(true);
        grid.addComponentColumn(p -> {
            Span s = new Span(p.isRiesgoAlto() ? "RIESGO ALTO" : "OK");
            s.getStyle().set("font-weight", "700")
                    .set("color", p.isRiesgoAlto() ? "var(--aqi-muy-daniina)" : "var(--aqi-buena)");
            return s;
        }).setHeader("Estado").setAutoWidth(true);
        grid.setSizeFull();
    }

    private void calcular() {
        List<Prediccion> predicciones = analisisServicio.predecirTodas(zonaServicio.listar());
        grid.setItems(predicciones);
        if (predicciones.isEmpty()) {
            Notification n = Notification.show(
                    "No hay suficientes mediciones para predecir (mínimo 2 por zona)",
                    4000, Notification.Position.MIDDLE);
            n.addThemeVariants(NotificationVariant.LUMO_WARNING);
        } else {
            Notification n = Notification.show(
                    predicciones.size() + " predicción(es) calculada(s) y guardada(s)",
                    2500, Notification.Position.TOP_END);
            n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        }
    }

    private Span nivel(float valor, float limite) {
        boolean excede = valor > limite;
        Span s = new Span(String.format("%.2f", valor));
        s.getStyle().set("font-weight", "600")
                .set("color", excede ? "var(--aqi-daniina)" : "var(--aqi-buena)");
        if (excede) s.setText(s.getText() + " ⚠");
        return s;
    }
}
