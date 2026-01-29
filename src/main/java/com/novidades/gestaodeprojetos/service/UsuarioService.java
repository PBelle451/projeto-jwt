package com.novidades.gestaodeprojetos.service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.novidades.gestaodeprojetos.model.Usuario;
import com.novidades.gestaodeprojetos.repository.UsuarioRepository;
import com.novidades.gestaodeprojetos.security.JWTService;
import com.novidades.gestaodeprojetos.view.model.LoginResponse;

@Service
public class UsuarioService {

    private static final String headerPrefix = "Bearer ";
    
    @Autowired
    private UsuarioRepository repositorioUsuario;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JWTService jwtService;

    public List<Usuario> obterTodos() {
        return repositorioUsuario.findAll();
    }

    public Optional<Usuario> obterPorId(Long id) {
        return repositorioUsuario.findById(id);
    }

    public Optional<Usuario> obterPorEmail(String email) {
        return repositorioUsuario.findByEmail(email);
    }

    public Usuario adicionar(Usuario usuario) {
        usuario.setId(null); // Garantir que o ID seja nulo para criar um novo usuário  
        if(obterPorEmail(usuario.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email já cadastrado: " + usuario.getEmail());
        }
        // Aqui estou codificando a senha antes de salvar
        usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));
        return repositorioUsuario.save(usuario);
    }

    public LoginResponse logar(String email, String senha) {
        Authentication autenticacao = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(email, senha, Collections.emptyList()));
        
        // Aqui passo a nova autenticação para o Spring Security cuidar para mim.
        SecurityContextHolder.getContext().setAuthentication(autenticacao);
        String token = headerPrefix + jwtService.gerarToken(autenticacao);
        Usuario usuario = obterPorEmail(email).get();
        return new LoginResponse(token, usuario);
    }
}
