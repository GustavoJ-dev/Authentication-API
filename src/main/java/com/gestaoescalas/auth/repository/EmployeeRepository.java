package com.gestaoescalas.auth.repository;

import com.gestaoescalas.auth.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repository responsável pelo acesso e gerenciamento
 * dos dados dos colaboradores.
 */
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    /**
     * Verifica se existe um colaborador com o identificador informado
     * e que esteja ativo no sistema.
     *
     * @param id identificador do colaborador.
     * @return true se o colaborador existir e estiver ativo.
     */
    boolean existsByIdAndActiveTrue(Long id);

    /**
     * Verifica se já existe um colaborador cadastrado com o e-mail informado,
     * desconsiderando diferenças entre letras maiúsculas e minúsculas.
     *
     * @param email endereço de e-mail utilizado na consulta
     * @return {@code true} se o e-mail já estiver cadastrado; caso contrário, {@code false}
     */
    boolean existsByEmailIgnoreCase(String email);

    /**
     * Busca um colaborador pelo endereço de e-mail,
     * desconsiderando diferenças entre letras maiúsculas e minúsculas.
     *
     * @param email endereço de e-mail utilizado na busca
     * @return um {@link Optional} contendo o colaborador encontrado
     * ou vazio caso nenhum registro corresponda ao e-mail informado
     */
    Optional<Employee> findByEmailIgnoreCase(String email);
}
