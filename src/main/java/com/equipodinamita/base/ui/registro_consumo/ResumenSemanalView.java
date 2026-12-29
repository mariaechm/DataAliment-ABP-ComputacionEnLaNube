package com.equipodinamita.base.ui.registro_consumo;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.function.ToDoubleFunction;
import java.util.stream.IntStream;

import com.equipodinamita.base.Service.ConsumoDiarioService;
import com.equipodinamita.base.models.ConsumoDiario;
import com.equipodinamita.base.models.Cuenta;
import com.equipodinamita.base.ui.MainLayout;
import com.equipodinamita.base.ui.ViewToolbar;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.html.UnorderedList;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;

import jakarta.annotation.security.RolesAllowed;

/**
 * Calorías de los últimos siete días, contando hoy, y promedio diario de
 * calorías y nutrientes del cliente que inició sesión. Es solo de consulta: suma los alimentos registrados cada día con el
 * mismo cálculo del registro de consumo y no guarda nada.
 */
@Route(value = "resumen-semanal", layout = MainLayout.class)
@PageTitle("Resumen semanal")
@RolesAllowed("CLIENTE")
public class ResumenSemanalView extends VerticalLayout implements BeforeEnterObserver {

    private static final int DIAS = 7;
    private static final ZoneId ECUADOR = ZoneId.of("America/Guayaquil");
    private static final Locale ESPANOL = Locale.of("es");
    private static final DateTimeFormatter DIA_SEMANA = DateTimeFormatter.ofPattern("EEE", ESPANOL);
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("d 'de' MMMM", ESPANOL);

    private record Dia(LocalDate fecha, ConsumoDiario total) {
        float calorias() {
            return total.getCalorias();
        }

        boolean conRegistros() {
            return total.getTotalRegistros() > 0;
        }
    }

    private final ConsumoDiarioService consumoDiarioService;
    private final Div contenido = new Div();

    ResumenSemanalView(ConsumoDiarioService consumoDiarioService) {
        this.consumoDiarioService = consumoDiarioService;
        contenido.addClassNames("catalogo", "semana");

        setPadding(false);
        setSpacing(false);
        add(new ViewToolbar("Resumen semanal"), contenido);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        contenido.removeAll();
        Cuenta cuenta = VaadinSession.getCurrent().getAttribute(Cuenta.class);
        if (cuenta == null) {
            return; // ControlAcceso ya envía al inicio de sesión
        }

        LocalDate hoy = LocalDate.now(ECUADOR);
        List<Dia> dias = IntStream.range(0, DIAS)
                .mapToObj(i -> leerDia(cuenta, hoy.minusDays(DIAS - 1 - i)))
                .toList();

        Div encabezado = new Div(new H2("Tus últimos 7 días"),
                new Paragraph("Del " + FECHA.format(hoy.minusDays(DIAS - 1)) + " al " + FECHA.format(hoy)));
        encabezado.addClassName("catalogo-encabezado");

        contenido.add(encabezado, crearPromedios(dias), crearGrafico(dias, hoy),
                new Paragraph("Las calorías están redondeadas. Los promedios cuentan solo los días con registros."));
    }

    private Dia leerDia(Cuenta cuenta, LocalDate fecha) {
        ConsumoDiario total = consumoDiarioService.obtenerConsumoPorFecha(cuenta, fecha)
                .map(consumoDiarioService::calcularTotalConsumoDiarioPorFecha)
                .orElseGet(ConsumoDiario::new);
        return new Dia(fecha, total);
    }

    private static Component crearPromedios(List<Dia> dias) {
        Div datos = new Div(
                crearDato("Calorías", Math.round(promedio(dias, ConsumoDiario::getCalorias)) + " kcal"),
                crearDato("Proteínas", gramos(promedio(dias, ConsumoDiario::getProteinas))),
                crearDato("Carbohidratos", gramos(promedio(dias, ConsumoDiario::getCarbohidratos))),
                crearDato("Grasas", gramos(promedio(dias, ConsumoDiario::getGrasas))));
        datos.addClassName("semana-datos");

        Div seccion = new Div(new H3("Promedio por día"), datos);
        seccion.addClassName("semana-promedios");
        return seccion;
    }

    /** Los días sin registros no cuentan, para que no bajen el promedio. */
    private static double promedio(List<Dia> dias, ToDoubleFunction<ConsumoDiario> valor) {
        return dias.stream().filter(Dia::conRegistros).map(Dia::total).mapToDouble(valor).average().orElse(0);
    }

    private static String gramos(double valor) {
        return String.format(Locale.ROOT, "%.1f g", valor);
    }

    private static String textoTotal(List<Dia> dias) {
        double total = dias.stream().mapToDouble(Dia::calorias).sum();
        long conRegistros = dias.stream().filter(Dia::conRegistros).count();
        return "Total: " + Math.round(total) + " kcal en " + conRegistros + " de " + DIAS + " días con registros";
    }

    private static Component crearDato(String nombre, String valor) {
        Span etiqueta = new Span(nombre);
        etiqueta.addClassName("semana-dato-nombre");
        Span cifra = new Span(valor);
        cifra.addClassName("semana-dato-valor");
        Div dato = new Div(etiqueta, cifra);
        dato.addClassName("semana-dato");
        return dato;
    }

    private static Component crearGrafico(List<Dia> dias, LocalDate hoy) {
        double maximo = dias.stream().mapToDouble(Dia::calorias).max().orElse(0);

        UnorderedList barras = new UnorderedList();
        barras.addClassName("semana-barras");
        for (Dia dia : dias) {
            barras.add(crearBarra(dia, maximo, dia.fecha().equals(hoy)));
        }

        Div grafico = new Div(new H3("Calorías por día (kcal)"), new Paragraph(textoTotal(dias)), barras);
        grafico.addClassName("semana-grafico");
        return grafico;
    }

    private static ListItem crearBarra(Dia dia, double maximo, boolean esHoy) {
        Span valor = new Span(dia.conRegistros() ? String.valueOf(Math.round(dia.calorias())) : "Sin datos");
        valor.addClassName(dia.conRegistros() ? "semana-valor" : "semana-sin-datos");

        Div barra = new Div();
        barra.addClassName("semana-barra");
        double alto = maximo > 0 ? dia.calorias() / maximo : 0;
        barra.getStyle().set("--alto", String.format(Locale.ROOT, "%.4f", alto));

        Div columna = new Div(valor, barra);
        columna.addClassName("semana-columna");

        Span nombre = new Span(esHoy ? "Hoy" : nombreCorto(dia.fecha()));
        nombre.addClassName("semana-dia");
        Span numero = new Span(String.valueOf(dia.fecha().getDayOfMonth()));
        numero.addClassName("semana-numero");

        ListItem item = new ListItem(columna, nombre, numero);
        item.setTitle(FECHA.format(dia.fecha()) + ": " + valor.getText() + (dia.conRegistros() ? " kcal" : ""));
        return item;
    }

    private static String nombreCorto(LocalDate fecha) {
        String nombre = DIA_SEMANA.format(fecha).replace(".", "");
        return nombre.substring(0, 1).toUpperCase(ESPANOL) + nombre.substring(1);
    }
}
