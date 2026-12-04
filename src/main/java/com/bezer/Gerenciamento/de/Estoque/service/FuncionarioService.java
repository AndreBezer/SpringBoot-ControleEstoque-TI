package com.bezer.Gerenciamento.de.Estoque.service;

import com.bezer.Gerenciamento.de.Estoque.model.Funcionario;
import com.bezer.Gerenciamento.de.Estoque.model.SetorFuncionario;
import com.bezer.Gerenciamento.de.Estoque.repository.FuncionarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    // Retorna todos os funcionarios de um setor (lista vazia se não houver nenhum)
    public List<Funcionario> listarPorSetor(SetorFuncionario setor){
        return funcionarioRepository.findBySetorFuncionario(setor);
    }

    // Retorna os funcionarios cujo nome contenha o texto informado (sem diferenciar maiúsculas/minúsculas)
    public List<Funcionario> listarPorNome(String nome){
        return funcionarioRepository.findByNomeContainingIgnoreCase(nome);
    }

    // Cadastra um novo funcionario
    public Funcionario salvar(Funcionario funcionario){
        validarDados(funcionario.getNome(), funcionario.getCracha(), funcionario.getSetorFuncionario(), null);

        funcionario.setId(null); // garante que será criado um novo registro, nunca uma atualização
        return funcionarioRepository.save(funcionario);
    }

    // Atualiza nome, crachá e setor de um funcionario existente
    @Transactional
    public Funcionario atualizar(Long id, String nome, Long cracha, SetorFuncionario setor){
        Funcionario funcionario = buscarOuFalhar(id);

        validarDados(nome, cracha, setor, id);

        funcionario.setNome(nome);
        funcionario.setCracha(cracha);
        funcionario.setSetorFuncionario(setor);
        return funcionarioRepository.save(funcionario);
    }

    // Exclui um funcionario (não permite se ele ainda tiver notebook em seu nome)
    @Transactional
    public void deletar(Long id){
        Funcionario funcionario = buscarOuFalhar(id);

        if (!funcionario.getNotebook().isEmpty()){
            throw new RuntimeException("Não é possível excluir um funcionário que possui notebook. Devolva os equipamentos primeiro.");
        }

        funcionarioRepository.delete(funcionario);
    }

    // Busca pelo id e lança exceção se não existir (usado pelos métodos de atualizar e deletar)
    private Funcionario buscarOuFalhar(Long id){
        return funcionarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Funcionário com o id " + id + " não foi encontrado!"));
    }

    // Valida nome, setor e crachá. idAtual é o id do funcionario sendo editado (null no cadastro).
    private void validarDados(String nome, Long cracha, SetorFuncionario setor, Long idAtual){
        if (nome == null || nome.isBlank()){
            throw new RuntimeException("O nome do funcionário é obrigatório.");
        }

        if (nome.length() > 30){
            throw new RuntimeException("O nome do funcionário pode ter no máximo 30 caracteres.");
        }

        if (setor == null){
            throw new RuntimeException("O setor do funcionário é obrigatório.");
        }

        // o crachá é opcional, mas se for informado não pode se repetir
        if (cracha != null){
            funcionarioRepository.findByCracha(cracha).ifPresent(existente -> {
                if (!existente.getId().equals(idAtual)){
                    throw new RuntimeException("Já existe um funcionário com o crachá " + cracha);
                }
            });
        }
    }

}