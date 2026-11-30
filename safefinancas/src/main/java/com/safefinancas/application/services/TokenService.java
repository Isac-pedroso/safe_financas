package com.safefinancas.application.services;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.safefinancas.domain.entities.UsuarioEntity;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
public class TokenService {

    @Value("${spring.seguranca.secret}")
    private String secret;

    @Value("${spring.seguranca.expirationTime}")
    private Long tempo;

    private final String emissor = "SafeFinancas";

    public String gerarTokenUsuario(UsuarioEntity usuarioAdmEntity){

        Algorithm algorithm = Algorithm.HMAC256(secret);

        return JWT.create()
                .withIssuer(emissor)
                .withSubject(usuarioAdmEntity.getCpf())
                .withClaim("roles", "USER")
                .withClaim("tipoUsuario", "USER")
                .withExpiresAt(this.gerarDataExpiracao())
                .sign(algorithm);
    }

    public Instant gerarDataExpiracao(){

        return LocalDateTime.now()
                .plusMinutes(tempo)
                .toInstant(ZoneOffset.of("-03:00"));
    }

    public DecodedJWT validarToken(String token){

        Algorithm algorithm = Algorithm.HMAC256(secret);

        JWTVerifier verifier = JWT.require(algorithm)
                .withIssuer(emissor)
                .build();

        return verifier.verify(token);
    }
}