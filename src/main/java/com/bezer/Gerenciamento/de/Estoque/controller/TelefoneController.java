package com.bezer.Gerenciamento.de.Estoque.controller;

import com.bezer.Gerenciamento.de.Estoque.dto.AtualizarDadosTelefoneRequest;
import com.bezer.Gerenciamento.de.Estoque.dto.AtualizarStatusTelefoneRequest;
import com.bezer.Gerenciamento.de.Estoque.model.StatusTelefone;
import com.bezer.Gerenciamento.de.Estoque.model.Telefone;
import com.bezer.Gerenciamento.de.Estoque.service.TelefoneService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/Telefone")
public class TelefoneController {

    private final TelefoneService telefoneService;

    public TelefoneController(TelefoneService telefoneService) {
        this.telefoneService = telefoneService;
    }

    @GetMapping
    public ResponseEntity<List<Telefone>> listarTodos(){
        List<Telefone> telefones = telefoneService.listarTodos();
        return ResponseEntity.ok(telefones);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Telefone> buscarPorId(@PathVariable Long id){
        Telefone telefone = telefoneService.listarPorId(id);
        return ResponseEntity.ok(telefone);
    }

    @GetMapping("/imei/{imei}")
    public ResponseEntity<Telefone> buscarPorImei(@PathVariable String imei){
        Telefone telefone = telefoneService.listarPorImei(imei);
        return ResponseEntity.ok(telefone);
    }

    @GetMapping("/marca/{marca}")
    public ResponseEntity<List<Telefone>> buscarPorMarca(@PathVariable String marca){
        return ResponseEntity.ok(telefoneService.listarPorMarca(marca));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Telefone>> buscarPorStatus(@PathVariable StatusTelefone status){
        return ResponseEntity.ok(telefoneService.listarPorStatusTelefone(status));
    }

    @PostMapping("/add")
    public ResponseEntity<Telefone> salvar(@RequestBody Telefone telefone){
        Telefone telefoneSalvo = telefoneService.salvar(telefone);
        return ResponseEntity.ok(telefoneSalvo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Telefone> atualizarStatus(@PathVariable Long id, @RequestBody AtualizarStatusTelefoneRequest request){
        Telefone telefoneAtualizado = telefoneService.alterarStatus(id, request.status());
        return ResponseEntity.ok(telefoneAtualizado);
    }

    @PutMapping("/{id}/emprestar/{funcionarioId}")
    public ResponseEntity<Telefone> emprestar(@PathVariable Long id, @PathVariable Long funcionarioId){
        Telefone telefoneEmprestado = telefoneService.emprestar(id, funcionarioId);
        return ResponseEntity.ok(telefoneEmprestado);
    }

    @PutMapping("/{id}/devolver")
    public ResponseEntity<Telefone> devolver(@PathVariable Long id){
        Telefone telefoneDevolvido = telefoneService.devolver(id);
        return ResponseEntity.ok(telefoneDevolvido);
    }

    @PutMapping("/{id}/dados")
    public ResponseEntity<Telefone> atualizarDados(@PathVariable Long id, @RequestBody AtualizarDadosTelefoneRequest request){
        Telefone telefoneAtualizado = telefoneService.atualizarDados(id, request.marca(), request.modelo());
        return ResponseEntity.ok(telefoneAtualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id){
        telefoneService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
