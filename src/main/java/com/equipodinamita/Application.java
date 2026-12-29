package com.equipodinamita;

import com.vaadin.flow.theme.lumo.Lumo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.server.AppShellSettings;

import java.io.IOException;
import java.io.UncheckedIOException;

import org.springframework.core.io.ClassPathResource;
import org.springframework.util.DigestUtils;

@SpringBootApplication
@StyleSheet(Lumo.STYLESHEET) // Use Aura.STYLESHEET to use Aura instead
@StyleSheet(Lumo.UTILITY_STYLESHEET)
public class Application implements AppShellConfigurator {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    // El navegador guarda styles.css durante una hora. La versión sale del contenido:
    // si los estilos cambian, cambia la dirección y se descargan de nuevo.
    @Override
    public void configurePage(AppShellSettings pagina) {
        try (var estilos = new ClassPathResource("META-INF/resources/styles.css").getInputStream()) {
            pagina.addLink("stylesheet", "styles.css?v=" + DigestUtils.md5DigestAsHex(estilos));
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

}
