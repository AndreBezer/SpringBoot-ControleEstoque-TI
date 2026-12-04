package com.bezer.Gerenciamento.de.Estoque.dto;

import com.bezer.Gerenciamento.de.Estoque.model.SetorFuncionario;

public record AtualizarFuncionarioRequest(String nome, Long cracha, SetorFuncionario setorFuncionario) {}