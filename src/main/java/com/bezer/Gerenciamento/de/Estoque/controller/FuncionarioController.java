package com.bezer.Gerenciamento.de.Estoque.controller;

import com.bezer.Gerenciamento.de.Estoque.dto.AtualizarFuncionarioRequest;
import com.bezer.Gerenciamento.de.Estoque.model.Funcionario;
import com.bezer.Gerenciamento.de.Estoque.model.SetorFuncionario;
import com.bezer.Gerenciamento.de.Estoque.service.FuncionarioService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/Funcionario")
public class FuncionarioController {

    private final FuncionarioService funcionarioService;

    public FuncionarioController(FuncionarioService funcionarioService) {
        this.funcionarioService = funcionarioService;
    }

    @GetMapping
    public ResponseEntity<List<Funcionario>> listarTodos(){
        List<Funcionario> funcionario = funcionarioService.listarTodos();
        return ResponseEntity.ok(funcionario);
    }

    // O service devolve Optional: se achou responde 200 com o funcionario, se não achou responde 404
    @GetMapping("/{id}")
    public ResponseEntity<Funcionario> buscarPorId(@PathVariable Long id){
        return funcionarioService.listarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/cracha/{cracha}")
    public ResponseEntity<Funcionario> buscarPorCracha(@PathVariable Long cracha){
        return funcionarioService.listarPorCracha(cracha)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/setor/{setor}")
    public ResponseEntity<List<Funcionario>> buscarPorSetor(@PathVariable SetorFuncionario setor){
        return ResponseEntity.ok(funcionarioService.listarPorSetor(setor));
    }

    @GetMapping("/nome/{nome}")
    public ResponseEntity<List<Funcionario>> buscarPorNome(@PathVariable String nome){
        return ResponseEntity.ok(funcionarioService.listarPorNome(nome));
    }

    @PostMapping("/add")
    public ResponseEntity<Funcionario> salvar(@RequestBody Funcionario funcionario){
        Funcionario funcionarioSalvo = funcionarioService.salvar(funcionario);
        return ResponseEntity.ok(funcionarioSalvo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Funcionario> atualizar(@PathVariable Long id, @RequestBody AtualizarFuncionarioRequest request){
        Funcionario funcionarioAtualizado = funcionarioService.atualizar(id, request.nome(), request.cracha(), request.setorFuncionario());
        return ResponseEntity.ok(funcionarioAtualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id){
        funcionarioService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}