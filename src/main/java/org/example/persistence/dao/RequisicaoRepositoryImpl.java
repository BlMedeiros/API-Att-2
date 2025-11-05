package org.example.persistence.dao;

import org.example.domain.model.Material;
import org.example.domain.model.Requisicao;
import org.example.domain.model.enums.StatusRequisicao;
import org.example.domain.repository.RequisicaoRepository;
import org.example.persistence.connection.ConnectionDatabase;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RequisicaoRepositoryImpl implements RequisicaoRepository {

    @Override
    public String criarRequisicao(Requisicao requisicao, List<Material> materiais) throws SQLException {
        String insertQuery = "INSERT INTO Requisicao(setor, dataSolicitacao, status) VALUES(?, ?, ?)";

        try (Connection con = ConnectionDatabase.conectar();
             PreparedStatement stmt = con.prepareStatement(insertQuery, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, requisicao.getSetor());
            stmt.setDate(2, Date.valueOf(requisicao.getDataSolicitacao()));
            stmt.setString(3, requisicao.getStatus().toString());

            int linhasAfetadas = stmt.executeUpdate();

            if (linhasAfetadas > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    int idRequisicao = rs.getInt(1);
                    cadastrarRequisicaoItens(idRequisicao, materiais);
                }
                return "Requisição de material criada com sucesso!";
            } else {
                return "Erro ao criar requisição!";
            }
        }
    }

    private void cadastrarRequisicaoItens(int idRequisicao, List<Material> materiais) throws SQLException {
        String insertQuery = "INSERT INTO RequisicaoItem(idRequisicao, idMaterial, quantidade) VALUES(?, ?, ?)";

        try (Connection con = ConnectionDatabase.conectar();
             PreparedStatement stmt = con.prepareStatement(insertQuery)) {

            for (Material material : materiais) {
                stmt.setInt(1, idRequisicao);
                stmt.setInt(2, material.getId());
                stmt.setDouble(3, material.getEstoque());
                stmt.executeUpdate();
            }
        }
    }

    @Override
    public List<Requisicao> listarRequisicoesPendentes() throws SQLException {
        List<Requisicao> requisicoes = new ArrayList<>();
        String selectQuery = "SELECT id, setor, dataSolicitacao, status FROM Requisicao WHERE status = 'PENDENTE'";

        try (Connection con = ConnectionDatabase.conectar();
             PreparedStatement stmt = con.prepareStatement(selectQuery)) {

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("id");
                String setor = rs.getString("setor");
                LocalDate dataSolicitacao = rs.getDate("dataSolicitacao").toLocalDate();
                String statusString = rs.getString("status");

                StatusRequisicao status = StatusRequisicao.valueOf(statusString.toUpperCase());

                requisicoes.add(new Requisicao(id, setor, dataSolicitacao, status));
            }
        }
        return requisicoes;
    }

    @Override
    public Requisicao buscarRequisicaoComItens(int idRequisicao) throws SQLException {
        Requisicao requisicao = null;
        List<Material> materiaisRequisitados = new ArrayList<>();

        String sqlRequisicao = "SELECT id, setor, dataSolicitacao, status FROM Requisicao WHERE id = ?";

        try (Connection con = ConnectionDatabase.conectar();
             PreparedStatement stmt = con.prepareStatement(sqlRequisicao)) {

            stmt.setInt(1, idRequisicao);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    requisicao = new Requisicao(
                            rs.getInt("id"),
                            rs.getString("setor"),
                            rs.getDate("dataSolicitacao").toLocalDate(),
                            StatusRequisicao.valueOf(rs.getString("status").toUpperCase())
                    );
                } else {
                    return null;
                }
            }

            if (requisicao != null) {
                String sqlItens = "SELECT ri.idMaterial, ri.quantidade, m.nome, m.unidade FROM RequisicaoItem ri JOIN Material m ON ri.idMaterial = m.id WHERE ri.idRequisicao = ?";

                try (PreparedStatement psItens = con.prepareStatement(sqlItens)) {
                    psItens.setInt(1, idRequisicao);
                    try (ResultSet rsItens = psItens.executeQuery()) {
                        while (rsItens.next()) {
                            int idMaterial = rsItens.getInt("idMaterial");
                            double quantidade = rsItens.getDouble("quantidade");
                            String nomeMaterial = rsItens.getString("nome");
                            String unidade = rsItens.getString("unidade");

                            Material material = new Material(idMaterial, nomeMaterial, unidade, 0.0);
                            material.setEstoque(quantidade);
                            materiaisRequisitados.add(material);
                        }
                    }
                }

                requisicao.setMateriaisRequisitados(materiaisRequisitados);
            }
        }

        return requisicao;
    }

    @Override
    public void atualizarStatus(int idRequisicao, StatusRequisicao status) throws SQLException {
        String sql = "UPDATE Requisicao SET status = ? WHERE id = ?";

        try (Connection con = ConnectionDatabase.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, status.name());
            stmt.setInt(2, idRequisicao);

            stmt.executeUpdate();
        }
    }
}