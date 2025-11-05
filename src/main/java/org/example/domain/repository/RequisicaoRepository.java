package org.example.domain.repository;

import org.example.domain.model.Material;
import org.example.domain.model.Requisicao;
import org.example.domain.model.enums.StatusRequisicao;

import java.sql.SQLException;
import java.util.List;

public interface RequisicaoRepository {
    String criarRequisicao(Requisicao requisicao, List<Material> materiais) throws SQLException;
    List<Requisicao> listarRequisicoesPendentes() throws SQLException;
    Requisicao buscarRequisicaoComItens(int idRequisicao) throws SQLException;
    void atualizarStatus(int idRequisicao, StatusRequisicao status) throws SQLException;
}