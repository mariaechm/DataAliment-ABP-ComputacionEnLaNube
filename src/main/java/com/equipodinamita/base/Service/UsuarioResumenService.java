package com.equipodinamita.base.Service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.equipodinamita.base.Repository.UsuarioResumenRepository;
import com.equipodinamita.base.models.UsuarioResumen;

@Service
public class UsuarioResumenService {

    private final UsuarioResumenRepository usuarioResumenRepository;

    public UsuarioResumenService(UsuarioResumenRepository usuarioResumenRepository) {
        this.usuarioResumenRepository = usuarioResumenRepository;
    }

    public List<UsuarioResumen> listar() {
        return usuarioResumenRepository.listar();
    }
}
