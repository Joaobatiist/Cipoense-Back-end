package com.br.Security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.List;

/** Gera e lê o token de acesso. */
@Component
public class JwtUtil {

    private final Key chave;
    private final long expiracaoMs;

    public JwtUtil(@Value("${jwt.secret}") String secret, @Value("${jwt.expiration}") long expiracaoMs) {
        this.chave = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.expiracaoMs = expiracaoMs;
    }

    /** O front lê userId, userType, userName e roles direto do token. */
    public String gerarToken(CustomUserDetails usuario) {
        Date agora = new Date();
        return Jwts.builder()
                .claim("userId", usuario.getId().toString())
                .claim("userType", usuario.getRole().name())
                .claim("userName", usuario.getNome())
                .claim("roles", List.of(usuario.getRole().name()))
                .setSubject(usuario.getEmail())
                .setIssuedAt(agora)
                .setExpiration(new Date(agora.getTime() + expiracaoMs))
                .signWith(chave, SignatureAlgorithm.HS256)
                .compact();
    }

    /** Confere assinatura e validade. Lança JwtException se o token não servir. */
    public String extrairEmail(String token) {
        Claims claims = Jwts.parserBuilder().setSigningKey(chave).build().parseClaimsJws(token).getBody();
        return claims.getSubject();
    }
}
