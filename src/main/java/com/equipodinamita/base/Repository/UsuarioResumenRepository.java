package com.equipodinamita.base.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import com.equipodinamita.base.models.Cuenta;
import com.equipodinamita.base.models.UsuarioResumen;

/** Solo consulta: no tiene métodos para guardar ni borrar, y nunca lee la contraseña. */
public interface UsuarioResumenRepository extends Repository<Cuenta, Integer> {

    @Query("""
            select new com.equipodinamita.base.models.UsuarioResumen(p.nombre, p.apellido, c.email, p.rol)
            from Cuenta c left join c.persona p
            order by p.nombre, p.apellido, c.email
            """)
    List<UsuarioResumen> listar();
}
