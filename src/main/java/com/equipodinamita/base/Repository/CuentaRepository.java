package com.equipodinamita.base.Repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.equipodinamita.base.models.Cuenta;
import com.equipodinamita.base.models.RolEnum;

public interface CuentaRepository extends JpaRepository<Cuenta, Integer> {
      Optional<Cuenta> findByEmail(String email);


    boolean existsByEmail(String email);

    boolean existsByPersona_Rol(RolEnum rol);

    /** Solo cambia la clave si nadie la modificó antes (por ejemplo, otra instancia arrancando a la vez). */
    @Transactional
    @Modifying
    @Query("update Cuenta c set c.password = :nueva where c.id = :id and c.password = :anterior")
    int reemplazarPassword(@Param("id") Integer id, @Param("anterior") String anterior, @Param("nueva") String nueva);

}
