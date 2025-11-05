
package org.example.application.factory;

import org.example.application.service.FornecedorService;
import org.example.application.service.MaterialService;
import org.example.application.service.NotaEntradaService;
import org.example.application.service.RequisicaoService;
import org.example.domain.repository.*;
import org.example.persistence.dao.FornecedorRepositoryImpl;
import org.example.persistence.dao.MaterialRepositoryImpl;
import org.example.persistence.dao.NotaEntradaRepositoryImpl;
import org.example.persistence.dao.RequisicaoRepositoryImpl;

import java.util.Scanner;

public class AppFactory {

    private static final Scanner sc = new Scanner(System.in);

    private static final FornecedorRepository fornecedorRepository = new FornecedorRepositoryImpl();
    private static final MaterialRepository materialRepository = new MaterialRepositoryImpl();
    private static final NotaEntradaRepository notaEntradaRepository = new NotaEntradaRepositoryImpl();
    private static final RequisicaoRepository requisicaoRepository = new RequisicaoRepositoryImpl();

    private static final FornecedorService fornecedorService = new FornecedorService(fornecedorRepository);
    private static final MaterialService materialService = new MaterialService(materialRepository);
    private static final NotaEntradaService notaEntradaService = new NotaEntradaService(notaEntradaRepository, fornecedorRepository, materialRepository);
    private static final RequisicaoService requisicaoService = new RequisicaoService(requisicaoRepository, materialRepository);

    public static FornecedorService getFornecedorService() {
        return fornecedorService;
    }

    public static MaterialService getMaterialService() {
        return materialService;
    }

    public static NotaEntradaService getNotaEntradaService() {
        return notaEntradaService;
    }

    public static RequisicaoService getRequisicaoService() {
        return requisicaoService;
    }
}