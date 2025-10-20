package com.lucascampestrini.reservasrn.controller;

import com.lucascampestrini.reservasrn.model.service.SistemaGerenciaHotel;
import com.lucascampestrini.reservasrn.view.ConsoleView;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import com.lucascampestrini.reservasrn.model.domain.OcupacaoDiaria;
import com.lucascampestrini.reservasrn.model.domain.Quarto;
import com.lucascampestrini.reservasrn.model.domain.Reserva;
import com.lucascampestrini.reservasrn.model.enums.CategoriaQuarto;
import com.lucascampestrini.reservasrn.model.exception.HotelNaoEncontradoException;
import com.lucascampestrini.reservasrn.model.exception.QuartoNaoEncontradoException;
import com.lucascampestrini.reservasrn.model.exception.ReservaNaoEncontradaException;
import com.lucascampestrini.reservasrn.model.domain.Relatorio;
import java.time.LocalDate;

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
                processarListagemQuartosDisponiveis();
                break;
            case 2:
                processarCadastroReserva();
                break;
            case 3:
                processarCancelamentoReserva();
                break;
            case 4:
                processarConsultaPorCliente();
                break;
            case 5:
                processarListagemReservasPorCheckin();
                break;
            case 6:
                processarRelatorioGerencial();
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

                view.exibirMensagem("\nCalculando impacto na ocupação do hotel...");
                Map<LocalDate, OcupacaoDiaria> ocupacao = servico.calcularOcupacaoPorPeriodo(
                        NOME_HOTEL_PADRAO,
                        novaReserva.getDataCheckIn(),
                        novaReserva.getDataCheckOut());
                view.exibirOcupacaoDiaria(ocupacao);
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

    /**
     * Orquestra o fluxo de cancelamento de uma reserva.
     */
    private void processarCancelamentoReserva() {
        try {
            // 1. Pede o identificador da reserva (CPF) para a View
            String idCliente = view.lerIdClienteParaCancelamento();

            // 1.1 (Melhoria de UX): Consulta a reserva primeiro para mostrar ao usuário o
            // que ele está cancelando.
            Reserva reservaParaCancelar = servico.consultarReservaPorCliente(NOME_HOTEL_PADRAO, idCliente);

            // A exceção de 'reserva não encontrada' será pega pelo bloco catch, então aqui
            // só precisamos continuar.

            view.exibirMensagem("\nReserva encontrada:");
            // Precisaremos de um método na View para exibir os detalhes de uma reserva!
            view.exibirDetalhesReserva(reservaParaCancelar);

            // 2. Pede confirmação
            boolean confirmado = view.lerConfirmacao("Tem certeza que deseja cancelar esta reserva?");

            if (confirmado) {
                // 3. Chama a lógica de negócio no Serviço
                boolean sucesso = servico.cancelarReserva(NOME_HOTEL_PADRAO, idCliente);

                // 4. Exibe o resultado final
                if (sucesso) {
                    view.exibirMensagemSucesso("Reserva cancelada com sucesso.");
                } else {
                    // Este 'else' é teoricamente inalcançável por causa das exceções, mas é uma boa
                    // prática.
                    view.exibirMensagemErro("Não foi possível cancelar a reserva.");
                }
            } else {
                view.exibirMensagem("Operação de cancelamento abortada pelo usuário.");
            }

        } catch (ReservaNaoEncontradaException e) {
            view.exibirMensagemErro("Nenhuma reserva ativa encontrada para o CPF informado.");
        } catch (Exception e) {
            view.exibirMensagemErro("Ocorreu um erro inesperado durante o cancelamento.");
            e.printStackTrace();
        }
    }

    private void processarConsultaPorCliente() {
        try {
            String idCliente = view.lerIdClienteParaConsulta();
            Reserva reserva = servico.consultarReservaPorCliente(NOME_HOTEL_PADRAO, idCliente);

            if (reserva != null) {
                view.exibirDetalhesReserva(reserva);
            } else {
                view.exibirMensagem("Nenhuma reserva ativa encontrada para o CPF informado.");
            }

        } catch (Exception e) {
            view.exibirMensagemErro("Ocorreu um erro inesperado durante a consulta.");
            e.printStackTrace();
        }
    }

    private void processarListagemQuartosDisponiveis() {
        try {
            System.out.println("\n--- LISTAR QUARTOS DISPONÍVEIS ---");
            LocalDate dataCheckIn = view.lerData("Digite a data de Check-in (dd/mm/aaaa): ");
            LocalDate dataCheckOut = view.lerData("Digite a data de Check-out (dd/mm/aaaa): ");

            // Pergunta se o usuário quer filtrar por categoria
            String respostaFiltro = view.lerString("Deseja filtrar por categoria? [S/N]: ").toUpperCase();
            CategoriaQuarto categoria = null;
            if (respostaFiltro.equals("S")) {
                categoria = view.lerCategoriaQuarto();
            }

            List<Quarto> quartos = servico.listarQuartosDisponiveis(NOME_HOTEL_PADRAO, dataCheckIn, dataCheckOut,
                    categoria);
            view.exibirQuartosDisponiveis(quartos);

        } catch (Exception e) {
            view.exibirMensagemErro("Ocorreu um erro inesperado durante a listagem.");
            e.printStackTrace();
        }
    }

    private void processarListagemReservasPorCheckin() {
        try {
            List<Reserva> reservas = servico.listarReservasPorCheckIn(NOME_HOTEL_PADRAO);
            view.exibirListaReservas(reservas, "TODAS AS RESERVAS ATIVAS (ORDENADAS POR CHECK-IN)");
        } catch (Exception e) {
            view.exibirMensagemErro("Ocorreu um erro inesperado durante a listagem.");
            e.printStackTrace();
        }
    }

    /**
     * Orquestra o fluxo de geração e exibição do relatório gerencial.
     */
    private void processarRelatorioGerencial() {
        try {
            System.out.println("\n--- GERAR RELATÓRIO GERENCIAL ---");
            LocalDate dataInicio = view.lerData("Digite a data de início do período (dd/mm/aaaa): ");
            LocalDate dataFim = view.lerData("Digite a data de fim do período (dd/mm/aaaa): ");

            // Validação simples de datas
            if (dataFim.isBefore(dataInicio)) {
                view.exibirMensagemErro("A data de fim não pode ser anterior à data de início.");
                return;
            }

            // Chama o serviço para obter o objeto Relatorio
            Relatorio relatorio = servico.gerarRelatorioOcupacao(NOME_HOTEL_PADRAO, dataInicio, dataFim);

            // Passa o objeto para a View exibir
            view.exibirRelatorio(relatorio);

        } catch (Exception e) {
            view.exibirMensagemErro("Ocorreu um erro inesperado ao gerar o relatório.");
            e.printStackTrace();
        }
    }

}