package com.danilo.api_gestao_de_projetos.controller;

// Importações de components locais e do spring
import com.danilo.api_gestao_de_projetos.model.Usuario;
import com.danilo.api_gestao_de_projetos.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Controller é o primeiro que o spring aciona após receber uma tarefa do cliente
@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    // UserService faz a mediação de trazer a resposta do banco de dados
    @Autowired
    private UsuarioService usuarioService;

    // Create - Cadastrar Usuario
    @PostMapping("/cadastro")
    public ResponseEntity<Usuario> cadastrarUsuario(@RequestBody Usuario usuario) {
        Usuario usuarioSalvo = usuarioService.salvarUsuario(usuario);
        return ResponseEntity.ok(usuarioSalvo);
    }

    // Read - Buscar por email
    @GetMapping("/buscar")
    public ResponseEntity<Usuario> buscarPorEmail(@RequestParam String email) {
        Usuario usuario = usuarioService.buscarUsuarioPorEmail(email);
        return ResponseEntity.ok(usuario);
    }

    // Read - Listar Todos
    @GetMapping
    public ResponseEntity<List<Usuario>> listarTodos() {
        List<Usuario> usuarios = usuarioService.listarTodosUsuarios();
        return ResponseEntity.ok(usuarios);
    }

    // Update - Atualizar
    @PutMapping("{id}")
    public ResponseEntity<Usuario> atualizarUsuario(@PathVariable Integer id,
                                                    @RequestBody Usuario usuario) {
    Usuario usuarioAtualizado = usuarioService.atualizarUsuario(id, usuario);
        return ResponseEntity.ok().build();
    }

        // Delete - Deletar
        @DeleteMapping("{id}")
        public ResponseEntity<Void> deletarUsuario(@PathVariable Integer id) {
            UsuarioService.deletarUsuario(id);
            return ResponseEntity.ok().build();
        }

        // Login
        @PostMapping("/login")
        public ResponseEntity<String> login(@RequestParam String email,
                                            @RequestParam String senha) {
            boolean loginValido = usuarioService.verificarLogin(email, senha);
            if (loginValido) {
                return ResponseEntity.ok("Login realizado com sucesso");
            } else {
                return ResponseEntity.status(401).body("Email ou senha inválidos");
            }
        }
}