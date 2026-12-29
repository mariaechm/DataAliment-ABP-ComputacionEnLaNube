package com.equipodinamita.base.ui.alimento;

import java.text.Collator;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import com.equipodinamita.base.Service.AlimentoService;
import com.equipodinamita.base.models.Alimento;
import com.equipodinamita.base.models.CategoriaEnum;
import com.equipodinamita.base.ui.Formato;
import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.html.UnorderedList;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.function.SerializableFunction;
import com.vaadin.flow.router.Location;
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.flow.router.RouterLink;

/**
 * Catálogo organizado por categorías: primero una tarjeta por categoría y, al
 * elegir una, solo sus alimentos. Lo usan la gestión del administrador y la
 * lista del cliente. La categoría abierta va en la dirección
 * (?categoria=FRUTA), así funcionan el botón Atrás y recargar la página.
 */
class CatalogoAlimentos extends Div {

    private static final String PARAMETRO = "categoria";
    private static final String ORDEN_AZ = "Nombre A-Z";
    private static final String ORDEN_ZA = "Nombre Z-A";

    /** Con menos ancho que este, cada alimento se muestra en un solo bloque. */
    private static final int ANCHO_TABLA = 1200;

    private final AlimentoService alimentoService;
    private final Class<? extends Component> vista;

    private final RouterLink volver = new RouterLink();
    private final H2 titulo = new H2();
    private final Paragraph detalle = new Paragraph();
    private final ComboBox<String> orden = new ComboBox<>();
    private final UnorderedList tarjetas = new UnorderedList();
    private final Map<CategoriaEnum, RouterLink> enlaces = new EnumMap<>(CategoriaEnum.class);
    private final Grid<Alimento> tabla = new Grid<>();
    private final Grid.Column<Alimento> columnaResumen;
    private final List<Grid.Column<Alimento>> columnasDatos;

    private @Nullable CategoriaEnum categoria;
    private boolean pantallaAngosta;

    CatalogoAlimentos(AlimentoService alimentoService, Class<? extends Component> vista) {
        this.alimentoService = alimentoService;
        this.vista = vista;
        addClassName("catalogo");

        volver.setRoute(vista);
        volver.add(VaadinIcon.ARROW_LEFT.create(), new Span("Volver a categorías"));
        volver.addClassName("catalogo-volver");

        titulo.getElement().setAttribute("tabindex", "-1"); // recibe el foco al abrir una categoría
        detalle.getElement().setAttribute("aria-live", "polite");
        Div encabezado = new Div(titulo, detalle);
        encabezado.addClassName("catalogo-encabezado");

        orden.setAriaLabel("Ordenar por");
        orden.setItems(ORDEN_AZ, ORDEN_ZA);
        orden.setValue(ORDEN_AZ);
        orden.setAllowCustomValue(false);
        orden.addValueChangeListener(e -> refrescar());

        orden.addClassName("catalogo-orden");

        tarjetas.addClassName("catalogo-tarjetas");

        tabla.addClassName("tabla-datos");
        tabla.addThemeVariants(GridVariant.LUMO_NO_BORDER, GridVariant.LUMO_ROW_STRIPES,
                GridVariant.LUMO_WRAP_CELL_CONTENT);
        tabla.setSelectionMode(Grid.SelectionMode.NONE);
        tabla.setAllRowsVisible(true);
        tabla.setEmptyStateText("Todavía no hay alimentos en esta categoría.");
        columnaResumen = tabla.addComponentColumn(this::crearResumen).setHeader("Alimento").setFlexGrow(1);
        Grid.Column<Alimento> nombre = tabla.addColumn(Alimento::getNombre).setHeader("Nombre")
                .setWidth("10rem").setFlexGrow(2);
        columnasDatos = List.of(nombre,
                columnaDato("Calorías", a -> Formato.numero(a.getCalorias()), "6.5rem"),
                columnaDato("Proteínas", a -> gramos(a.getProteinas()), "6.5rem"),
                columnaDato("Carbohidratos", a -> gramos(a.getCarbohidratos()), "8.5rem"),
                columnaDato("Grasas", a -> gramos(a.getGrasas()), "6rem"),
                columnaDato("Porción base", CatalogoAlimentos::porcion, "8.5rem"));

        add(volver, encabezado, orden, tarjetas, tabla);
    }

    /** Agrega al final de cada fila los botones que devuelva la función. */
    void setAcciones(SerializableFunction<Alimento, Component> acciones) {
        tabla.addComponentColumn(acciones::apply).setHeader("Acciones").setAutoWidth(true).setFlexGrow(0);
    }

    /** Muestra lo que pide la dirección: una categoría o, si no hay ninguna válida, las tarjetas. */
    void mostrar(Location direccion) {
        CategoriaEnum anterior = categoria;
        categoria = direccion.getQueryParameters().getSingleParameter(PARAMETRO)
                .map(CatalogoAlimentos::leerCategoria).orElse(null);
        refrescar();

        // Quien navega con teclado o lector de pantalla continúa desde el lugar correcto
        if (categoria != null) {
            enfocar(titulo);
        } else if (anterior != null) {
            enfocar(enlaces.get(anterior));
        }
    }

    /** Vuelve a leer los alimentos y actualiza las cantidades y la lista. */
    void refrescar() {
        List<Alimento> alimentos = alimentoService.findAll();
        CategoriaEnum abierta = categoria;
        boolean verTarjetas = abierta == null;

        volver.setVisible(!verTarjetas);
        tarjetas.setVisible(verTarjetas);
        orden.setVisible(!verTarjetas);
        tabla.setVisible(!verTarjetas);

        if (abierta == null) {
            titulo.setText("Categorías");
            detalle.setText("Elige una categoría para ver sus alimentos.");
            crearTarjetas(alimentos);
            return;
        }

        List<Alimento> lista = alimentos.stream()
                .filter(a -> a.getCategoria() == abierta)
                .sorted(comparador())
                .toList();

        titulo.setText(tituloDe(abierta));
        detalle.setText(cantidad(lista.size()));
        tabla.setItems(lista);
        ajustarColumnas();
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

    // --- TARJETAS ---

    private void crearTarjetas(List<Alimento> alimentos) {
        tarjetas.removeAll();
        enlaces.clear();
        for (CategoriaEnum opcion : CategoriaEnum.values()) {
            long total = alimentos.stream().filter(a -> a.getCategoria() == opcion).count();

            Span nombre = new Span(tituloDe(opcion));
            nombre.addClassName("catalogo-tarjeta-nombre");
            Span conteo = new Span(cantidad(total));
            conteo.addClassName("catalogo-tarjeta-conteo");

            RouterLink enlace = new RouterLink();
            enlace.setRoute(vista);
            enlace.setQueryParameters(QueryParameters.of(PARAMETRO, opcion.name()));
            // El color de cada categoría está en styles.css: catalogo-fruta, catalogo-verdura...
            enlace.addClassNames("catalogo-tarjeta", "catalogo-" + opcion.name().toLowerCase(Locale.ROOT));
            enlace.add(new Div(nombre, conteo), VaadinIcon.ANGLE_RIGHT.create());

            enlaces.put(opcion, enlace);
            tarjetas.add(new ListItem(enlace));
        }
    }

    // --- LISTA ---

    private Grid.Column<Alimento> columnaDato(String encabezado, SerializableFunction<Alimento, String> valor,
            String ancho) {
        return tabla.addColumn(valor::apply).setHeader(encabezado).setWidth(ancho);
    }

    private Component crearResumen(Alimento alimento) {
        Span nombre = new Span(alimento.getNombre());
        nombre.addClassName("catalogo-resumen-nombre");

        Div resumen = new Div(nombre);
        resumen.add(
                new Span(Formato.numero(alimento.getCalorias()) + " calorías en " + porcion(alimento)),
                new Span("Proteínas " + gramos(alimento.getProteinas())),
                new Span("Carbohidratos " + gramos(alimento.getCarbohidratos())),
                new Span("Grasas " + gramos(alimento.getGrasas())));
        resumen.addClassName("catalogo-resumen");
        return resumen;
    }

    private void ajustarAncho(int ancho) {
        pantallaAngosta = ancho < ANCHO_TABLA;
        ajustarColumnas();
    }

    private void ajustarColumnas() {
        columnaResumen.setVisible(pantallaAngosta);
        columnasDatos.forEach(columna -> columna.setVisible(!pantallaAngosta));
    }

    private Comparator<Alimento> comparador() {
        Collator alfabeto = Collator.getInstance(Locale.of("es"));
        Comparator<Alimento> porNombre = Comparator.comparing(Alimento::getNombre, alfabeto::compare);
        return ORDEN_ZA.equals(orden.getValue()) ? porNombre.reversed() : porNombre;
    }

    // --- TEXTOS ---

    private static String cantidad(long total) {
        if (total == 0) {
            return "Sin alimentos";
        }
        return total == 1 ? "1 alimento" : total + " alimentos";
    }

    private static String gramos(@Nullable Float valor) {
        return valor == null ? "—" : Formato.numero(valor) + " g";
    }

    private static String porcion(Alimento alimento) {
        String unidad = switch (alimento.getUnidadMedida()) {
            case GRAMOS -> "g";
            case MILILITROS -> "ml";
            case PORCION -> "porción";
            case UNIDAD -> "unidad";
        };
        return Formato.numero(alimento.getPorcionBase()) + " " + unidad;
    }

    private static String tituloDe(CategoriaEnum categoria) {
        return switch (categoria) {
            case FRUTA -> "Frutas";
            case VERDURA -> "Verduras";
            case LEGUMBRES -> "Legumbres";
            case CARNES -> "Carnes";
            case LACTEOS -> "Lácteos";
            case CEREAL -> "Cereales";
            case GRASAS -> "Grasas";
            case PESCADOS -> "Pescados";
            case OTROS -> "Otros";
        };
    }

    private static @Nullable CategoriaEnum leerCategoria(String valor) {
        try {
            return CategoriaEnum.valueOf(valor);
        } catch (IllegalArgumentException ex) {
            return null; // dirección escrita a mano con una categoría que no existe
        }
    }

    private static void enfocar(@Nullable Component componente) {
        if (componente != null) {
            componente.getElement().executeJs("setTimeout(() => this.focus())");
        }
    }
}
