package com.safefinancas.presentation;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.safefinancas.application.dtos.UsuarioRequestCadastroDTO;
import com.safefinancas.application.dtos.UsuarioRequestLoginDTO;
import com.safefinancas.application.dtos.UsuarioResponseDTO;
import com.safefinancas.application.services.AuthServices;
import com.safefinancas.domain.exceptions.ArgumentoInvalidoException;

import jakarta.servlet.http.HttpServletResponse;

import org.apache.catalina.connector.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthServices authServices;

    public AuthController(AuthServices authServices){
        this.authServices = authServices;
    }

    @GetMapping("/deslogar-system")
    public ResponseEntity<?> deslogar(HttpServletResponse responseServlet) {
        try {
            authServices.deslogar(responseServlet);
            return ResponseEntity.ok("Logout realizado com sucesso.");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody UsuarioRequestLoginDTO request, HttpServletResponse responseServlet) {
        try {
            UsuarioResponseDTO response = authServices.userLogin(request, responseServlet);
            return ResponseEntity.status(200).body(response);
        } catch (ArgumentoInvalidoException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage());
        }
    }


    @PostMapping("/cadastro")
    public ResponseEntity<?> cadastroUser(@RequestBody UsuarioRequestCadastroDTO request) {
        try {
            UsuarioResponseDTO response = authServices.userCadastro(request);
            return ResponseEntity.status(200).body(response);
        } catch (ArgumentoInvalidoException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage());
        }
    }
}
