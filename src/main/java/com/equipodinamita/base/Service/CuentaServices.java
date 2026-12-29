package com.equipodinamita.base.Service;


import java.sql.Date;
import java.util.regex.Pattern;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.equipodinamita.base.models.Cuenta;
import com.equipodinamita.base.models.Persona;
import com.equipodinamita.base.models.RolEnum;
import com.equipodinamita.base.Repository.CuentaRepository;
import com.equipodinamita.base.Repository.PersonaRepository;



@Service
public class CuentaServices {

    private static final Pattern FORMATO_BCRYPT = Pattern.compile("\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}");

    private final CuentaRepository cuentaRepository;
    private final PersonaRepository personaRepository;
    private final BCryptPasswordEncoder cifrador = new BCryptPasswordEncoder();

    public CuentaServices(CuentaRepository cuentaRepository, PersonaRepository personaRepository) {
        this.cuentaRepository = cuentaRepository;
        this.personaRepository = personaRepository;
    }


      //Login

    public Cuenta autenticar(String email, String password ){
        return cuentaRepository.findByEmail(email)
                .filter(cuenta -> cifrador.matches(password, cuenta.getPassword()))
                .orElse(null);
    }


    @Transactional
    public boolean registrar(String nombre, String apellido, Float estaturaCm, Float pesoKg, Date fechaNacimiento, String telefono, String email, String password) {
        if (cuentaRepository.findByEmail(email).isPresent()) {
            return false;
        }
        Persona nuevaPersona = new Persona();
        nuevaPersona.setNombre(nombre);
        nuevaPersona.setApellido(apellido);
        nuevaPersona.setEstaturaCm(estaturaCm);
        nuevaPersona.setPesoKg(pesoKg);
        nuevaPersona.setFechaNacimiento(fechaNacimiento);
        nuevaPersona.setTelefono(telefono);
        nuevaPersona.setRol(RolEnum.CLIENTE);

        guardarCuenta(nuevaPersona, email, password);
        return true;
    }

    public boolean existeAdministrador() {
        return cuentaRepository.existsByPersona_Rol(RolEnum.ADMIN);
    }

    @Transactional
    public void crearAdministrador(String email, String password) {
        Persona persona = new Persona();
        persona.setNombre("Administrador");
        persona.setApellido("Principal");
        persona.setRol(RolEnum.ADMIN);

        guardarCuenta(persona, email, password);
    }

    /**
     * Cifra las claves guardadas en texto plano por versiones anteriores.
     *
     * @return cuántas cuentas se actualizaron
     */
    public int cifrarClavesPendientes() {
        int actualizadas = 0;
        for (Cuenta cuenta : cuentaRepository.findAll()) {
            String actual = cuenta.getPassword();
            if (!FORMATO_BCRYPT.matcher(actual).matches()) {
                actualizadas += cuentaRepository.reemplazarPassword(cuenta.getId(), actual, cifrador.encode(actual));
            }
        }
        return actualizadas;
    }

    private void guardarCuenta(Persona persona, String email, String password) {
        personaRepository.save(persona);

        Cuenta cuenta = new Cuenta();
        cuenta.setEmail(email);
        cuenta.setPassword(cifrador.encode(password));
        cuenta.setPersona(persona);
        cuenta.setEstado(true);
        cuentaRepository.save(cuenta);
    }

}
