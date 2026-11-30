package com.safefinancas.infra.configs;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    private final JwtFilterConfiguration jwtFilterConfiguration;

    public SecurityConfig(JwtFilterConfiguration jwtFilterConfiguration) {
        this.jwtFilterConfiguration = jwtFilterConfiguration;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        return http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth

                        // Autorizações das rotas de autenticacao
                        .requestMatchers(HttpMethod.GET, "/auth/confirm-email").permitAll()
                        .requestMatchers(HttpMethod.GET, "/auth/deslogar-system").permitAll()
                        .requestMatchers(HttpMethod.POST, "/auth/login-estabelecimento").permitAll()
                        .requestMatchers(HttpMethod.POST, "/auth/login-administracao").permitAll()
                        .requestMatchers(HttpMethod.POST, "/autenticacao/esqueci-senha").permitAll()
                        .requestMatchers(HttpMethod.POST, "/autenticacao/recuperar-senha").permitAll()
                        .requestMatchers(HttpMethod.PUT, "/autenticacao/trocar-senha").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/autenticacao/editar-dados").authenticated()

                )

                .addFilterBefore(jwtFilterConfiguration, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

}
