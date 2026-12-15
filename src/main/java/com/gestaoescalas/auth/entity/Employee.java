package com.gestaoescalas.auth.entity;

import com.gestaoescalas.auth.enums.Role;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Representa um colaborador cadastrado no sistema,
 * armazenando seus dados pessoais, credenciais de acesso,
 * papel de autorização e estado de atividade.
 */
@Entity
@Table(name = "employees")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @Column(nullable = false)
    private boolean active;

    @Column(nullable = false)
    private boolean mustChangePassword;

    /**
     * Data e hora de criação do registro.
     * Seu valor não pode ser alterado após a persistência inicial.
     */
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Data e hora da última atualização do registro.
     */
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Cria um novo colaborador com seus dados pessoais,
     * credenciais, papel de autorização e estado de atividade.
     *
     * @param name nome do colaborador
     * @param email endereço de email do colaborador
     * @param password senha do colaborador
     * @param role papel de autorização do colaborador
     * @param active indica se o colaborador está ativo
     */
    public Employee(String name, String email, String password, Role role, boolean active) {

        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
        this.active = active;
        this.mustChangePassword = false;
    }

    /**
     * Habilita a exigência de troca obrigatória de senha
     * para o colaborador.
     */
    public void requirePasswordChange() {

        this.mustChangePassword = true;
    }

    /**
     * Atualiza a senha do colaborador e desativa
     * a exigência de troca obrigatória.
     *
     * @param password nova senha do colaborador
     */
    public void completePasswordChange(String password) {

        this.password = password;
        this.mustChangePassword = false;
    }

    /**
     * Inicializa automaticamente as datas de criação
     * e atualização antes da primeira persistência.
     */
    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();

        this.createdAt = now;
        this.updatedAt = now;
    }

    /**
     * Atualiza automaticamente a data da última modificação
     * antes da atualização de um registro persistido.
     */
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}