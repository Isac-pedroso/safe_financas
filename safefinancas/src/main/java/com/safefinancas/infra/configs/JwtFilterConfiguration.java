package com.safefinancas.infra.configs;

import com.safefinancas.application.services.TokenService;
import com.safefinancas.domain.repositories.UsuarioRepository;
import com.auth0.jwt.interfaces.DecodedJWT;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Cookie;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtFilterConfiguration extends OncePerRequestFilter {

    private final TokenService tokenService;
    private final UsuarioRepository usuarioRepository;

    public JwtFilterConfiguration(TokenService tokenService,
            UsuarioRepository usuarioRepository) {
        this.tokenService = tokenService;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();

        if (isRotaPublica(path)) {
            filterChain.doFilter(request, response);
            return;
        }
        
        String token = recuperarTokenCookie(request);
        
        if (token == null || token.isBlank()) {
            filterChain.doFilter(request, response);
            return;
        }

        try {

            DecodedJWT decodedJWT = tokenService.validarToken(token);

            String campoIdentifica = decodedJWT.getSubject();
            String tipoUsuario = decodedJWT.getClaim("tipoUsuario").asString();

            List<String> roles = decodedJWT.getClaim("roles").asList(String.class);

            if (roles == null || roles.isEmpty()) {
                roles = "ADMIN".equals(tipoUsuario)
                        ? List.of("ROLE_ADMIN")
                        : List.of("ROLE_ESTABELECIMENTO");
            }

            var authorities = roles.stream()
                    .map(role -> role.startsWith("ROLE_") ? role : "ROLE_" + role)
                    .map(SimpleGrantedAuthority::new)
                    .toList();

            Object principal = null;

            if ("ADMIN".equals(tipoUsuario)) {
                // principal = usuarioAdministracaoRepository.findByCpf(campoIdentifica)
                //         .orElseThrow(() -> new RuntimeException("Usuário administrador não encontrado."));
            } else if ("USER".equals(tipoUsuario)) {
                principal = usuarioRepository.findByCpf(campoIdentifica)
                        .orElseThrow(() -> new RuntimeException("Estabelecimento não encontrado."));
            } else {
                throw new RuntimeException("Tipo de usuário inválido no token.");
            }

            var authentication = new UsernamePasswordAuthenticationToken(
                    principal,
                    null,
                    authorities);

            SecurityContextHolder.getContext().setAuthentication(authentication);

        } catch (Exception e) {

            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Token inválido ou expirado");
            return;

        }

        filterChain.doFilter(request, response);
    }

    private boolean isRotaPublica(String path) {
        return path.equals(
            "/auth/login")
                || path.startsWith("/ws") 
                || path.startsWith("/webhooks") 
                || path.equals("/auth/confirm-email")
                || path.equals("/auth/deslogar-system");
    }

    private String recuperarTokenCookie(HttpServletRequest request) {
        if (request.getCookies() == null) {
            return null;
        }

        for (Cookie cookie : request.getCookies()) {
            if ("token".equals(cookie.getName())) {
                return cookie.getValue();
            }
        }

        return null;
    }
}
