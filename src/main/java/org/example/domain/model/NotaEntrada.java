package org.example.domain.model;

import java.time.LocalDate;
import java.util.List;

public class NotaEntrada {
    private int id;
    private int idFornecedor;
    private LocalDate dataEntrada;
    private List<Material> materiais;

    public NotaEntrada(int id, int idFornecedor, LocalDate dataEntrada, List<Material> materiais) {
        this.id = id;
        this.idFornecedor = idFornecedor;
        this.dataEntrada = dataEntrada;
        this.materiais = materiais;
    }

    public NotaEntrada(int idFornecedor, LocalDate dataEntrada) {
        this.idFornecedor = idFornecedor;
        this.dataEntrada = dataEntrada;
    }

    public NotaEntrada(int id, int idFornecedor, LocalDate dataEntrada) {
        this.id = id;
        this.idFornecedor = idFornecedor;
        this.dataEntrada = dataEntrada;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdFornecedor() {
        return idFornecedor;
    }

    public void setIdFornecedor(int idFornecedor) {
        this.idFornecedor = idFornecedor;
    }

    public LocalDate getDataEntrada() {
        return dataEntrada;
    }

    public void setDataEntrada(LocalDate dataEntrada) {
        this.dataEntrada = dataEntrada;
    }

    public List<Material> getMateriais() {
        return materiais;
    }

    public void setMateriais(List<Material> materiais) {
        this.materiais = materiais;
    }
}