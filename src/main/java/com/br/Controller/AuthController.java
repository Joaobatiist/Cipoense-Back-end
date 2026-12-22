package com.br.Controller;

import com.br.Dto.Request.LoginRequest;
import com.br.Dto.Response.LoginResponse;
import com.br.Security.CustomUserDetails;
import com.br.Security.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public AuthController(AuthenticationManager authenticationManager, JwtUtil jwtUtil) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        CustomUserDetails usuario = (CustomUserDetails) authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.senha())).getPrincipal();
        return ResponseEntity.ok(new LoginResponse(jwtUtil.gerarToken(usuario)));
    }
}
