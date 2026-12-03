package com.bezer.Gerenciamento.de.Estoque.controller;

import com.bezer.Gerenciamento.de.Estoque.model.Funcionario;
import com.bezer.Gerenciamento.de.Estoque.service.FuncionarioService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/Funcionario")
public class FuncionarioController {

    private final FuncionarioService funcionarioService;

    public FuncionarioController(FuncionarioService funcionarioService) {
        this.funcionarioService = funcionarioService;
    }

    public ResponseEntity<List<Funcionario>> listarTodos(){
        List<Funcionario> funcionario = funcionarioService.listarTodos();
        return ResponseEntity.ok(funcionario);
    }

}
