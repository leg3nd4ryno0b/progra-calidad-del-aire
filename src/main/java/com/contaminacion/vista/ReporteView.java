package com.contaminacion.vista;

import com.contaminacion.modelo.Reporte;
import com.contaminacion.servicio.ReporteServicio;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamResource;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

/**
 * Vista de reportes y exportación de datos.
 * Equivale a exportarReporte/exportarReporteCSV/visualizarReportes del programa en C.
 * Genera descargas en TXT (reporte) y CSV (mediciones, zonas, alertas).
 */
@Route(value = "reportes", layout = MainLayout.class)
@PageTitle("Reportes | Calidad del Aire")
public class ReporteView extends VerticalLayout {

    private final ReporteServicio servicio;
    private final Grid<Reporte> grid = new Grid<>(Reporte.class, false);
    private final HorizontalLayout descargas = new HorizontalLayout();

    public ReporteView(ReporteServicio servicio) {
        this.servicio = servicio;
        setSizeFull();
        setPadding(true);

        add(new H2("Reportes y exportación de datos"));

        Button generar = new Button("Generar reporte", VaadinIcon.FILE_PROCESS.create(),
                e -> generar());
        generar.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        add(generar);

        Paragraph nota = new Paragraph("Genere un reporte para producir el resumen ejecutivo "
                + "y habilitar las descargas en TXT y CSV (mediciones, zonas y alertas).");
        nota.getStyle().set("color", "var(--lumo-secondary-text-color)");
        add(nota);

        add(descargas);
        configurarGrid();
        add(grid);
        actualizar();
    }

    private void configurarGrid() {
        grid.addColumn(Reporte::getId).setHeader("ID").setWidth("70px").setFlexGrow(0);
        grid.addColumn(Reporte::getFechaFormateada).setHeader("Fecha").setAutoWidth(true);
        grid.addColumn(Reporte::getNumeroZonasMonitoreadas).setHeader("Zonas").setAutoWidth(true);
        grid.addColumn(Reporte::getNumeroMediciones).setHeader("Mediciones").setAutoWidth(true);
        grid.addColumn(Reporte::getNumeroAlertasEmitidas).setHeader("Alertas").setAutoWidth(true);
        grid.addColumn(r -> String.format("%.2f", r.getPromedioGeneralPM25()))
                .setHeader("Prom. PM2.5").setAutoWidth(true);
        grid.addColumn(r -> String.format("%.2f", r.getPromedioGeneralCO2()))
                .setHeader("Prom. CO2").setAutoWidth(true);
        grid.addColumn(Reporte::getConclusiones).setHeader("Conclusiones").setFlexGrow(2);
        grid.setSizeFull();
    }

    private void actualizar() {
        grid.setItems(servicio.listar());
    }

    private void generar() {
        Reporte reporte = servicio.generarReporte();
        actualizar();
        construirDescargas(reporte);
        Notification n = Notification.show("Reporte #" + reporte.getId() + " generado",
                2500, Notification.Position.TOP_END);
        n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private void construirDescargas(Reporte reporte) {
        descargas.removeAll();
        descargas.add(
                enlace("reporte_contaminacion.txt", servicio.generarReporteTxt(reporte),
                        "Reporte TXT", VaadinIcon.FILE_TEXT),
                enlace("mediciones_contaminacion.csv", servicio.exportarMedicionesCsv(),
                        "Mediciones CSV", VaadinIcon.TABLE),
                enlace("zonas_monitoreo.csv", servicio.exportarZonasCsv(),
                        "Zonas CSV", VaadinIcon.TABLE),
                enlace("alertas_emitidas.csv", servicio.exportarAlertasCsv(),
                        "Alertas CSV", VaadinIcon.TABLE));
    }

    private Anchor enlace(String nombreArchivo, String contenido, String texto, VaadinIcon icono) {
        StreamResource recurso = new StreamResource(nombreArchivo,
                () -> new ByteArrayInputStream(contenido.getBytes(StandardCharsets.UTF_8)));
        Anchor anchor = new Anchor(recurso, "");
        anchor.getElement().setAttribute("download", true);
        Button boton = new Button(texto, icono.create());
        boton.addThemeVariants(ButtonVariant.LUMO_SUCCESS);
        anchor.add(boton);
        return anchor;
    }
}
