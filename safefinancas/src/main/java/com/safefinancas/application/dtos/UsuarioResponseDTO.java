package com.safefinancas.application.dtos;

import java.time.LocalDateTime;

import com.safefinancas.domain.entities.UsuarioEntity;

public record UsuarioResponseDTO (
    String cpf,
    String nome,
    LocalDateTime dataNascimento
) {

    public UsuarioResponseDTO(UsuarioEntity usuario){
        this(usuario.getCpf(), usuario.getNome(), usuario.getDataNascimento());
    }
}
