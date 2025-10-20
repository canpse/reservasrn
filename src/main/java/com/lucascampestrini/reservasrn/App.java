package com.lucascampestrini.reservasrn;

import java.time.LocalDate;

import com.lucascampestrini.reservasrn.controller.HotelController;
import com.lucascampestrini.reservasrn.model.domain.Reserva;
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
        // Popula o sistema com algumas reservas de teste
        popularDadosDeTeste(servico, nomeHotelPrincipal);
        // --- 3. INJEÇÃO DE DEPENDÊNCIA E INICIALIZAÇÃO ---

        // Cria o controller, injetando o serviço e a view.
        HotelController controller = new HotelController(servico, view);

        // Inicia o loop principal da aplicação.
        controller.iniciar();
    }

    /**
     * Popula o sistema com um conjunto de dados de teste para facilitar a
     * demonstração e depuração.
     * Cria várias reservas ativas e canceladas em diferentes quartos e datas.
     *
     * @param servico   A instância do serviço a ser populada.
     * @param nomeHotel O nome do hotel onde os dados serão inseridos.
     */
    public static void popularDadosDeTeste(SistemaGerenciaHotel servico, String nomeHotel) {
        System.out.println("\n[Semeando dados de teste no sistema...]");

        // --- Reservas Ativas ---

        // Quarto 101 (LUXO) - Ficará bem movimentado
        servico.cadastrarReserva(nomeHotel, new Reserva("111.111.111-11", "Ana Silva", 101,
                LocalDate.of(2025, 1, 5), LocalDate.of(2025, 1, 10), CategoriaQuarto.LUXO));
        servico.cadastrarReserva(nomeHotel, new Reserva("222.222.222-22", "Bruno Costa", 101,
                LocalDate.of(2025, 1, 12), LocalDate.of(2025, 1, 18), CategoriaQuarto.LUXO));

        // Quarto 201 (ECONOMICO)
        servico.cadastrarReserva(nomeHotel, new Reserva("333.333.333-33", "Carlos Dias", 201,
                LocalDate.of(2025, 1, 8), LocalDate.of(2025, 1, 15), CategoriaQuarto.ECONOMICO));

        // Quarto 301 (SUITE)
        servico.cadastrarReserva(nomeHotel, new Reserva("444.444.444-44", "Daniela Rocha", 301,
                LocalDate.of(2025, 2, 1), LocalDate.of(2025, 2, 10), CategoriaQuarto.SUITE));

        // --- Reservas que serão Canceladas ---

        // Reserva para o quarto 102 (LUXO)
        Reserva reservaParaCancelar1 = new Reserva("555.555.555-55", "Eduardo Lima", 102,
                LocalDate.of(2025, 3, 1), LocalDate.of(2025, 3, 5), CategoriaQuarto.LUXO);
        servico.cadastrarReserva(nomeHotel, reservaParaCancelar1);
        servico.cancelarReserva(nomeHotel, "555.555.555-55");

        // Reserva para o quarto 202 (ECONOMICO)
        Reserva reservaParaCancelar2 = new Reserva("666.666.666-66", "Fernanda Mota", 202,
                LocalDate.of(2025, 3, 10), LocalDate.of(2025, 3, 15), CategoriaQuarto.ECONOMICO);
        servico.cadastrarReserva(nomeHotel, reservaParaCancelar2);
        servico.cancelarReserva(nomeHotel, "666.666.666-66");

        System.out.println("[Dados de teste semeados com sucesso!]\n");
    }

}