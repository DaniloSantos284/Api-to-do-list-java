package com.danilo.api_gestao_de_projetos.service;

import com.danilo.api_gestao_de_projetos.model.Usuario;
import com.danilo.api_gestao_de_projetos.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Cadastrar Usuario
    public Usuario salvarUsuario(Usuario usuario) {
        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new RuntimeException("Email já cadastrado");
        }

        // Criptografando senha
        String senhaCriptografada = passwordEncoder.encode(usuario.getSenha());
        usuario.setSenha(senhaCriptografada);

            return usuarioRepository.save(usuario);
    }

    // Busca o usuario por email, se não encontrar retorna uma exception
    public Usuario buscarUsuarioPorEmail(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario não encontrado"));
    }

    // Listar todos
    public List<Usuario> listarTodosUsuarios() {
        return usuarioRepository.findAll();
    }

    // Atualizar
    public Usuario atualizarUsuario(Integer id, Usuario novosDados) {
        Usuario usuarioExistente = usuarioRepository.findById(id)
                .orElseThrow (() -> new RuntimeException("Usuario não encontrado"));

        usuarioExistente.setNome(novosDados.getNome());
        usuarioExistente.setEmail(novosDados.getEmail());

        return usuarioRepository.save(usuarioExistente);
    }

    // Deletar
    public void deletarUsuario(Integer id) {
        if (!usuarioRepository.existsById) {
            throw new RuntimeException("Usuario não encontrado");
        }
    }

    // Login
    public boolean verificarLogin(String email, String senha) {
        Optional<Usuario> usuario = usuarioRepository.findByEmail(email);
        if (usuario.isPresent()) {
            return passwordEncoder.matches(senha, usuario.get().getSenha());
        }
        return false;
    }

}
