package com.contaminacion.vista;

import com.contaminacion.excepciones.ContaminacionException;
import com.contaminacion.modelo.Medicion;
import com.contaminacion.modelo.Zona;
import com.contaminacion.modelo.datos.Contaminantes;
import com.contaminacion.modelo.datos.DatosClimaticos;
import com.contaminacion.modelo.datos.FactoresSociales;
import com.contaminacion.servicio.MedicionServicio;
import com.contaminacion.servicio.ZonaServicio;
import com.contaminacion.vista.componentes.AqiBadge;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.time.LocalDate;
import java.util.List;

/**
 * Vista CRUD de mediciones. Equivale a registrarMedicion/listarMediciones/
 * editarMedicionDeZona/eliminarMedicionDeZona del programa en C.
 * La eliminación es lógica (campo "activa").
 */
@Route(value = "mediciones", layout = MainLayout.class)
@PageTitle("Mediciones | Calidad del Aire")
public class MedicionView extends VerticalLayout {

    private final MedicionServicio servicio;
    private final ZonaServicio zonaServicio;
    private final Grid<Medicion> grid = new Grid<>(Medicion.class, false);

    public MedicionView(MedicionServicio servicio, ZonaServicio zonaServicio) {
        this.servicio = servicio;
        this.zonaServicio = zonaServicio;
        setSizeFull();
        setPadding(true);

        H2 titulo = new H2("Mediciones de contaminación");
        Button nueva = new Button("Nueva medición", VaadinIcon.PLUS.create(),
                e -> abrirFormulario(new Medicion()));
        nueva.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout barra = new HorizontalLayout(titulo, nueva);
        barra.setWidthFull();
        barra.setDefaultVerticalComponentAlignment(Alignment.CENTER);
        barra.expand(titulo);

        configurarGrid();
        add(barra, grid);
        actualizar();
    }

    private void configurarGrid() {
        grid.addColumn(Medicion::getId).setHeader("ID").setWidth("70px").setFlexGrow(0);
        grid.addColumn(m -> nombreZona(m.getIdZona())).setHeader("Zona").setAutoWidth(true);
        grid.addColumn(Medicion::getFechaFormateada).setHeader("Fecha").setAutoWidth(true);
        grid.addColumn(m -> String.format("%.1f", m.getNiveles().getPm25()))
                .setHeader("PM2.5").setAutoWidth(true);
        grid.addColumn(m -> String.format("%.1f", m.getNiveles().getCo2()))
                .setHeader("CO2").setAutoWidth(true);
        grid.addComponentColumn(m -> AqiBadge.crear(m.getAQI()))
                .setHeader("AQI").setAutoWidth(true);

        grid.addComponentColumn(m -> {
            Button editar = new Button(VaadinIcon.EDIT.create(), e -> abrirFormulario(m));
            editar.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
            Button borrar = new Button(VaadinIcon.TRASH.create(), e -> {
                try {
                    servicio.eliminar(m.getId());
                    actualizar();
                    exito("Medición descartada");
                } catch (ContaminacionException ex) { error(ex.getMessage()); }
            });
            borrar.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL,
                    ButtonVariant.LUMO_ERROR);
            return new HorizontalLayout(editar, borrar);
        }).setHeader("Acciones").setAutoWidth(true).setFlexGrow(0);

        grid.setSizeFull();
    }

    private void actualizar() {
        grid.setItems(servicio.listarActivas());
    }

    private String nombreZona(int idZona) {
        return zonaServicio.buscarPorId(idZona).map(Zona::getNombre)
                .orElse("Zona " + idZona);
    }

    private void abrirFormulario(Medicion medicion) {
        List<Zona> zonas = zonaServicio.listar();
        if (zonas.isEmpty()) {
            error("Primero debe registrar al menos una zona");
            return;
        }
        boolean esNueva = medicion.getId() == null || medicion.getId() == 0;
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(esNueva ? "Registrar medición" : "Editar medición #" + medicion.getId());
        dialog.setWidth("640px");

        // Zona + fecha
        Select<Zona> zona = new Select<>();
        zona.setLabel("Zona");
        zona.setItems(zonas);
        zona.setItemLabelGenerator(Zona::getNombre);
        zonas.stream().filter(z -> z.getId() != null && z.getId() == medicion.getIdZona()).findFirst()
                .ifPresentOrElse(zona::setValue, () -> zona.setValue(zonas.get(0)));

        DatePicker fecha = new DatePicker("Fecha");
        fecha.setValue(medicion.getFecha() != null ? medicion.getFecha() : LocalDate.now());
        fecha.setMax(LocalDate.now());

        // Contaminantes
        Contaminantes c = medicion.getNiveles();
        NumberField pm25 = numero("PM2.5 (µg/m³)", c.getPm25(), 0, 500);
        NumberField pm10 = numero("PM10 (µg/m³)", c.getPm10(), 0, 600);
        NumberField co2 = numero("CO2 (ppm)", c.getCo2() > 0 ? c.getCo2() : 400, 300, 5000);
        NumberField so2 = numero("SO2 (µg/m³)", c.getSo2(), 0, 500);
        NumberField no2 = numero("NO2 (µg/m³)", c.getNo2(), 0, 400);

        // Clima
        DatosClimaticos cl = medicion.getClima();
        NumberField temp = numero("Temperatura (°C)", cl.getTemperatura(), -20, 50);
        NumberField viento = numero("Viento (km/h)", cl.getVelocidadViento(), 0, 150);
        NumberField humedad = numero("Humedad (%)", cl.getHumedad(), 0, 100);

        // Factores sociales
        FactoresSociales fs = medicion.getFactoresSociales();
        Select<FactoresSociales.DensidadTrafico> trafico = new Select<>();
        trafico.setLabel("Densidad de tráfico");
        trafico.setItems(FactoresSociales.DensidadTrafico.values());
        trafico.setItemLabelGenerator(d -> switch (d) {
            case ALTA -> "Alta"; case MEDIA -> "Media"; case BAJA -> "Baja";
        });
        trafico.setValue(fs.getDensidadTrafico());

        IntegerField hora = new IntegerField("Hora del día (0-23)");
        hora.setMin(0); hora.setMax(23);
        hora.setValue(fs.getHoraDelDia());

        Select<FactoresSociales.Estacion> estacion = new Select<>();
        estacion.setLabel("Estación");
        estacion.setItems(FactoresSociales.Estacion.values());
        estacion.setItemLabelGenerator(e -> switch (e) {
            case VERANO -> "Verano"; case INVIERNO -> "Invierno";
            case PRIMAVERA -> "Primavera"; case OTONO -> "Otoño";
        });
        estacion.setValue(fs.getEstacion());

        Checkbox festivo = new Checkbox("¿Día festivo?");
        festivo.setValue(fs.isEsDiaFestivo());

        FormLayout grupoContaminantes = new FormLayout(pm25, pm10, co2, so2, no2);
        FormLayout grupoClima = new FormLayout(temp, viento, humedad);
        FormLayout grupoSocial = new FormLayout(trafico, hora, estacion, festivo);
        FormLayout grupoBasico = new FormLayout(zona, fecha);

        VerticalLayout cuerpo = new VerticalLayout(
                grupoBasico,
                new H4("Contaminantes"), grupoContaminantes,
                new H4("Datos climáticos"), grupoClima,
                new H4("Factores sociales"), grupoSocial);
        cuerpo.setPadding(false);
        dialog.add(cuerpo);

        Button guardar = new Button("Guardar", e -> {
            try {
                medicion.setIdZona(zona.getValue().getId());
                medicion.setFecha(fecha.getValue());

                Contaminantes niveles = new Contaminantes();
                niveles.setPm25(flt(pm25)); niveles.setPm10(flt(pm10));
                niveles.setCo2(flt(co2)); niveles.setSo2(flt(so2)); niveles.setNo2(flt(no2));
                medicion.setNiveles(niveles);

                DatosClimaticos clima = new DatosClimaticos();
                clima.setTemperatura(flt(temp)); clima.setVelocidadViento(flt(viento));
                clima.setHumedad(flt(humedad));
                medicion.setClima(clima);

                FactoresSociales factores = new FactoresSociales();
                factores.setDensidadTrafico(trafico.getValue());
                factores.setHoraDelDia(hora.getValue() != null ? hora.getValue() : 12);
                factores.setEstacion(estacion.getValue());
                factores.setEsDiaFestivo(festivo.getValue());
                medicion.setFactoresSociales(factores);

                if (esNueva) servicio.registrar(medicion);
                else servicio.editar(medicion);
                actualizar();
                dialog.close();
                exito(esNueva ? "Medición registrada" : "Medición actualizada");
            } catch (ContaminacionException | IllegalArgumentException ex) {
                error(ex.getMessage());
            }
        });
        guardar.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button cancelar = new Button("Cancelar", e -> dialog.close());
        dialog.getFooter().add(cancelar, guardar);
        dialog.open();
    }

    private NumberField numero(String label, float valor, float min, float max) {
        NumberField f = new NumberField(label);
        f.setMin(min); f.setMax(max);
        f.setValue((double) valor);
        f.setStepButtonsVisible(true);
        return f;
    }

    private float flt(NumberField f) {
        return f.getValue() != null ? f.getValue().floatValue() : 0f;
    }

    private void exito(String msg) {
        Notification n = Notification.show(msg, 2500, Notification.Position.TOP_END);
        n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private void error(String msg) {
        Notification n = Notification.show(msg, 4000, Notification.Position.MIDDLE);
        n.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
}