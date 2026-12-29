package com.equipodinamita.base;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Dirección para el health check del balanceador. Responde sin crear una sesión
 * de Vaadin en cada consulta.
 */
@RestController
public class SaludController {

    @GetMapping("/salud")
    public String salud() {
        return "OK";
    }
}
