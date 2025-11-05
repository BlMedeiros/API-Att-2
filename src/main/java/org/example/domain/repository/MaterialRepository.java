package org.example.domain.repository;

import org.example.domain.model.Material;

import java.sql.SQLException;
import java.util.List;

public interface MaterialRepository {
    String cadastrarMaterial(Material material);
    boolean buscarMaterialExistente(Material material);
    List<Material> listarTodosMateriais();
    void atualizarEstoqueEntrada(List<Material> materiais) throws SQLException;
    void baixarEstoque(List<Material> materiais) throws SQLException;
}
