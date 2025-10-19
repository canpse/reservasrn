package com.lucascampestrini.reservasrn.controller;

import com.lucascampestrini.reservasrn.model.service.SistemaGerenciaHotel;
import com.lucascampestrini.reservasrn.view.ConsoleView;

/**
 * Orquestra o fluxo da aplicação, conectando a View (entrada do usuário)
 * com o Model/Service (lógica de negócio).
 *
 * @author Lucas Campestrini
 * @version 1.0.0
 */
public class HotelController {

    private final SistemaGerenciaHotel servico;
    private final ConsoleView view;

    /**
     * Construtor que implementa a Injeção de Dependência.
     * O Controller recebe as instâncias de que precisa para trabalhar.
     *
     * @param servico A instância do serviço de lógica de negócio.
     * @param view    A instância da view responsável pela interação com o console.
     */
    public HotelController(SistemaGerenciaHotel servico, ConsoleView view) {
        this.servico = servico;
        this.view = view;
    }

    /**
     * Inicia o loop principal da aplicação.
     */
    public void iniciar() {
        System.out.println("Bem-vindo ao Sistema de Gerenciamento de Reservas!");
        System.out.println("Sistema iniciado com sucesso. (Lógica do menu a ser implementada).");
    }
}