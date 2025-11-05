package org.example.persistence.dao;

import org.example.domain.model.Material;
import org.example.domain.repository.MaterialRepository;
import org.example.persistence.connection.ConnectionDatabase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MaterialRepositoryImpl implements MaterialRepository {

    @Override
    public String cadastrarMaterial(Material material) {
        String insertQuery = "INSERT INTO Material(nome, unidade, estoque) VALUES (?, ?, ?)";

        try (Connection con = ConnectionDatabase.conectar();
             PreparedStatement stmt = con.prepareStatement(insertQuery)) {

            stmt.setString(1, material.getNome());
            stmt.setString(2, material.getUnidade());
            stmt.setDouble(3, material.getEstoque());

            int linhasAfetadas = stmt.executeUpdate();

            if (linhasAfetadas > 0) {
                return "Material cadastrado com sucesso!";
            } else {
                return "Erro ao cadastrar material!";
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean buscarMaterialExistente(Material material) {
        String selectQuery = "SELECT nome FROM Material WHERE nome = ?";

        try (Connection con = ConnectionDatabase.conectar();
             PreparedStatement stmt = con.prepareStatement(selectQuery)) {

            stmt.setString(1, material.getNome());

            ResultSet rs = stmt.executeQuery();

            return rs.next();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Material> listarTodosMateriais() {
        String selectQuery = "SELECT id, nome, unidade, estoque FROM Material";

        List<Material> materiais = new ArrayList<>();

        try (Connection con = ConnectionDatabase.conectar();
             PreparedStatement stmt = con.prepareStatement(selectQuery)) {

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("id");
                String nome = rs.getString("nome");
                String unidade = rs.getString("unidade");
                Double estoque = rs.getDouble("estoque");

                materiais.add(new Material(id, nome, unidade, estoque));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return materiais;
    }

    @Override
    public void atualizarEstoqueEntrada(List<Material> materiais) throws SQLException {
        String sql = "UPDATE Material SET estoque = estoque + ? WHERE id = ?";

        try (Connection con = ConnectionDatabase.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            for (Material material : materiais) {
                stmt.setDouble(1, material.getEstoque());
                stmt.setInt(2, material.getId());
                stmt.addBatch();
            }

            stmt.executeBatch();
        }
    }

    @Override
    public void baixarEstoque(List<Material> materiais) throws SQLException {
        String sql = "UPDATE Material SET estoque = estoque - ? WHERE id = ?";

        try (Connection con = ConnectionDatabase.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            for (Material material : materiais) {
                stmt.setDouble(1, material.getEstoque());
                stmt.setInt(2, material.getId());
                stmt.addBatch();
            }

            int[] linhasAfetadas = stmt.executeBatch();

            for (int count : linhasAfetadas) {
                if (count == 0) {
                    System.err.println("Aviso: Baixa de estoque falhou para um dos materiais.");
                }
            }
        }
    }
}