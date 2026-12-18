package com.reservas.backend.entidade;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Usuários se cadastram pela tela "Criar conta" (POST /api/autenticacao/cadastro)
@Entity
@Table(name = "usuarios")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(nullable = false, length = 80)
    private String departamento;

    // Nunca guardamos a senha em si, só o hash BCrypt dela (ex.: "$2a$10$...")
    @Column(name = "senha_hash", nullable = false, length = 100)
    private String senhaHash;

    // Administrador pode cancelar a reserva de qualquer pessoa
    @Column(nullable = false)
    private boolean administrador;

    protected Usuario() {}

    public Usuario(String nome, String email, String departamento, String senhaHash) {
        this.nome = nome;
        this.email = email;
        this.departamento = departamento;
        this.senhaHash = senhaHash;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public String getDepartamento() { return departamento; }
    public String getSenhaHash() { return senhaHash; }
    public boolean isAdministrador() { return administrador; }
    public void setNome(String nome) { this.nome = nome; }
    public void setEmail(String email) { this.email = email; }
    public void setDepartamento(String departamento) { this.departamento = departamento; }
    public void setAdministrador(boolean administrador) { this.administrador = administrador; }
}