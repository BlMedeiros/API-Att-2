package org.example;

import org.example.application.factory.AppFactory;
import org.example.application.service.FornecedorService;
import org.example.application.service.MaterialService;
import org.example.application.service.NotaEntradaService;
import org.example.application.service.RequisicaoService;
import org.example.view.MenuPrincipal;

import java.sql.SQLException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws SQLException {
        Scanner sc = new Scanner(System.in);

        FornecedorService fornecedorService = AppFactory.getFornecedorService();
        MaterialService materialService = AppFactory.getMaterialService();
        NotaEntradaService notaEntradaService = AppFactory.getNotaEntradaService();
        RequisicaoService requisicaoService = AppFactory.getRequisicaoService();

        MenuPrincipal menuPrincipal = new MenuPrincipal(sc, fornecedorService, materialService, notaEntradaService, requisicaoService);

        while (menuPrincipal.exibirMenu()) {

        }
    }
}