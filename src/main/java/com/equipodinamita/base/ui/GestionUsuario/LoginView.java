package com.equipodinamita.base.ui.GestionUsuario;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.equipodinamita.base.models.Cuenta;
import com.equipodinamita.base.models.RolEnum;
import com.equipodinamita.base.Service.CuentaServices;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Main;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.page.WebStorage;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.data.binder.ValueContext;
import com.vaadin.flow.data.validator.EmailValidator;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.server.auth.AnonymousAllowed;

// autoLayout = false: el login ocupa toda la pantalla, sin el menú lateral
@Route(value = "login", autoLayout = false)
@PageTitle("Iniciar sesión")
@AnonymousAllowed
public class LoginView extends Div {

    private static final Logger LOG = LoggerFactory.getLogger(LoginView.class);

    /** Nombre con el que el navegador guarda el correo recordado. La contraseña nunca se guarda. */
    private static final String CORREO_RECORDADO = "dataaliment.login.correo";

    private final CuentaServices cuentaServices;

    private final EmailField correo = new EmailField("Correo electrónico");
    private final PasswordField clave = new PasswordField("Contraseña");
    private final Checkbox recordarme = new Checkbox("Recordarme");
    private final Button entrar = new Button();
    private final Div aviso = new Div();

    private final EmailValidator formatoCorreo =
            new EmailValidator("Escribe un correo completo, como nombre@correo.com");

    public LoginView(CuentaServices cuentaServices) {
        this.cuentaServices = cuentaServices;

        addClassName("login-vista");
        configurarCampos();
        configurarBoton();
        add(crearPanelVisual(), crearPanelFormulario());
        cargarCorreoRecordado();

        // Aviso que muestra el navegador cuando pierde contacto con el servidor
        getElement().executeJs("""
                const indicador = window.Vaadin && window.Vaadin.connectionIndicator;
                if (indicador) {
                  indicador.onlineText = 'Conectado';
                  indicador.offlineText = 'Sin conexión con el sistema';
                  indicador.reconnectingText = 'Se perdió la conexión. Intentando de nuevo…';
                }
                """);
    }

    // --- PANEL VISUAL ---

    private Component crearPanelVisual() {
        Image imagen = new Image("login-alimentos.svg",
                "Ilustración de un tazón de ensalada con huevo, aguacate y tomate, rodeado de frutas y verduras");
        imagen.addClassName("login-imagen");

        H2 lema = new H2("Conoce lo que comes");
        Paragraph detalle = new Paragraph(
                "Registra tus comidas y mira cuántas calorías y nutrientes te aportan cada día.");
        Div texto = new Div(lema, detalle);
        texto.addClassName("login-lema");

        Div panel = new Div(imagen, texto);
        panel.addClassName("login-visual");
        return panel;
    }

    // --- PANEL DEL FORMULARIO ---

    private Component crearPanelFormulario() {
        // Mismo ícono, color y nombre que usa el menú del sistema
        Icon icono = VaadinIcon.CUBES.create();
        Div logo = new Div(icono, new Span("DataAliment"));
        logo.addClassName("login-logo");

        H1 titulo = new H1("Te damos la bienvenida");
        Paragraph bienvenida = new Paragraph(
                "Inicia sesión para calcular las calorías y las propiedades nutricionales de tus alimentos.");
        bienvenida.addClassName("login-bienvenida");

        // Con role="alert" los lectores de pantalla leen el mensaje cuando aparece
        aviso.addClassName("login-aviso");
        aviso.getElement().setAttribute("role", "alert");

        Button olvido = new Button("¿Olvidaste tu contraseña?", e -> mostrarAyudaClave());
        olvido.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);

        Div opciones = new Div(recordarme, olvido);
        opciones.addClassName("login-opciones");

        Paragraph registro = new Paragraph(new Span("¿No tienes cuenta? "),
                new RouterLink("Regístrate", RegistroView.class));
        registro.addClassName("login-registro");

        Div contenido = new Div(logo, titulo, bienvenida, aviso, correo, clave, opciones, entrar, registro);
        contenido.addClassName("login-contenido");

        Main panel = new Main(contenido);
        panel.addClassName("login-formulario");
        return panel;
    }

    private void configurarCampos() {
        correo.setPrefixComponent(VaadinIcon.USER.create());
        correo.setPlaceholder("ejemplo@correo.com");
        correo.getElement().setAttribute("autocomplete", "username");
        correo.setAutofocus(true);

        clave.setPrefixComponent(VaadinIcon.LOCK.create());
        clave.getElement().setAttribute("autocomplete", "current-password");
        clave.getElement().executeJs("this.i18n = {reveal: 'Mostrar contraseña'}");

        recordarme.setHelperText("Guarda solo tu correo");

        // Los mensajes los decide esta vista, no la validación propia de cada campo
        correo.setManualValidation(true);
        clave.setManualValidation(true);
        correo.setValueChangeMode(ValueChangeMode.EAGER);
        clave.setValueChangeMode(ValueChangeMode.EAGER);

        // El error de formato sale al dejar el campo y se quita apenas se corrige
        correo.addValueChangeListener(e -> {
            aviso.setText("");
            if (correo.isInvalid()) {
                validarCorreo();
            }
        });
        correo.addBlurListener(e -> {
            if (!correo.isEmpty()) {
                validarCorreo();
            }
        });
        clave.addValueChangeListener(e -> {
            aviso.setText("");
            if (clave.isInvalid()) {
                validarClave();
            }
        });
    }

    private void configurarBoton() {
        Span texto = new Span("Iniciar Sesión");
        texto.addClassName("login-boton-texto");
        Span cargando = new Span("Comprobando tus datos…");
        cargando.addClassName("login-boton-cargando");
        entrar.getElement().appendChild(texto.getElement(), cargando.getElement());

        entrar.addClassName("login-boton");
        entrar.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        entrar.setWidthFull();
        // Mientras está desactivado se ve el estado "Comprobando" (ver styles.css)
        entrar.setDisableOnClick(true);
        entrar.addClickListener(e -> iniciarSesion());

        // Enter en cualquiera de los dos campos equivale a pulsar el botón
        String enviarConEnter = "this.addEventListener('keydown', e => { if (e.key === 'Enter') $0.click(); })";
        correo.getElement().executeJs(enviarConEnter, entrar.getElement());
        clave.getElement().executeJs(enviarConEnter, entrar.getElement());
    }

    // --- VALIDACIÓN ---

    private boolean validarCorreo() {
        if (correo.isEmpty()) {
            correo.setErrorMessage("Escribe tu correo");
            correo.setInvalid(true);
            return false;
        }
        var resultado = formatoCorreo.apply(correo.getValue(), new ValueContext());
        if (resultado.isError()) {
            correo.setErrorMessage(resultado.getErrorMessage());
        }
        correo.setInvalid(resultado.isError());
        return !resultado.isError();
    }

    private boolean validarClave() {
        clave.setErrorMessage("Escribe tu contraseña");
        clave.setInvalid(clave.isEmpty());
        return !clave.isEmpty();
    }

    // --- INICIO DE SESIÓN ---

    private void iniciarSesion() {
        aviso.setText("");
        boolean correoValido = validarCorreo();
        boolean claveValida = validarClave();
        if (!correoValido || !claveValida) {
            entrar.setEnabled(true);
            if (correoValido) {
                clave.focus();
            } else {
                correo.focus();
            }
            return;
        }

        Cuenta cuenta;
        try {
            cuenta = cuentaServices.autenticar(correo.getValue(), clave.getValue());
        } catch (RuntimeException ex) {
            LOG.error("No se pudo comprobar el inicio de sesión", ex);
            mostrarError("No pudimos conectar con el sistema. Espera un momento e inténtalo de nuevo.");
            return;
        }

        if (cuenta == null) {
            mostrarError("Correo o contraseña incorrectos. Revisa los datos e inténtalo de nuevo.");
            clave.focus();
            return;
        }

        guardarCorreoRecordado();
        VaadinSession.getCurrent().setAttribute(Cuenta.class, cuenta);
        Notification.show("Bienvenido, " + cuenta.getPersona().getNombre())
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);

        if (cuenta.getPersona().getRol() == RolEnum.ADMIN) {
            UI.getCurrent().navigate("alimentos");
        } else {
            UI.getCurrent().navigate("registro-consumo");
        }
    }

    private void mostrarError(String mensaje) {
        aviso.setText(mensaje);
        entrar.setEnabled(true);
    }

    // --- RECORDARME Y AYUDA ---

    private void cargarCorreoRecordado() {
        WebStorage.getItem(CORREO_RECORDADO, guardado -> {
            if (guardado != null && !guardado.isBlank() && correo.isEmpty()) {
                correo.setValue(guardado);
                recordarme.setValue(true);
                clave.focus();
            }
        });
    }

    private void guardarCorreoRecordado() {
        if (recordarme.getValue()) {
            WebStorage.setItem(CORREO_RECORDADO, correo.getValue());
        } else {
            WebStorage.removeItem(CORREO_RECORDADO);
        }
    }

    private void mostrarAyudaClave() {
        Dialog ayuda = new Dialog();
        ayuda.setHeaderTitle("¿Olvidaste tu contraseña?");
        ayuda.setMaxWidth("420px");
        ayuda.add(new Paragraph("Por ahora la contraseña no se puede recuperar desde esta pantalla. "
                + "Comunícate con el administrador de DataAliment para que te ayude a recuperar el acceso."));

        Button cerrar = new Button("Entendido", e -> ayuda.close());
        cerrar.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        ayuda.getFooter().add(cerrar);
        ayuda.open();
    }
}
