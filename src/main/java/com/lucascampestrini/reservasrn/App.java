package com.lucascampestrini.reservasrn;

import com.lucascampestrini.reservasrn.controller.HotelController;
import com.lucascampestrini.reservasrn.model.enums.CategoriaQuarto;
import com.lucascampestrini.reservasrn.model.service.SistemaGerenciaHotel;
import com.lucascampestrini.reservasrn.view.ConsoleView;

/**
 * Ponto de entrada principal da aplicação do Sistema de Gerenciamento de
 * Reservas.
 * Responsável por inicializar e conectar as camadas MVC (Raiz de Composição).
 *
 * @author Lucas Campestrini
 * @version 1.0.0
 */
public class App {

    public static void main(String[] args) {
        // --- 1. CRIAÇÃO DAS DEPENDÊNCIAS (A Raiz de Composição) ---

        // Cria a instância única do nosso serviço (o "cérebro")
        SistemaGerenciaHotel servico = new SistemaGerenciaHotel();

        // Cria a instância única da nossa view
        ConsoleView view = new ConsoleView();

        // --- 2. SETUP DO "MUNDO" (Estado Inicial do Sistema) ---

        // Vamos criar um hotel de exemplo com alguns quartos para que a aplicação já
        // comece com dados.
        String nomeHotelPrincipal = "Hotel Paradiso RB";
        servico.adicionarHotel(nomeHotelPrincipal);

        // Adiciona 5 quartos de categorias variadas
        servico.adicionarQuarto(nomeHotelPrincipal, 101, CategoriaQuarto.LUXO);
        servico.adicionarQuarto(nomeHotelPrincipal, 102, CategoriaQuarto.LUXO);
        servico.adicionarQuarto(nomeHotelPrincipal, 201, CategoriaQuarto.ECONOMICO);
        servico.adicionarQuarto(nomeHotelPrincipal, 202, CategoriaQuarto.ECONOMICO);
        servico.adicionarQuarto(nomeHotelPrincipal, 301, CategoriaQuarto.SUITE);

        // --- 3. INJEÇÃO DE DEPENDÊNCIA E INICIALIZAÇÃO ---

        // Cria o controller, injetando o serviço e a view.
        HotelController controller = new HotelController(servico, view);

        // Inicia o loop principal da aplicação.
        controller.iniciar();
    }
}