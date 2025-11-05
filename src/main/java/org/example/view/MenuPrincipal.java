
package org.example.view;

import org.example.application.service.FornecedorService;
import org.example.application.service.MaterialService;
import org.example.application.service.NotaEntradaService;
import org.example.application.service.RequisicaoService;
import org.example.domain.model.*;
import org.example.domain.model.enums.StatusRequisicao;
import org.example.shared.ConsoleUtil;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.stream.Collectors;

public class MenuPrincipal {
    private final Scanner sc;
    private final FornecedorService fornecedorService;
    private final MaterialService materialService;
    private final NotaEntradaService notaEntradaService;
    private final RequisicaoService requisicaoService;

    public MenuPrincipal(Scanner sc, FornecedorService fornecedorService, MaterialService materialService, NotaEntradaService notaEntradaService, RequisicaoService requisicaoService) {
        this.sc = sc;
        this.fornecedorService = fornecedorService;
        this.materialService = materialService;
        this.notaEntradaService = notaEntradaService;
        this.requisicaoService = requisicaoService;
    }

    public boolean exibirMenu() throws SQLException {
        System.out.println("\n===== SISTEMA DE ALMOXARIFADO =====");
        System.out.println("[1] Cadastrar Fornecedor");
        System.out.println("[2] Cadastrar Material");
        System.out.println("[3] Registrar Nota de Entrada");
        System.out.println("[4] Criar Requisição de Material");
        System.out.println("[5] Atender Requisição");
        System.out.println("[0] Sair");

        int opcao = ConsoleUtil.lerOpcao("Digite uma opção: ");

        switch (opcao) {
            case 1:
                cadastrarFornecedor();
                break;
            case 2:
                cadastrarMaterial();
                break;
            case 3:
                registrarNotaEntrada();
                break;
            case 4:
                criarRequisicao();
                break;
            case 5:
                atenderRequisicao();
                break;
            case 0:
                System.out.println("Encerrando o sistema...");
                return false;
            default:
                System.out.println("Opção inválida! Tente novamente.");
        }

        return true;
    }

    private void cadastrarFornecedor() {
        String nome = ConsoleUtil.lerTexto("Digite o nome do fornecedor: ");
        String cnpj = ConsoleUtil.lerTexto("Digite o CNPJ do fornecedor: ");

        if (nome.isEmpty() || cnpj.isEmpty()) {
            System.out.println("Nome e CNPJ são obrigatórios!");
            return;
        }

        Fornecedor fornecedor = new Fornecedor(nome, cnpj);
        String resultado = fornecedorService.cadastrarFornecedor(fornecedor);
        System.out.println(resultado);
    }

    private void cadastrarMaterial() {
        String nome = ConsoleUtil.lerTexto("Digite o nome do material: ");
        String unidade = ConsoleUtil.lerTexto("Digite a unidade de medida (kg, m, peça, etc.): ");
        Double estoque = ConsoleUtil.lerDouble("Digite a quantidade inicial em estoque: ");

        if (nome.isEmpty() || unidade.isEmpty()) {
            System.out.println("Nome e unidade são obrigatórios!");
            return;
        }

        if (estoque < 0) {
            System.out.println("Valor de estoque inválido!");
            return;
        }

        Material material = new Material(nome, unidade, estoque);
        String resultado = materialService.cadastrarMaterial(material);
        System.out.println(resultado);
    }

    private void registrarNotaEntrada() throws SQLException {
        List<Fornecedor> fornecedores = fornecedorService.listarTodosFornecedores();

        if (fornecedores.isEmpty()) {
            System.out.println("Nenhum fornecedor cadastrado!");
            return;
        }

        System.out.println("\n----- Fornecedores -----");
        fornecedores.forEach(f -> {
            System.out.printf("ID: %-5d | Nome: %-30s | CNPJ: %s%n", f.getId(), f.getNome(), f.getCnpj());
        });

        int idFornecedor = ConsoleUtil.lerOpcao("Digite o ID do fornecedor: ");

        List<Material> materiais = materialService.listarTodosMateriais();

        if (materiais.isEmpty()) {
            System.out.println("Nenhum material cadastrado!");
            return;
        }

        System.out.println("\n----- Materiais Disponíveis -----");
        materiais.forEach(m -> {
            System.out.printf("ID: %-5d | Nome: %-30s | Unidade: %-10s | Estoque: %.2f%n",
                    m.getId(), m.getNome(), m.getUnidade(), m.getEstoque());
        });

        List<Material> materiaisSelecionados = new ArrayList<>();
        List<Integer> idsMaterialJaAdicionado = new ArrayList<>();

        System.out.println("\n----- Seleção de Materiais -----");
        System.out.println("Digite o ID dos materiais (ou 0 para finalizar):");

        while (true) {
            System.out.print("ID: ");

            if (sc.hasNextInt()) {
                int idMaterial = sc.nextInt();
                sc.nextLine();

                if (idMaterial == 0) {
                    break;
                }

                if (idsMaterialJaAdicionado.contains(idMaterial)) {
                    System.out.println("Material já adicionado!");
                    continue;
                }

                boolean materialValido = materiais.stream().anyMatch(m -> m.getId() == idMaterial);

                if (materialValido) {
                    Double quantidade = ConsoleUtil.lerDouble("Digite a quantidade: ");

                    if (quantidade < 0) {
                        System.out.println("Quantidade inválida!");
                        continue;
                    }

                    materiaisSelecionados.add(new Material(idMaterial, quantidade));
                    idsMaterialJaAdicionado.add(idMaterial);
                    System.out.println("Material adicionado!");
                } else {
                    System.out.println("ID inválido!");
                }
            } else {
                System.out.println("Entrada inválida!");
                sc.nextLine();
            }
        }

        if (materiaisSelecionados.isEmpty()) {
            System.out.println("Nenhum material selecionado!");
            return;
        }

        NotaEntrada notaEntrada = new NotaEntrada(idFornecedor, java.time.LocalDate.now());
        String resultado = notaEntradaService.registrarNotaEntrada(notaEntrada, materiaisSelecionados);
        System.out.println(resultado);
    }

    private void criarRequisicao() throws SQLException {
        String setor = ConsoleUtil.lerTexto("Digite o setor requisitante: ");

        if (setor.isEmpty()) {
            System.out.println("Setor é obrigatório!");
            return;
        }

        List<Material> materiais = materialService.listarTodosMateriais();

        if (materiais.isEmpty()) {
            System.out.println("Nenhum material cadastrado!");
            return;
        }

        System.out.println("\n----- Materiais Disponíveis -----");
        materiais.forEach(m -> {
            System.out.printf("ID: %-5d | Nome: %-30s | Unidade: %-10s | Estoque: %.2f%n",
                    m.getId(), m.getNome(), m.getUnidade(), m.getEstoque());
        });

        List<Material> materiaisSelecionados = new ArrayList<>();
        List<Integer> idsMaterialJaAdicionado = new ArrayList<>();

        System.out.println("\n----- Seleção de Materiais -----");
        System.out.println("Digite o ID dos materiais (ou 0 para finalizar):");

        while (true) {
            System.out.print("ID: ");

            if (sc.hasNextInt()) {
                int idMaterial = sc.nextInt();
                sc.nextLine();

                if (idMaterial == 0) {
                    break;
                }

                if (idsMaterialJaAdicionado.contains(idMaterial)) {
                    System.out.println("Material já adicionado!");
                    continue;
                }

                Material materialEncontrado = materiais.stream()
                        .filter(m -> m.getId() == idMaterial)
                        .findFirst()
                        .orElse(null);

                if (materialEncontrado != null) {
                    Double quantidade = ConsoleUtil.lerDouble("Digite a quantidade: ");

                    if (quantidade > materialEncontrado.getEstoque()) {
                        System.out.println("Quantidade solicitada ultrapassa o estoque disponível!");
                        continue;
                    }

                    if (quantidade <= 0) {
                        System.out.println("Quantidade inválida!");
                        continue;
                    }

                    materiaisSelecionados.add(new Material(idMaterial, quantidade));
                    idsMaterialJaAdicionado.add(idMaterial);
                    System.out.println("Material adicionado!");
                } else {
                    System.out.println("ID inválido!");
                }
            } else {
                System.out.println("Entrada inválida!");
                sc.nextLine();
            }
        }

        if (materiaisSelecionados.isEmpty()) {
            System.out.println("Nenhum material selecionado!");
            return;
        }

        Requisicao requisicao = new Requisicao(setor);
        String resultado = requisicaoService.criarRequisicao(requisicao, materiaisSelecionados);
        System.out.println(resultado);
    }

    private void atenderRequisicao() throws SQLException {
        List<Requisicao> requisicoes = requisicaoService.listarRequisicoesPendentes();

        if (requisicoes.isEmpty()) {
            System.out.println("Nenhuma requisição pendente!");
            return;
        }

        System.out.println("\n----- Requisições Pendentes -----");
        requisicoes.forEach(r -> {
            System.out.printf("ID: %-5d | Setor: %-20s | Data: %s | Status: %s%n",
                    r.getId(), r.getSetor(), r.getDataSolicitacao().toString().replace("-", "/"), r.getStatus());
        });

        int idRequisicao = ConsoleUtil.lerOpcao("Digite o ID da requisição a ser atendida: ");

        Requisicao requisicao = requisicaoService.buscarRequisicaoComItens(idRequisicao);

        if (requisicao == null || requisicao.getStatus() != StatusRequisicao.PENDENTE) {
            System.out.println("Requisição não encontrada ou não está pendente!");
            return;
        }

        if (requisicao.getMateriaisRequisitados() == null || requisicao.getMateriaisRequisitados().isEmpty()) {
            System.out.println("A requisição não possui materiais associados!");
            return;
        }

        System.out.println("\n----- Materiais da Requisição -----");
        requisicao.getMateriaisRequisitados().forEach(m -> {
            System.out.printf("ID: %-5d | Nome: %-30s | Quantidade: %.2f%n",
                    m.getId(), m.getNome(), m.getEstoque());
        });

        List<Material> materiaisNecessarios = requisicao.getMateriaisRequisitados();
        List<Material> materiaisEmEstoque = materialService.listarTodosMateriais();

        Map<Integer, Double> estoqueMap = materiaisEmEstoque.stream()
                .collect(Collectors.toMap(Material::getId, Material::getEstoque));

        boolean estoqueSuficiente = true;
        for (Material materialNecessario : materiaisNecessarios) {
            double estoqueAtual = estoqueMap.getOrDefault(materialNecessario.getId(), 0.0);
            if (materialNecessario.getEstoque() > estoqueAtual) {
                System.out.printf("Estoque insuficiente! Material: %s. Necessário: %.2f, Disponível: %.2f%n",
                        materialNecessario.getNome(), materialNecessario.getEstoque(), estoqueAtual);
                estoqueSuficiente = false;
                break;
            }
        }

        if (!estoqueSuficiente) {
            System.out.println("Estoque insuficiente para atender a requisição!");
            return;
        }

        try {
            requisicaoService.atenderRequisicao(idRequisicao, materiaisNecessarios);
            System.out.println("Requisição atendida com sucesso!");
        } catch (SQLException e) {
            System.out.println("Erro ao atender requisição: " + e.getMessage());
        }
    }
}
