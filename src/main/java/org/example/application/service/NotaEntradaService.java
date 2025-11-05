package org.example.application.service;

import org.example.domain.model.Material;
import org.example.domain.model.NotaEntrada;
import org.example.domain.repository.FornecedorRepository;
import org.example.domain.repository.MaterialRepository;
import org.example.domain.repository.NotaEntradaRepository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class NotaEntradaService {
    private final NotaEntradaRepository notaEntradaRepository;
    private final FornecedorRepository fornecedorRepository;
    private final MaterialRepository materialRepository;

    public NotaEntradaService(NotaEntradaRepository notaEntradaRepository, FornecedorRepository fornecedorRepository, MaterialRepository materialRepository) {
        this.notaEntradaRepository = notaEntradaRepository;
        this.fornecedorRepository = fornecedorRepository;
        this.materialRepository = materialRepository;
    }

    public String registrarNotaEntrada(NotaEntrada notaEntrada, List<Material> materiais) {
        if (notaEntrada == null) {
            throw new RuntimeException("Nota de entrada não pode ser nula.");
        }

        notaEntrada.setDataEntrada(LocalDate.now());

        String resultado = notaEntradaRepository.registrarNotaEntrada(notaEntrada);

        if (resultado.contains("sucesso")) {
            try {
                notaEntradaRepository.registrarNotaEntradaItens(notaEntrada.getId(), materiais);
                materialRepository.atualizarEstoqueEntrada(materiais);
            } catch (SQLException e) {
                return "Erro ao registrar itens da nota: " + e.getMessage();
            }
        }

        return resultado;
    }
}