package org.example.application.service;

import org.example.domain.model.Fornecedor;
import org.example.domain.repository.FornecedorRepository;

import java.util.List;

public class FornecedorService {
    private final FornecedorRepository fornecedorRepository;

    public FornecedorService(FornecedorRepository fornecedorRepository) {
        this.fornecedorRepository = fornecedorRepository;
    }

    public String cadastrarFornecedor(Fornecedor fornecedor) {
        if (fornecedor == null || fornecedor.getNome().isEmpty() || fornecedor.getCnpj().isEmpty()) {
            throw new IllegalArgumentException("Fornecedor, nome e CNPJ são obrigatórios.");
        }

        boolean fornecedorExiste = fornecedorRepository.buscarFornecedorExistente(fornecedor);

        if (!fornecedorExiste) {
            return fornecedorRepository.cadastrarFornecedor(fornecedor);
        } else {
            return "CNPJ já cadastrado!";
        }
    }

    public List<Fornecedor> listarTodosFornecedores() {
        return fornecedorRepository.listarTodosFornecedores();
    }
}