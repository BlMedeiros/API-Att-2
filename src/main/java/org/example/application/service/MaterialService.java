package org.example.application.service;

import org.example.domain.model.Material;
import org.example.domain.repository.MaterialRepository;

import java.util.List;

public class MaterialService {
    private final MaterialRepository materialRepository;

    public MaterialService(MaterialRepository materialRepository) {
        this.materialRepository = materialRepository;
    }

    public String cadastrarMaterial(Material material) {
        if (material == null || material.getNome().isEmpty()) {
            throw new IllegalArgumentException("Material e nome são obrigatórios.");
        }

        if (material.getEstoque() < 0) {
            return "Valor de estoque inválido!";
        }

        boolean materialExiste = materialRepository.buscarMaterialExistente(material);

        if (!materialExiste) {
            return materialRepository.cadastrarMaterial(material);
        } else {
            return "Material já cadastrado!";
        }
    }

    public List<Material> listarTodosMateriais() {
        return materialRepository.listarTodosMateriais();
    }
}