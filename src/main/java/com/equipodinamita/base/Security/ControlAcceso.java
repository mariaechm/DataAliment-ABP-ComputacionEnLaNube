package com.equipodinamita.base.Security;

import java.util.Arrays;

import org.springframework.stereotype.Component;

import com.equipodinamita.base.models.Cuenta;
import com.equipodinamita.base.models.RolEnum;
import com.equipodinamita.base.ui.GestionUsuario.LoginView;
import com.equipodinamita.base.ui.alimento.AlimentoListView;
import com.equipodinamita.base.ui.registro_consumo.RegistroConsumoListView;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import jakarta.annotation.security.RolesAllowed;

/**
 * Revisa el acceso antes de abrir cada pantalla:
 * las marcadas con @AnonymousAllowed son públicas, las marcadas con
 * @RolesAllowed exigen ese rol y las demás solo piden haber iniciado sesión.
 */
@Component
public class ControlAcceso implements VaadinServiceInitListener {

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.getSource().addUIInitListener(ui -> ui.getUI().addBeforeEnterListener(this::revisar));
    }

    private void revisar(BeforeEnterEvent event) {
        Class<?> pantalla = event.getNavigationTarget();
        if (!pantalla.isAnnotationPresent(Route.class) || pantalla.isAnnotationPresent(AnonymousAllowed.class)) {
            return;
        }

        Cuenta cuenta = VaadinSession.getCurrent().getAttribute(Cuenta.class);
        if (cuenta == null || cuenta.getPersona() == null) {
            event.forwardTo(LoginView.class);
            return;
        }

        RolEnum rol = cuenta.getPersona().getRol();
        RolesAllowed permitidos = pantalla.getAnnotation(RolesAllowed.class);
        if (permitidos != null && (rol == null || !Arrays.asList(permitidos.value()).contains(rol.name()))) {
            Notification.show("No tienes permiso para abrir esa pantalla");
            if (rol == RolEnum.ADMIN) {
                event.forwardTo(AlimentoListView.class);
            } else {
                event.forwardTo(RegistroConsumoListView.class);
            }
        }
    }
}
