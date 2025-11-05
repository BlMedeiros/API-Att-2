package org.example.persistence.dao;

import org.example.domain.model.Material;
import org.example.domain.model.NotaEntrada;
import org.example.domain.repository.NotaEntradaRepository;
import org.example.persistence.connection.ConnectionDatabase;

import java.sql.*;
import java.util.List;

public class NotaEntradaRepositoryImpl implements NotaEntradaRepository {

    @Override
    public String registrarNotaEntrada(NotaEntrada notaEntrada) {
        String insertQuery = "INSERT INTO NotaEntrada(idFornecedor, dataEntrada) VALUES(?, ?)";

        try (Connection con = ConnectionDatabase.conectar();
             PreparedStatement stmt = con.prepareStatement(insertQuery, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, notaEntrada.getIdFornecedor());
            stmt.setDate(2, Date.valueOf(notaEntrada.getDataEntrada()));

            int linhasAfetadas = stmt.executeUpdate();

            if (linhasAfetadas > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    notaEntrada.setId(rs.getInt(1));
                }
                return "Nota de entrada registrada com sucesso!";
            } else {
                return "Erro ao registrar nota de entrada!";
            }
        } catch (SQLException e) {
            return "Erro ao registrar: " + e.getMessage();
        }
    }

    @Override
    public void registrarNotaEntradaItens(int idNotaEntrada, List<Material> materiais) throws SQLException {
        String insertQuery = "INSERT INTO NotaEntradaItem(idNotaEntrada, idMaterial, quantidade) VALUES(?, ?, ?)";

        try (Connection con = ConnectionDatabase.conectar();
             PreparedStatement stmt = con.prepareStatement(insertQuery)) {

            for (Material material : materiais) {
                stmt.setInt(1, idNotaEntrada);
                stmt.setInt(2, material.getId());
                stmt.setDouble(3, material.getEstoque());
                stmt.executeUpdate();
            }
        }
    }
}