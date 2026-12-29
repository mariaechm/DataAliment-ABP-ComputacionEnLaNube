package com.equipodinamita.base.ui.GestionUsuario;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;

import com.equipodinamita.base.Service.UsuarioResumenService;
import com.equipodinamita.base.models.RolEnum;
import com.equipodinamita.base.models.UsuarioResumen;
import com.equipodinamita.base.ui.MainLayout;
import com.equipodinamita.base.ui.ViewToolbar;
import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import jakarta.annotation.security.RolesAllowed;

/** Listado de usuarios para el administrador. Es solo de consulta. */
@Route(value = "usuarios", layout = MainLayout.class)
@PageTitle("Usuarios")
@RolesAllowed("ADMIN")
public class UsuarioListView extends VerticalLayout implements BeforeEnterObserver {

    /** Con menos ancho que este, el correo se muestra debajo del nombre. */
    private static final int ANCHO_TABLA = 700;

    private final UsuarioResumenService usuarioResumenService;

    private final Paragraph detalle = new Paragraph();
    private final Grid<UsuarioResumen> tabla = new Grid<>();
    private final Grid.Column<UsuarioResumen> columnaUsuario;
    private final Grid.Column<UsuarioResumen> columnaNombre;
    private final Grid.Column<UsuarioResumen> columnaCorreo;

    UsuarioListView(UsuarioResumenService usuarioResumenService) {
        this.usuarioResumenService = usuarioResumenService;

        Div encabezado = new Div(new H2("Usuarios registrados"), detalle);
        encabezado.addClassName("catalogo-encabezado");

        tabla.addClassName("tabla-datos");
        tabla.addThemeVariants(GridVariant.LUMO_NO_BORDER, GridVariant.LUMO_ROW_STRIPES,
                GridVariant.LUMO_WRAP_CELL_CONTENT);
        tabla.setSelectionMode(Grid.SelectionMode.NONE);
        tabla.setAllRowsVisible(true);
        columnaUsuario = tabla.addComponentColumn(UsuarioListView::crearUsuario).setHeader("Usuario").setFlexGrow(1);
        columnaNombre = tabla.addColumn(UsuarioListView::nombreCompleto).setHeader("Nombre").setFlexGrow(1);
        columnaCorreo = tabla.addColumn(UsuarioResumen::correo).setHeader("Correo").setFlexGrow(1);
        tabla.addColumn(usuario -> nombreRol(usuario.rol())).setHeader("Rol").setWidth("8.5rem").setFlexGrow(0);
        columnaUsuario.setVisible(false);

        Div contenido = new Div(encabezado, tabla);
        contenido.addClassName("catalogo");

        setPadding(false);
        setSpacing(false);
        add(new ViewToolbar("Usuarios"), contenido);
    }

    // Los datos se leen aquí y no en el constructor: a este punto ya se revisó el rol
    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        List<UsuarioResumen> usuarios = usuarioResumenService.listar();
        tabla.setItems(usuarios);
        detalle.setText(usuarios.size() == 1 ? "1 usuario" : usuarios.size() + " usuarios");
    }

    @Override
    protected void onAttach(AttachEvent evento) {
        super.onAttach(evento);
        var pagina = evento.getUI().getPage();
        pagina.retrieveExtendedClientDetails(datos -> ajustarAncho(datos.getWindowInnerWidth()));
        var registro = pagina.addBrowserWindowResizeListener(e -> ajustarAncho(e.getWidth()));
        addDetachListener(e -> {
            registro.remove();
            e.unregisterListener();
        });
    }

    private void ajustarAncho(int ancho) {
        boolean angosta = ancho < ANCHO_TABLA;
        columnaUsuario.setVisible(angosta);
        columnaNombre.setVisible(!angosta);
        columnaCorreo.setVisible(!angosta);
    }

    private static Component crearUsuario(UsuarioResumen usuario) {
        Span nombre = new Span(nombreCompleto(usuario));
        nombre.addClassName("catalogo-resumen-nombre");
        Span correo = new Span(usuario.correo());
        correo.addClassName("usuario-correo");

        Div bloque = new Div(nombre, correo);
        bloque.addClassName("catalogo-resumen");
        return bloque;
    }

    private static String nombreCompleto(UsuarioResumen usuario) {
        String nombre = Stream.of(usuario.nombre(), usuario.apellido())
                .filter(Objects::nonNull)
                .collect(Collectors.joining(" "));
        return nombre.isBlank() ? "Sin nombre" : nombre;
    }

    private static String nombreRol(@Nullable RolEnum rol) {
        if (rol == null) {
            return "Sin rol";
        }
        return switch (rol) {
            case ADMIN -> "Administrador";
            case CLIENTE -> "Cliente";
        };
    }
}
