package org.example.domain.repository;

import org.example.domain.model.Fornecedor;

import java.util.List;

public interface FornecedorRepository {
    String cadastrarFornecedor(Fornecedor fornecedor);
    boolean buscarFornecedorExistente(Fornecedor fornecedor);
    List<Fornecedor> listarTodosFornecedores();
}