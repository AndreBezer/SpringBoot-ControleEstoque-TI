package com.bezer.Gerenciamento.de.Estoque.service;

import com.bezer.Gerenciamento.de.Estoque.model.Funcionario;
import com.bezer.Gerenciamento.de.Estoque.model.StatusTelefone;
import com.bezer.Gerenciamento.de.Estoque.model.Telefone;
import com.bezer.Gerenciamento.de.Estoque.repository.FuncionarioRepository;
import com.bezer.Gerenciamento.de.Estoque.repository.TelefoneRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TelefoneService {

    public final TelefoneRepository telefoneRepository;
    public final FuncionarioRepository funcionarioRepository;

    public TelefoneService(TelefoneRepository telefoneRepository, FuncionarioRepository funcionarioRepository) {
        this.telefoneRepository = telefoneRepository;
        this.funcionarioRepository = funcionarioRepository;
    }

    public List<Telefone> listarTodos(){
        return telefoneRepository.findAll();
    }

    public List<Telefone> listarPorStatusTelefone(StatusTelefone statusTelefone){
        return telefoneRepository.findByStatusTelefone(statusTelefone);
    }

    public Telefone listarPorId(Long id){
        return telefoneRepository.findById(id).orElseThrow(() -> new RuntimeException("Telefone com o id " + id + " não foi encontrado!"));
    }

    public Telefone listarPorImei(String imei){
        return telefoneRepository.findByImei(imei).orElseThrow(() -> new RuntimeException("Telefone com IMEI " + imei + " não foi encontrado!"));
    }

    public List<Telefone> listarPorMarca(String marca){
        return telefoneRepository.findByMarca(marca);
    }

    // Cadastra um telefone novo: sempre entra em estoque, DISPONIVEL e sem funcionário
    public Telefone salvar(Telefone telefone){
        validarDados(telefone.getMarca(), telefone.getModelo());

        if (telefone.getImei() == null || telefone.getImei().isBlank()){
            throw new RuntimeException("O IMEI do telefone é obrigatório.");
        }

        if (telefoneRepository.existsByImei(telefone.getImei())){
            throw new RuntimeException("Já existe um telefone com esse IMEI.");
        }

        telefone.setId(null);          // garante que será criado um registro, nunca uma atualização
        telefone.setFuncionario(null); // para emprestar use o método emprestar
        telefone.setStatusTelefone(StatusTelefone.DISPONIVEL);

        return telefoneRepository.save(telefone);
    }

    // Empresta um telefone DISPONIVEL: grava o funcionário e muda o status para EMPRESTADO
    @Transactional
    public Telefone emprestar(Long id, Long funcionarioId){
        Telefone telefone = listarPorId(id);

        if (telefone.getStatusTelefone() != StatusTelefone.DISPONIVEL){
            throw new RuntimeException("Telefone indisponível. Status atual: " + telefone.getStatusTelefone());
        }

        Funcionario funcionario = funcionarioRepository.findById(funcionarioId)
                .orElseThrow(() -> new RuntimeException("Funcionário com o id " + funcionarioId + " não foi encontrado!"));

        telefone.setFuncionario(funcionario);
        telefone.setStatusTelefone(StatusTelefone.EMPRESTADO);
        return telefoneRepository.save(telefone);
    }

    // Devolve um telefone EMPRESTADO: desfaz a ligação com o funcionário e volta para DISPONIVEL
    @Transactional
    public Telefone devolver(Long id){
        Telefone telefone = listarPorId(id);

        if (telefone.getStatusTelefone() != StatusTelefone.EMPRESTADO){
            throw new RuntimeException("Só é possível devolver um telefone emprestado. Status atual: " + telefone.getStatusTelefone());
        }

        telefone.setFuncionario(null);
        telefone.setStatusTelefone(StatusTelefone.DISPONIVEL);
        return telefoneRepository.save(telefone);
    }

    @Transactional
    public Telefone alterarStatus(Long id, StatusTelefone novoStatus){
        Telefone telefone = listarPorId(id);

        if (novoStatus == null){
            throw new RuntimeException("O status é obrigatório.");
        }

        // EMPRESTADO precisa de um funcionário, então só pode ser definido pelo método emprestar
        if (novoStatus == StatusTelefone.EMPRESTADO){
            throw new RuntimeException("Para emprestar um telefone use o empréstimo informando o funcionário.");
        }

        // se estava com alguém e mudou de status (ex.: MANUTENCAO), deixa de estar com o funcionário
        telefone.setFuncionario(null);
        telefone.setStatusTelefone(novoStatus);
        return telefoneRepository.save(telefone);
    }

    // Atualiza marca e modelo (o IMEI não muda)
    @Transactional
    public Telefone atualizarDados(Long id, String marca, String modelo){
        Telefone telefone = listarPorId(id);

        validarDados(marca, modelo);

        telefone.setMarca(marca);
        telefone.setModelo(modelo);
        return telefoneRepository.save(telefone);
    }

    @Transactional
    public void deletar(Long id){
        Telefone telefone = listarPorId(id); // lança exceção se o id não existir

        if (telefone.getStatusTelefone().equals(StatusTelefone.EMPRESTADO)){
            throw new RuntimeException("Não é possível excluir um telefone emprestado.");
        }

        telefoneRepository.delete(telefone);
    }

    // Valida marca e modelo (obrigatórios e dentro do tamanho das colunas)
    private void validarDados(String marca, String modelo){
        if (marca == null || marca.isBlank()){
            throw new RuntimeException("A marca do telefone é obrigatória.");
        }

        if (marca.length() > 15){
            throw new RuntimeException("A marca do telefone pode ter no máximo 15 caracteres.");
        }

        if (modelo == null || modelo.isBlank()){
            throw new RuntimeException("O modelo do telefone é obrigatório.");
        }

        if (modelo.length() > 30){
            throw new RuntimeException("O modelo do telefone pode ter no máximo 30 caracteres.");
        }
    }
}
