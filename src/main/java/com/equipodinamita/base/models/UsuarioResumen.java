package com.equipodinamita.base.models;

/** Datos de un usuario para el listado del administrador. No incluye la contraseña. */
public record UsuarioResumen(String nombre, String apellido, String correo, RolEnum rol) {
}
