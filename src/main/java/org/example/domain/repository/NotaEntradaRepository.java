package org.example.domain.repository;

import org.example.domain.model.Material;
import org.example.domain.model.NotaEntrada;

import java.sql.SQLException;
import java.util.List;

public interface NotaEntradaRepository {
    String registrarNotaEntrada(NotaEntrada notaEntrada);
    void registrarNotaEntradaItens(int idNotaEntrada, List<Material> materiais) throws SQLException;
}