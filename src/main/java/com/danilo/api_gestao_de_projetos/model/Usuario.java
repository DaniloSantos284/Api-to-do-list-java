package com.danilo.api_gestao_de_projetos.model;

import jakarta.persistence.*;

@Entity
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false);
    private String nome;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String senha;

    public Usuario() {
        // Construtor vazio para o JPA
    }

    public Usuario(String nome, String email, String senha) {
        this.id = id;
        this.nome = nome;  // Construtor com parâmetro
        this.email = email;
        this.senha = senha;
    }

    // Getters obrigatórios
    public Integer getId() { return id; }
    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public String getSenha() { return senha; }

    // Setters Obrigatórios
    public void setNome(String nome) { this.nome = nome; }
    public void setEmail(String email) { this.email = email; }
    public void setSenha(String senha) { this.senha = senha; }

    // toString para ajudar a "descrever" o usuário para os desenvolvedores (nesse projeto = só eu kkkk)
    @Override
    public String toString() {
        return "Usuario{" +
                "id{" + id +
                ", nome ='" + nome + '\'' +
                ", email ='" + email +'\'' +
                '}'; // não mostra a senha por segurança
    }
}