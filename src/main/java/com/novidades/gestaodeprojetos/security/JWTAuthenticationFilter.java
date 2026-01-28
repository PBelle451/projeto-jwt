package com.novidades.gestaodeprojetos.security;

import java.util.Collections;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.io.IOException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JWTAuthenticationFilter extends OncePerRequestFilter {

    
    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private JWTService jwtService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws IOException, ServletException {
            
            //Pega o token de dentro da requisição
            String token = obterToken(request);

            // Pega o id do usuario do token
            Optional<Long> id = jwtService.obterIdDoUsuario(token);

            if(!id.isPresent()){
                throw new RuntimeException("Token inválido");
            }

            UserDetails usuario = customUserDetailsService.loadUserById(id.get().intValue());
            UsernamePasswordAuthenticationToken authentication = 
            new UsernamePasswordAuthenticationToken(usuario, null, Collections.emptyList());
            //Seta o usuario na sessão
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }
    
    private String obterToken(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if(!StringUtils.hasText(token)){
            return null;
        }
        return token.substring(7);
    }
}
