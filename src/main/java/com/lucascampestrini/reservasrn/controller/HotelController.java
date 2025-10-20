package com.lucascampestrini.reservasrn.controller;

import com.lucascampestrini.reservasrn.model.service.SistemaGerenciaHotel;
import com.lucascampestrini.reservasrn.view.ConsoleView;

import java.time.LocalDate;
import java.util.List;

import com.lucascampestrini.reservasrn.model.domain.Quarto;
import com.lucascampestrini.reservasrn.model.domain.Reserva;
import com.lucascampestrini.reservasrn.model.enums.CategoriaQuarto;
import com.lucascampestrini.reservasrn.model.exception.HotelNaoEncontradoException;
import com.lucascampestrini.reservasrn.model.exception.QuartoNaoEncontradoException;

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
    private final String NOME_HOTEL_PADRAO = "Hotel Paradiso RB";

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
                processarCadastroReserva();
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

    /**
     * Orquestra o fluxo interativo e inteligente de cadastro de uma nova reserva.
     */
    private void processarCadastroReserva() {
        view.guiarFluxoDeCadastro();

        try {
            LocalDate dataCheckIn = view.lerData("Digite a data de Check-in (dd/mm/aaaa): ");
            LocalDate dataCheckOut = view.lerData("Digite a data de Check-out (dd/mm/aaaa): ");
            CategoriaQuarto categoria = view.lerCategoriaQuarto();

            List<Quarto> quartosDisponiveis = servico.listarQuartosDisponiveis(NOME_HOTEL_PADRAO, dataCheckIn,
                    dataCheckOut, categoria);

            view.exibirQuartosDisponiveis(quartosDisponiveis);

            if (quartosDisponiveis.isEmpty()) {
                view.exibirMensagem("Tente um período ou categoria diferente.");
                return; // Volta para o menu principal
            }

            int numeroQuartoEscolhido = view.lerInteiro("Digite o número do quarto desejado: ");
            String idCliente = view.lerString("Digite o CPF do cliente: ");
            String nomeCliente = view.lerString("Digite o nome do cliente: ");

            Reserva novaReserva = new Reserva(idCliente, nomeCliente, numeroQuartoEscolhido, dataCheckIn, dataCheckOut,
                    categoria);

            boolean sucesso = servico.cadastrarReserva(NOME_HOTEL_PADRAO, novaReserva);

            if (sucesso) {
                view.exibirMensagemSucesso(
                        "Reserva confirmada com sucesso para o quarto " + numeroQuartoEscolhido + "!");
            } else {
                view.exibirMensagemErro(
                        "Não foi possível confirmar a reserva. O quarto pode ter sido ocupado. Por favor, tente novamente.");
            }

        } catch (HotelNaoEncontradoException | QuartoNaoEncontradoException e) {
            view.exibirMensagemErro("Erro de sistema: " + e.getMessage());
        } catch (Exception e) {
            view.exibirMensagemErro("Ocorreu um erro inesperado. Por favor, tente novamente.");
            e.printStackTrace();
        }
    }
}