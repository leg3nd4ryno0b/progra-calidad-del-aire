package com.contaminacion.vista;

import com.contaminacion.modelo.Alerta;
import com.contaminacion.servicio.AlertaServicio;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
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
 * Vista de alertas preventivas. Equivale a generarAlertas/listarAlertas del programa en C.
 * Analiza la última medición de cada zona y emite alertas con su recomendación.
 */
@Route(value = "alertas", layout = MainLayout.class)
@PageTitle("Alertas | Calidad del Aire")
public class AlertaView extends VerticalLayout {

    private final AlertaServicio servicio;
    private final Grid<Alerta> grid = new Grid<>(Alerta.class, false);

    public AlertaView(AlertaServicio servicio) {
        this.servicio = servicio;
        setSizeFull();
        setPadding(true);

        H2 titulo = new H2("Alertas preventivas");
        Button generar = new Button("Generar alertas", VaadinIcon.BELL.create(),
                e -> generar());
        generar.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout barra = new HorizontalLayout(titulo, generar);
        barra.setWidthFull();
        barra.setDefaultVerticalComponentAlignment(Alignment.CENTER);
        barra.expand(titulo);

        configurarGrid();
        add(barra, grid);
        actualizar();
    }

    private void configurarGrid() {
        grid.addColumn(Alerta::getId).setHeader("ID").setWidth("70px").setFlexGrow(0);
        grid.addColumn(Alerta::getNombreZona).setHeader("Zona").setAutoWidth(true);
        grid.addColumn(Alerta::getTipoContaminante).setHeader("Contaminante").setAutoWidth(true);
        grid.addComponentColumn(this::gravedad).setHeader("Gravedad").setAutoWidth(true);
        grid.addColumn(a -> String.format("%.2f", a.getNivelActual()))
                .setHeader("Nivel").setAutoWidth(true);
        grid.addColumn(a -> String.format("%.2f", a.getNivelLimite()))
                .setHeader("Límite").setAutoWidth(true);
        grid.addColumn(a -> String.format("+%.1f%%", a.getExcesoPorcentaje()))
                .setHeader("Exceso").setAutoWidth(true);
        grid.addColumn(Alerta::getRecomendacion).setHeader("Recomendación").setFlexGrow(2);
        grid.addColumn(Alerta::getFechaFormateada).setHeader("Fecha").setAutoWidth(true);
        grid.setSizeFull();
    }

    private Span gravedad(Alerta a) {
        Span s = new Span(a.getGravedadTexto());
        s.getStyle().set("font-weight", "700").set("color", switch (a.getGravedad()) {
            case MODERADA -> "var(--aqi-moderada)";
            case ALTA -> "var(--aqi-daniina)";
            case CRITICA -> "var(--aqi-muy-daniina)";
        });
        return s;
    }

    private void actualizar() {
        grid.setItems(servicio.listar());
    }

    private void generar() {
        List<Alerta> nuevas = servicio.generarAlertas();
        actualizar();
        if (nuevas.isEmpty()) {
            Notification n = Notification.show(
                    "Sin alertas: niveles dentro de los límites o sin mediciones",
                    3000, Notification.Position.TOP_END);
            n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        } else {
            Notification n = Notification.show(
                    nuevas.size() + " alerta(s) generada(s)", 3000, Notification.Position.TOP_END);
            n.addThemeVariants(NotificationVariant.LUMO_WARNING);
        }
    }
}
