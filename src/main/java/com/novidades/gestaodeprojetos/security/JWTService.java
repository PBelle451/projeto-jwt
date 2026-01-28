package com.novidades.gestaodeprojetos.security;

import java.security.Key;
import java.util.Date;
import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import com.novidades.gestaodeprojetos.model.Usuario;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JWTService {

    private static final String CHAVE_PRIVADA = "secretKeySecretKeySecretKeySecretKey"; 
    // ⚠️ mínimo 64 bytes para HS512

    private static final Key KEY = Keys.hmacShaKeyFor(CHAVE_PRIVADA.getBytes());

    public String gerarToken(Authentication authentication) {

        long tempoExpiracao = 86400000L; // 1 dia

        Date agora = new Date();
        Date dataExpiracao = new Date(agora.getTime() + tempoExpiracao);

        Usuario usuario = (Usuario) authentication.getPrincipal();

        return Jwts.builder()
                .setSubject(String.valueOf(usuario.getId()))
                .setIssuedAt(agora)
                .setExpiration(dataExpiracao)
                .signWith(KEY) // algoritmo inferido automaticamente
                .compact();
    }

    public Optional<Long> obterIdDoUsuario(String token) {
        try {
            Claims claims = parse(token).getBody();
            return Optional.of(Long.parseLong(claims.getSubject()));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    private Jws<Claims> parse(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(KEY)
                .build()
                .parseClaimsJws(token);
    }
}
