package com.contaminacion.vista;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.theme.lumo.LumoUtility;

/**
 * Layout principal con barra superior y menú lateral de navegación.
 * Es el "menuPrincipal()" del programa en C, ahora como interfaz gráfica.
 */
public class MainLayout extends AppLayout {

    public MainLayout() {
        setPrimarySection(Section.DRAWER);
        crearCabecera();
        crearMenu();
    }

    private void crearCabecera() {
        H1 titulo = new H1("Calidad del Aire Urbano");
        titulo.addClassName("app-header-title");
        titulo.addClassNames(LumoUtility.Margin.NONE, LumoUtility.FontSize.LARGE);

        Span subtitulo = new Span("Sistema Integral de Gestión y Predicción");
        subtitulo.addClassNames(LumoUtility.TextColor.SECONDARY, LumoUtility.FontSize.SMALL);

        VerticalLayout textos = new VerticalLayout(titulo, subtitulo);
        textos.setPadding(false);
        textos.setSpacing(false);

        HorizontalLayout header = new HorizontalLayout(new DrawerToggle(), textos);
        header.setDefaultVerticalComponentAlignment(com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment.CENTER);
        header.setWidthFull();
        header.addClassNames(LumoUtility.Padding.Horizontal.MEDIUM);
        addToNavbar(header);
    }

    private void crearMenu() {
        SideNav nav = new SideNav();

        nav.addItem(new SideNavItem("Panel general", PanelView.class,
                VaadinIcon.DASHBOARD.create()));
        nav.addItem(new SideNavItem("Zonas", ZonaView.class,
                VaadinIcon.MAP_MARKER.create()));
        nav.addItem(new SideNavItem("Mediciones", MedicionView.class,
                VaadinIcon.CLOUD.create()));
        nav.addItem(new SideNavItem("Promedios históricos", PromediosView.class,
                VaadinIcon.CHART_LINE.create()));
        nav.addItem(new SideNavItem("Predicción 24h", PrediccionView.class,
                VaadinIcon.TRENDING_UP.create()));
        nav.addItem(new SideNavItem("Alertas", AlertaView.class,
                VaadinIcon.WARNING.create()));
        nav.addItem(new SideNavItem("Reportes y exportación", ReporteView.class,
                VaadinIcon.FILE_TEXT.create()));

        VerticalLayout drawer = new VerticalLayout(nav);
        drawer.setSizeFull();
        drawer.setPadding(false);
        addToDrawer(drawer);
    }
}
