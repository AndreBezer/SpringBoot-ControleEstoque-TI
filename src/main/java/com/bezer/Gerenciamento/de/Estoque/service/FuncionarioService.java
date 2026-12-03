package com.bezer.Gerenciamento.de.Estoque.service;

import com.bezer.Gerenciamento.de.Estoque.model.Funcionario;
import com.bezer.Gerenciamento.de.Estoque.repository.FuncionarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FuncionarioService {

    public final FuncionarioRepository funcionarioRepository;

    public FuncionarioService(FuncionarioRepository funcionarioRepository) {
        this.funcionarioRepository = funcionarioRepository;
    }

    // Retorna uma lista com todos os funcionarios
    public List<Funcionario> listarTodos(){return funcionarioRepository.findAll();}

    // POR QUE USAR OPTIONAL<>?
    // Retorna Optional porque a busca pode não encontrar nenhum funcionário.
    // Assim, em vez de devolver null (que causaria NullPointerException),
    // quem chamar o método é obrigado a tratar o caso de resultado vazio.
    public Optional<Funcionario> listarPorCracha(Long cracha){ return funcionarioRepository.findByCracha(cracha);}

    public Optional<Funcionario> listarPorId(Long id){return funcionarioRepository.findById(id);}


}
