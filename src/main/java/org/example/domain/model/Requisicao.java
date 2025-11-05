package org.example.domain.model;

import org.example.domain.model.enums.StatusRequisicao;

import java.time.LocalDate;
import java.util.List;

public class Requisicao {
    private int id;
    private String setor;
    private LocalDate dataSolicitacao;
    private StatusRequisicao status;
    private List<Material> materiaisRequisitados;

    public Requisicao(int id, String setor, LocalDate dataSolicitacao, StatusRequisicao status, List<Material> materiaisRequisitados) {
        this.id = id;
        this.setor = setor;
        this.dataSolicitacao = dataSolicitacao;
        this.status = status;
        this.materiaisRequisitados = materiaisRequisitados;
    }

    public Requisicao(String setor) {
        this.setor = setor;
    }

    public Requisicao(int id, String setor, LocalDate dataSolicitacao, StatusRequisicao status) {
        this.id = id;
        this.setor = setor;
        this.dataSolicitacao = dataSolicitacao;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getSetor() {
        return setor;
    }

    public void setSetor(String setor) {
        this.setor = setor;
    }

    public LocalDate getDataSolicitacao() {
        return dataSolicitacao;
    }

    public void setDataSolicitacao(LocalDate dataSolicitacao) {
        this.dataSolicitacao = dataSolicitacao;
    }

    public StatusRequisicao getStatus() {
        return status;
    }

    public void setStatus(StatusRequisicao status) {
        this.status = status;
    }

    public List<Material> getMateriaisRequisitados() {
        return materiaisRequisitados;
    }

    public void setMateriaisRequisitados(List<Material> materiaisRequisitados) {
        this.materiaisRequisitados = materiaisRequisitados;
    }
}