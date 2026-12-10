package com.bezer.Gerenciamento.de.Estoque.service;

import com.bezer.Gerenciamento.de.Estoque.model.StatusTelefone;
import com.bezer.Gerenciamento.de.Estoque.model.Telefone;
import com.bezer.Gerenciamento.de.Estoque.repository.FuncionarioRepository;
import com.bezer.Gerenciamento.de.Estoque.repository.TelefoneRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TelefoneService {

    public final TelefoneRepository telefoneRepository;
    public final FuncionarioRepository funcionarioRepository;

    public TelefoneService(TelefoneRepository telefoneRepositoy, FuncionarioRepository funcionarioRepository) {
        this.telefoneRepository = telefoneRepositoy;
        this.funcionarioRepository = funcionarioRepository;
    }

    public List<Telefone> listarTodos(){
        return telefoneRepository.findAll();
    }

    public List<Telefone> listarPorStatusTelefone(StatusTelefone statusTelefone){
        return telefoneRepository.findByStatus(statusTelefone);
    }

    public Telefone listarPorId(Long id){
        return telefoneRepository.findById(id).orElseThrow(() -> new RuntimeException("Telefone com o id " + id + " não foi encontrado!"));
    }

    public Telefone listarPorImei(String imei){
        return telefoneRepository.findByImei(imei).orElseThrow(() -> new RuntimeException("Telefone com IMEI " + imei + " não foi encontrado ou não existe!"));
    }

    public List<Telefone> listarPorMarca(String marca){
        return telefoneRepository.findByMarca(marca);
    }

}
