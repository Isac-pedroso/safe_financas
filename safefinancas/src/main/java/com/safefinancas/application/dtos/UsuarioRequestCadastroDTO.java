package com.safefinancas.application.dtos;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UsuarioRequestCadastroDTO (
    @NotBlank(message = "CPF inválido.")
    @Size(min = 11, max = 11, message = "O CPF deve conter exatamente 11 números.")
    String cpf,

    @NotBlank(message = "Nome inválido.")
    String nome,

    @NotBlank(message = "Email inválido.")
    String email,
    
    @NotBlank(message = "Senha inválida.")
    String senha,

    @NotBlank(message = "Data de nascimento inválida.")
    LocalDate dataNascimento
) {
    
}
