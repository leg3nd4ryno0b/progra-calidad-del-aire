package com.contaminacion.vista;

import com.contaminacion.excepciones.ContaminacionException;
import com.contaminacion.modelo.Zona;
import com.contaminacion.servicio.ZonaServicio;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/**
 * Vista CRUD de zonas de monitoreo.
 * Equivale a registrarZona/listarZonas/editarZona/eliminarZona del programa en C.
 */
@Route(value = "zonas", layout = MainLayout.class)
@PageTitle("Zonas | Calidad del Aire")
public class ZonaView extends VerticalLayout {

    private final ZonaServicio servicio;
    private final Grid<Zona> grid = new Grid<>(Zona.class, false);
    private final Span aviso = new Span();

    public ZonaView(ZonaServicio servicio) {
        this.servicio = servicio;
        setSizeFull();
        setPadding(true);

        H2 titulo = new H2("Zonas de monitoreo");

        Button nueva = new Button("Nueva zona", VaadinIcon.PLUS.create(),
                e -> abrirFormulario(new Zona()));
        nueva.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout barra = new HorizontalLayout(titulo, nueva);
        barra.setWidthFull();
        barra.setDefaultVerticalComponentAlignment(Alignment.CENTER);
        barra.expand(titulo);

        configurarGrid();
        add(barra, aviso, grid);
        actualizar();
    }

    private void configurarGrid() {
        grid.addColumn(Zona::getId).setHeader("ID").setWidth("70px").setFlexGrow(0);
        grid.addColumn(Zona::getNombre).setHeader("Nombre").setAutoWidth(true);
        grid.addColumn(Zona::getUbicacion).setHeader("Ubicación").setAutoWidth(true);
        grid.addColumn(Zona::getTipoTexto).setHeader("Tipo").setAutoWidth(true);
        grid.addColumn(z -> String.format("%,d", z.getPoblacion()))
                .setHeader("Población").setAutoWidth(true);

        grid.addComponentColumn(zona -> {
            Button editar = new Button(VaadinIcon.EDIT.create(), e -> abrirFormulario(zona));
            editar.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
            Button borrar = new Button(VaadinIcon.TRASH.create(), e -> confirmarEliminar(zona));
            borrar.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL,
                    ButtonVariant.LUMO_ERROR);
            return new HorizontalLayout(editar, borrar);
        }).setHeader("Acciones").setAutoWidth(true).setFlexGrow(0);

        grid.setSizeFull();
    }

    private void actualizar() {
        grid.setItems(servicio.listar());
        int faltan = servicio.zonasFaltantes();
        if (faltan > 0) {
            aviso.setText("⚠ La consigna requiere mínimo 5 zonas. Faltan " + faltan + " por registrar.");
            aviso.getStyle().set("color", "var(--aqi-daniina)")
                    .set("font-weight", "600");
        } else {
            aviso.setText("✔ Mínimo de 5 zonas cumplido.");
            aviso.getStyle().set("color", "var(--aqi-buena)").set("font-weight", "600");
        }
    }

    private void abrirFormulario(Zona zona) {
        boolean esNueva = zona.getId() == null || zona.getId() == 0;
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(esNueva ? "Registrar zona" : "Editar zona #" + zona.getId());
        dialog.setWidth("420px");

        TextField nombre = new TextField("Nombre");
        nombre.setValue(orEmpty(zona.getNombre()));
        nombre.setRequiredIndicatorVisible(true);

        TextField ubicacion = new TextField("Ubicación");
        ubicacion.setValue(orEmpty(zona.getUbicacion()));
        ubicacion.setRequiredIndicatorVisible(true);

        IntegerField poblacion = new IntegerField("Población");
        poblacion.setMin(100);
        poblacion.setMax(10_000_000);
        poblacion.setStepButtonsVisible(true);
        if (zona.getPoblacion() > 0) poblacion.setValue(zona.getPoblacion());

        Select<Zona.TipoZona> tipo = new Select<>();
        tipo.setLabel("Tipo de zona");
        tipo.setItems(Zona.TipoZona.values());
        tipo.setItemLabelGenerator(Zona.TipoZona::getTexto);
        tipo.setValue(zona.getTipo() != null ? zona.getTipo() : Zona.TipoZona.RESIDENCIAL);

        VerticalLayout form = new VerticalLayout(nombre, ubicacion, poblacion, tipo);
        form.setPadding(false);
        dialog.add(form);

        Button guardar = new Button("Guardar", e -> {
            try {
                zona.setNombre(nombre.getValue());
                zona.setUbicacion(ubicacion.getValue());
                zona.setPoblacion(poblacion.getValue() != null ? poblacion.getValue() : 0);
                zona.setTipo(tipo.getValue());
                if (esNueva) servicio.registrar(zona);
                else servicio.editar(zona);
                actualizar();
                dialog.close();
                exito(esNueva ? "Zona registrada" : "Zona actualizada");
            } catch (ContaminacionException | IllegalArgumentException ex) {
                error(ex.getMessage());
            }
        });
        guardar.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button cancelar = new Button("Cancelar", e -> dialog.close());
        dialog.getFooter().add(cancelar, guardar);

        dialog.open();
    }

    private void confirmarEliminar(Zona zona) {
        Dialog conf = new Dialog();
        conf.setHeaderTitle("Eliminar zona");
        conf.add(new Span("¿Eliminar la zona \"" + zona.getNombre() + "\"? " +
                "Esta acción no se puede deshacer."));
        Button si = new Button("Eliminar", e -> {
            try {
                servicio.eliminar(zona.getId());
                actualizar();
                conf.close();
                exito("Zona eliminada");
            } catch (ContaminacionException ex) {
                error(ex.getMessage());
            }
        });
        si.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_PRIMARY);
        Button no = new Button("Cancelar", e -> conf.close());
        conf.getFooter().add(no, si);
        conf.open();
    }

    private String orEmpty(String s) { return s == null ? "" : s; }

    private void exito(String msg) {
        Notification n = Notification.show(msg, 2500, Notification.Position.TOP_END);
        n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private void error(String msg) {
        Notification n = Notification.show(msg, 4000, Notification.Position.MIDDLE);
        n.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
}