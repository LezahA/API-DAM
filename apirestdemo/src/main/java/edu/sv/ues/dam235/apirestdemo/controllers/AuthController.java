package edu.sv.ues.dam235.apirestdemo.controllers;

import edu.sv.ues.dam235.apirestdemo.dtos.ApiResponse;
import edu.sv.ues.dam235.apirestdemo.dtos.LoginDTO;
import edu.sv.ues.dam235.apirestdemo.dtos.RegisterDTO;
import edu.sv.ues.dam235.apirestdemo.dtos.TokenDTO;
import edu.sv.ues.dam235.apirestdemo.services.AuthServices;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/auth")
public class AuthController {
    final private AuthServices authServices;

    private AuthController(AuthServices authServices) {
        this.authServices = authServices;
    }

    @PostMapping("/login")
    public ResponseEntity<TokenDTO> login(@RequestBody LoginDTO authRequest) {
        try {
            System.out.println("DTO enviado : " + authRequest.toString());
            TokenDTO token = authServices.login(authRequest.getUser(), authRequest.getPass());
            if (token == null) {
                return ResponseEntity.status(401).build();
            } else {
                return ResponseEntity.ok(token);
            }

        } catch (Exception e) {
            log.error("{}", e);
        }
        return null;
    }

    @PostMapping("/logout")
    public ResponseEntity<TokenDTO> logout(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            String token = null;

            // obtiene el token del header
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                token = authHeader.substring(7);
            }

            TokenDTO result = authServices.logout(token);
            return ResponseEntity.ok(result);

        } catch (Exception e) {
            log.error("Error en logout: {}", e.getMessage());
            return ResponseEntity.status(500).build();
        }
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse> register(@RequestBody RegisterDTO newUser) {
        try {
            String result = authServices.register(newUser);
            String clean = result.toLowerCase().trim();

            ApiResponse response = new ApiResponse(result);

            if (clean.contains("registrado") && clean.contains("exitos")) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.badRequest().body(response);
            }

        } catch (Exception e) {
            log.error("Error en registro: {}", e.getMessage());
            return ResponseEntity.status(500).body(new ApiResponse("Error del servidor"));
        }
    }
}
