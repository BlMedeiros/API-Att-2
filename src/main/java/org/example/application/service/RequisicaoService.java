package org.example.application.service;

import org.example.domain.model.Material;
import org.example.domain.model.Requisicao;
import org.example.domain.model.enums.StatusRequisicao;
import org.example.domain.repository.MaterialRepository;
import org.example.domain.repository.RequisicaoRepository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class RequisicaoService {
    private final RequisicaoRepository requisicaoRepository;
    private final MaterialRepository materialRepository;

    public RequisicaoService(RequisicaoRepository requisicaoRepository, MaterialRepository materialRepository) {
        this.requisicaoRepository = requisicaoRepository;
        this.materialRepository = materialRepository;
    }

    public String criarRequisicao(Requisicao requisicao, List<Material> materiais) throws SQLException {
        if (requisicao == null || requisicao.getSetor().isEmpty()) {
            throw new IllegalArgumentException("Requisição e setor são obrigatórios.");
        }

        requisicao.setDataSolicitacao(LocalDate.now());
        requisicao.setStatus(StatusRequisicao.PENDENTE);

        return requisicaoRepository.criarRequisicao(requisicao, materiais);
    }

    public List<Requisicao> listarRequisicoesPendentes() throws SQLException {
        return requisicaoRepository.listarRequisicoesPendentes();
    }

    public Requisicao buscarRequisicaoComItens(int idRequisicao) throws SQLException {
        return requisicaoRepository.buscarRequisicaoComItens(idRequisicao);
    }

    public void atenderRequisicao(int idRequisicao, List<Material> materiais) throws SQLException {
        try {
            materialRepository.baixarEstoque(materiais);
            requisicaoRepository.atualizarStatus(idRequisicao, StatusRequisicao.ATENDIDA);
        } catch (SQLException e) {
            throw new SQLException("Erro ao atender requisição: " + e.getMessage(), e);
        }
    }
}