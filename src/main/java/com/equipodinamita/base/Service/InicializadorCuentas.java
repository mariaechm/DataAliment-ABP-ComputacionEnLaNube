package com.equipodinamita.base.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

/**
 * Prepara las cuentas al arrancar: cifra las claves que sigan en texto plano y
 * crea el primer administrador si todavía no hay ninguno.
 */
@Component
public class InicializadorCuentas implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(InicializadorCuentas.class);

    private final CuentaServices cuentaServices;
    private final String adminEmail;
    private final String adminPassword;

    public InicializadorCuentas(CuentaServices cuentaServices,
            @Value("${app.admin.email}") String adminEmail,
            @Value("${app.admin.password}") String adminPassword) {
        this.cuentaServices = cuentaServices;
        this.adminEmail = adminEmail.trim();
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        int cifradas = cuentaServices.cifrarClavesPendientes();
        if (cifradas > 0) {
            log.info("Claves cifradas de cuentas existentes: {}", cifradas);
        }
        crearAdministradorInicial();
    }

    private void crearAdministradorInicial() {
        if (cuentaServices.existeAdministrador()) {
            return;
        }
        if (adminEmail.isBlank() || adminPassword.isBlank()) {
            log.warn("No hay administrador. Define ADMIN_EMAIL y ADMIN_PASSWORD para crearlo.");
            return;
        }
        try {
            cuentaServices.crearAdministrador(adminEmail, adminPassword);
            log.info("Administrador inicial creado");
        } catch (DataIntegrityViolationException e) {
            // El correo es único en la base: si dos instancias arrancan a la vez,
            // una lo crea y la otra llega aquí.
            if (cuentaServices.existeAdministrador()) {
                log.info("Otra instancia ya creó el administrador inicial");
            } else {
                log.warn("ADMIN_EMAIL pertenece a una cuenta que no es de administrador. Usa otro correo.");
            }
        }
    }
}
