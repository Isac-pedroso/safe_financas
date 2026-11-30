package com.safefinancas.application.dtos;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public record UsuarioRequestLoginDTO (
    @NotBlank(message = "CPF inválido.")
    @Size(min = 11, max = 11, message = "O CPF deve conter exatamente 11 números.")
    String login,

    @NotBlank(message = "Senha inválido.")
    String senha
) {}
