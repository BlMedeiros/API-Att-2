package org.example.persistence.dao;

import org.example.domain.model.Fornecedor;
import org.example.domain.repository.FornecedorRepository;
import org.example.persistence.connection.ConnectionDatabase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FornecedorRepositoryImpl implements FornecedorRepository {

    @Override
    public String cadastrarFornecedor(Fornecedor fornecedor) {
        String insertQuery = "INSERT INTO Fornecedor(nome, cnpj) VALUES (?, ?)";

        try (Connection con = ConnectionDatabase.conectar();
             PreparedStatement stmt = con.prepareStatement(insertQuery)) {

            stmt.setString(1, fornecedor.getNome());
            stmt.setString(2, fornecedor.getCnpj());

            int linhasAfetadas = stmt.executeUpdate();

            if (linhasAfetadas > 0) {
                return "Fornecedor cadastrado com sucesso!";
            } else {
                return "Erro ao cadastrar fornecedor!";
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean buscarFornecedorExistente(Fornecedor fornecedor) {
        String selectQuery = "SELECT cnpj FROM Fornecedor WHERE cnpj = ?";

        try (Connection con = ConnectionDatabase.conectar();
             PreparedStatement stmt = con.prepareStatement(selectQuery)) {

            stmt.setString(1, fornecedor.getCnpj());

            ResultSet rs = stmt.executeQuery();

            return rs.next();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Fornecedor> listarTodosFornecedores() {
        String selectQuery = "SELECT id, nome, cnpj FROM Fornecedor";

        List<Fornecedor> fornecedores = new ArrayList<>();

        try (Connection con = ConnectionDatabase.conectar();
             PreparedStatement stmt = con.prepareStatement(selectQuery)) {

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("id");
                String nome = rs.getString("nome");
                String cnpj = rs.getString("cnpj");

                fornecedores.add(new Fornecedor(id, nome, cnpj));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return fornecedores;
    }
}