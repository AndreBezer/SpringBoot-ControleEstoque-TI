package com.bezer.Gerenciamento.de.Estoque.repository;

import com.bezer.Gerenciamento.de.Estoque.model.StatusTelefone;
import com.bezer.Gerenciamento.de.Estoque.model.Telefone;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TelefoneRepository {

    Optional<Telefone> findById(Long id);

    List<Telefone> findByStatus(StatusTelefone statusTelefone);

    boolean existisByImei(String imei);

    Optional<Telefone> findByImei(String imei);

    Optional<Telefone> findByMarca(String marca);
}
