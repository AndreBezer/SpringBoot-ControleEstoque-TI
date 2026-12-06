package com.bezer.Gerenciamento.de.Estoque.model;

import jakarta.persistence.*;

@Entity
@Table(name = "Telefone")
public class Telefone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 15)
    private String marca;

    @Column(nullable = false, length = 30)
    private String modelo;

    private String statusTelefone;

    @Column(nullable = false, unique = true)
    private String tagPatrimonioCelular;

    @OneToOne
    @JoinColumn(name = "funcionario_id")
    private Funcionario funcionario;

    public Telefone() {
    }

    public Telefone(Long id, String marca, String modelo, String statusTelefone, String tagPatrimonioCelular, Funcionario funcionario) {
        this.id = id;
        this.marca = marca;
        this.modelo = modelo;
        this.statusTelefone = statusTelefone;
        this.tagPatrimonioCelular = tagPatrimonioCelular;
        this.funcionario = funcionario;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public String getStatusTelefone() {
        return statusTelefone;
    }

    public void setStatusTelefone(String statusTelefone) {
        this.statusTelefone = statusTelefone;
    }

    public String getTagPatrimonioCelular() {
        return tagPatrimonioCelular;
    }

    public void setTagPatrimonioCelular(String tagPatrimonioCelular) {
        this.tagPatrimonioCelular = tagPatrimonioCelular;
    }

    public Funcionario getFuncionario() {
        return funcionario;
    }

    public void setFuncionario(Funcionario funcionario) {
        this.funcionario = funcionario;
    }
}
