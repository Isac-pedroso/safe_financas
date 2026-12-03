package com.safefinancas.application.services;


import org.springframework.http.ResponseCookie;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


import java.time.LocalDateTime;

import org.springframework.http.ResponseCookie;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.safefinancas.application.dtos.UsuarioRequestCadastroDTO;
import com.safefinancas.application.dtos.UsuarioRequestLoginDTO;
import com.safefinancas.application.dtos.UsuarioResponseDTO;
import com.safefinancas.domain.entities.UsuarioEntity;
import com.safefinancas.domain.repositories.UsuarioRepository;

import jakarta.servlet.http.HttpServletResponse;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor  
public class AuthServices {
    
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public UsuarioResponseDTO userLogin(UsuarioRequestLoginDTO request,
            HttpServletResponse response) {
        if (request == null) {
            throw new RuntimeException("Dados de login não informados.");
        }

        String cpfLimpo = limparCampoLogin(request.login());

        if (cpfLimpo == null || cpfLimpo.isBlank()) {
            throw new RuntimeException("CPF ou senha inválidos.");
        }

        if (request.senha() == null || request.senha().isBlank()) {
            throw new RuntimeException("CPF ou senha inválidos.");
        }

        UsuarioEntity usuarioEntity = usuarioRepository.findByCpf(cpfLimpo)
                .orElseThrow(() -> new RuntimeException("CPF inválido"));

        if (usuarioEntity.getDataExclusao() != null) {
            throw new RuntimeException("CPF ou senha inválidos.");
        }

        boolean senhaValida = passwordEncoder.matches(
                request.senha(),
                usuarioEntity.getSenha());
            System.out.println(request.senha());
            System.out.println(usuarioEntity.getSenha());
        if (!senhaValida) {
            throw new RuntimeException("CPF ou senha inválidos.");
        }

        usuarioEntity.setDataUltimoAcesso(LocalDateTime.now());
        usuarioRepository.save(usuarioEntity);

        var token = tokenService.gerarTokenUsuario(usuarioEntity);

        ResponseCookie cookie = ResponseCookie.from("token", token)
                .httpOnly(true)
                .path("/")
                .maxAge(24 * 60 * 60)
                .sameSite("Lax")
                .secure(false)
                .build();

        response.addHeader("Set-Cookie", cookie.toString());

        return new UsuarioResponseDTO(usuarioEntity);
    }


    public UsuarioResponseDTO userCadastro(UsuarioRequestCadastroDTO request){

        UsuarioEntity usuario = new UsuarioEntity();

        usuario.setCpf(limparCampoLogin(request.cpf()));
        usuario.setNome(request.nome());
        usuario.setEmail(request.email());
        usuario.setDataNascimento(request.dataNascimento().atStartOfDay());
        usuario.setSenha(passwordEncoder.encode(request.senha()));

        usuarioRepository.save(usuario);

        return new UsuarioResponseDTO(usuario);
    }

    public void deslogar(HttpServletResponse response) {
        SecurityContextHolder.clearContext();

        ResponseCookie cookie = ResponseCookie.from("token", "")
                .httpOnly(true)
                .path("/")
                .maxAge(0)
                .sameSite("Lax")
                .secure(false)
                .build();

        response.addHeader("Set-Cookie", cookie.toString());
    }

    private String limparCampoLogin(String cnpj) {
        if (cnpj == null) {
            return null;
        }

        return cnpj.replaceAll("[^0-9]", "");
    }
}
