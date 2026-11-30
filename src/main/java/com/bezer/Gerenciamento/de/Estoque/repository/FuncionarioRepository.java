package com.bezer.Gerenciamento.de.Estoque.repository;

import com.bezer.Gerenciamento.de.Estoque.model.Funcionario;
import com.bezer.Gerenciamento.de.Estoque.model.SetorFuncionario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FuncionarioRepository extends JpaRepository<Funcionario, Long> {

    /**
     * Busca um funcionário pelo número do crachá.
     * Retorna Optional vazio se não encontrar.
     */
    Optional<Funcionario> findByCracha(Long cracha);

    /**
     * Verifica se já existe um funcionário com esse crachá.
     * Retorna true se existir e false se estiver livre.
     */
    boolean existsByCracha(Long cracha);

    /**
     * Busca todos os funcionários de um setor.
     * Retorna lista vazia se não houver nenhum.
     */
    List<Funcionario> findBySetorFuncionario(SetorFuncionario setorFuncionario);

    /**
     * Busca funcionários cujo nome contenha o texto informado,
     * ignorando maiúsculas e minúsculas.
     */
    List<Funcionario> findByNomeContainingIgnoreCase(String nome);
}
