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

    public void iniciar() {
        view.exibirBoasVindas();
        int opcao;
        do {
            view.exibirMenuPrincipal();
            opcao = view.lerOpcao();

            processarOpcao(opcao);

        } while (opcao != 0);

        view.exibirMensagemDeDespedida();
        view.fecharScanner(); // Boa prática: fechar o scanner ao final.
    }

    /**
     * Direciona a opção do usuário para o método de processamento correspondente.
     * 
     * @param opcao A opção escolhida pelo usuário.
     */
    private void processarOpcao(int opcao) {
        switch (opcao) {
            case 1:
                view.exibirMensagem("\n[Funcionalidade 'Listar Quartos Disponíveis' a ser implementada]");
                // Futuramente chamará: processarListagemQuartosDisponiveis();
                break;
            case 2:
                view.exibirMensagem("\n[Funcionalidade 'Cadastrar Nova Reserva' a ser implementada]");
                // Futuramente chamará: processarCadastroReserva();
                break;
            case 3:
                view.exibirMensagem("\n[Funcionalidade 'Cancelar Reserva' a ser implementada]");
                // Futuramente chamará: processarCancelamentoReserva();
                break;
            case 4:
                view.exibirMensagem("\n[Funcionalidade 'Consultar Reserva' a ser implementada]");
                // Futuramente chamará: processarConsultaPorCliente();
                break;
            case 5:
                view.exibirMensagem("\n[Funcionalidade 'Listar Todas as Reservas' a ser implementada]");
                // Futuramente chamará: processarListagemReservasPorCheckin();
                break;
            case 6:
                view.exibirMensagem("\n[Funcionalidade 'Gerar Relatório' a ser implementada]");
                // Futuramente chamará: processarRelatorioGerencial();
                break;
            case 0:
                // O loop 'do-while' cuidará da saída.
                break;
            default:
                view.exibirMensagem("\nOpção inválida. Por favor, tente novamente.");
                break;
        }
    }

}