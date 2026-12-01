package com.bezer.Gerenciamento.de.Estoque.service;

import com.bezer.Gerenciamento.de.Estoque.model.Funcionario;
import com.bezer.Gerenciamento.de.Estoque.repository.FuncionarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FuncionarioService {

    public final FuncionarioRepository funcionarioRepository;

    public FuncionarioService(FuncionarioRepository funcionarioRepository) {
        this.funcionarioRepository = funcionarioRepository;
    }

    // Retorna uma lista com todos os funcionarios
    public List<Funcionario> listarTodos(){return funcionarioRepository.findAll();}

    public Funcionario listarPorCracha(Long cracha){ return funcionarioRepository.findByCracha(Long cracha);}

    public Funcionario listarPorId(Long id){return funcionarioRepository.findById(Long id);}


}
