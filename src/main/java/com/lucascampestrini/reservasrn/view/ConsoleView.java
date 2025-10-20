package com.lucascampestrini.reservasrn.view;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import com.lucascampestrini.reservasrn.model.domain.OcupacaoDiaria;
import com.lucascampestrini.reservasrn.model.domain.Quarto;
import com.lucascampestrini.reservasrn.model.domain.Reserva;
import com.lucascampestrini.reservasrn.model.enums.CategoriaQuarto;
import com.lucascampestrini.reservasrn.model.domain.Relatorio;
import java.util.Map.Entry;

/**
 * Responsável por toda a interação de entrada e saída com o usuário via
 * console.
 *
 * @author Lucas Campestrini
 * @version 1.0.0
 */
public class ConsoleView {

    // Um único Scanner para toda a aplicação, para evitar problemas de fluxo.
    private final Scanner scanner;

    private final DateTimeFormatter formatadorDeData = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public ConsoleView() {
        this.scanner = new Scanner(System.in);
    }

    public void exibirBoasVindas() {
        System.out.println("Bem-vindo ao Sistema de Gerenciamento de Reservas!");
    }

    public void exibirMensagemDeDespedida() {
        System.out.println("Saindo do sistema. Até logo!");
    }

    /**
     * Exibe o menu principal de opções para o usuário.
     */
    public void exibirMenuPrincipal() {
        System.out.println("\n===== SISTEMA DE RESERVAS DE HOTEL =====");
        System.out.println("1. Listar Quartos Disponíveis");
        System.out.println("2. Cadastrar Nova Reserva");
        System.out.println("3. Cancelar Reserva");
        System.out.println("4. Consultar Reserva por Cliente");
        System.out.println("5. Listar Todas as Reservas (por data de check-in)");
        System.out.println("6. Gerar Relatório Gerencial");
        System.out.println("0. Sair do Sistema");
        System.out.print("Escolha uma opção: ");
    }

    /**
     * Lê um número inteiro do console.
     * Inclui tratamento básico de erro para entradas não numéricas.
     * 
     * @return O número inteiro lido.
     */
    public int lerOpcao() {
        try {
            int opcao = Integer.parseInt(scanner.nextLine());
            return opcao;
        } catch (NumberFormatException e) {
            System.err.println("Entrada inválida. Por favor, digite um número.");
            return -1; // Retorna um valor inválido para que o controller possa tratar.
        }
    }

    public void exibirMensagem(String mensagem) {
        System.out.println(mensagem);
    }

    public void fecharScanner() {
        scanner.close();
    }

    /**
     * Guia o usuário para inserir todos os dados de uma nova reserva.
     * 
     * @return Um objeto Reserva preenchido com os dados do usuário.
     */
    public Reserva lerDadosNovaReserva() {
        System.out.println("\n--- CADASTRO DE NOVA RESERVA ---");
        String idCliente = lerString("Digite o CPF do cliente: ");
        String nomeCliente = lerString("Digite o nome do cliente: ");
        int numeroQuarto = lerInteiro("Digite o número do quarto: ");
        LocalDate dataCheckIn = lerData("Digite a data de Check-in (dd/mm/aaaa): ");
        LocalDate dataCheckOut = lerData("Digite a data de Check-out (dd/mm/aaaa): ");
        CategoriaQuarto categoria = lerCategoriaQuarto();

        return new Reserva(idCliente, nomeCliente, numeroQuarto, dataCheckIn, dataCheckOut, categoria);
    }

    public String lerString(String mensagem) {
        System.out.print(mensagem);
        return scanner.nextLine();
    }

    public int lerInteiro(String mensagem) {
        while (true) {
            try {
                System.out.print(mensagem);
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.err.println("Entrada inválida. Por favor, digite um número inteiro.");
            }
        }
    }

    public LocalDate lerData(String mensagem) {
        while (true) {
            try {
                System.out.print(mensagem);
                String dataTexto = scanner.nextLine();
                return LocalDate.parse(dataTexto, formatadorDeData);
            } catch (DateTimeParseException e) {
                System.err.println("Formato de data inválido. Use o formato dd/mm/aaaa.");
            }
        }
    }

    public CategoriaQuarto lerCategoriaQuarto() {
        while (true) {
            System.out.println("Escolha a categoria do quarto:");
            for (CategoriaQuarto cat : CategoriaQuarto.values()) {
                System.out.println(cat.ordinal() + 1 + ". " + cat.name());
            }
            System.out.print("Opção: ");
            try {
                int opcao = Integer.parseInt(scanner.nextLine());
                if (opcao > 0 && opcao <= CategoriaQuarto.values().length) {
                    return CategoriaQuarto.values()[opcao - 1];
                } else {
                    System.err.println("Opção de categoria inválida.");
                }
            } catch (NumberFormatException e) {
                System.err.println("Entrada inválida. Por favor, digite um número.");
            }
        }
    }

    /**
     * Exibe uma lista de quartos disponíveis para o usuário.
     * 
     * @param quartos A lista de quartos a ser exibida.
     */
    public void exibirQuartosDisponiveis(List<Quarto> quartos) {
        if (quartos == null || quartos.isEmpty()) {
            System.out.println("Nenhum quarto encontrado para os critérios informados.");
            return;
        }

        System.out.println("\n--- QUARTOS DISPONÍVEIS ---");
        System.out.println("---------------------------");
        for (Quarto quarto : quartos) {
            System.out.printf("Quarto Nº: %d | Categoria: %s\n", quarto.getNumero(), quarto.getCategoria());
        }
        System.out.println("---------------------------");
    }

    /**
     * Pede ao usuário o CPF do cliente para o cancelamento da reserva.
     * 
     * @return O CPF informado pelo usuário.
     */
    public String lerIdClienteParaCancelamento() {
        System.out.println("\n--- CANCELAMENTO DE RESERVA ---");
        return lerString("Digite o CPF do cliente da reserva a ser cancelada: ");
    }

    /**
     * Pede uma confirmação (S/N) ao usuário.
     * 
     * @param mensagem A pergunta a ser exibida.
     * @return true se o usuário digitar 'S' (ou 's'), false caso contrário.
     */
    public boolean lerConfirmacao(String mensagem) {
        String resposta = lerString(mensagem + " [S/N]: ").trim().toUpperCase();
        return resposta.equals("S");
    }

    public String lerIdClienteParaConsulta() {
        System.out.println("\n--- CONSULTAR RESERVA POR CLIENTE ---");
        return lerString("Digite o CPF do cliente: ");
    }

    /**
     * Exibe os detalhes formatados de um único objeto Reserva.
     * 
     * @param reserva A reserva a ser exibida.
     */
    public void exibirDetalhesReserva(Reserva reserva) {
        if (reserva == null) {
            exibirMensagem("Nenhuma reserva para exibir.");
            return;
        }
        System.out.println("-------------------------------------");
        System.out.println("Detalhes da Reserva:");
        System.out.println("  Cliente: " + reserva.getNomeCliente());
        System.out.println("  CPF: " + reserva.getIdCliente());
        System.out.println("  Quarto Nº: " + reserva.getNumeroQuarto());
        System.out.println("  Check-in: " + reserva.getDataCheckIn().format(formatadorDeData));
        System.out.println("  Check-out: " + reserva.getDataCheckOut().format(formatadorDeData));
        System.out.println("-------------------------------------");
    }

    /**
     * Exibe uma lista de reservas de forma formatada.
     * 
     * @param reservas A lista de reservas a ser exibida.
     * @param titulo   O título a ser exibido acima da lista.
     */
    public void exibirListaReservas(List<Reserva> reservas, String titulo) {
        System.out.println("\n--- " + titulo.toUpperCase() + " ---");
        if (reservas == null || reservas.isEmpty()) {
            System.out.println("Nenhuma reserva encontrada.");
            return;
        }

        for (Reserva reserva : reservas) {
            exibirDetalhesReserva(reserva);
        }
    }

    /**
     * Guia o usuário pelo fluxo inteligente de cadastro de reserva.
     */
    public void guiarFluxoDeCadastro() {
        System.out.println("\n--- CADASTRO DE NOVA RESERVA ---");

    }

    public void exibirMensagemErro(String mensagem) {
        System.err.println("ERRO: " + mensagem);
    }

    public void exibirMensagemSucesso(String mensagem) {
        System.out.println("SUCESSO: " + mensagem);
    }

    /**
     * Exibe os dados de um objeto Relatorio de forma formatada.
     * 
     * @param relatorio O objeto Relatorio a ser exibido.
     */
    public void exibirRelatorio(Relatorio relatorio) {
        System.out.println("\n--- RELATÓRIO GERENCIAL ---");
        System.out.println("---------------------------");

        System.out.printf("Taxa de Ocupação Média no Período: %.2f%%\n", relatorio.getTaxaOcupacaoMediaPercentual());
        System.out.println("Total de Cancelamentos (histórico geral): " + relatorio.getTotalCancelamentos());

        Entry<Integer, Long> maisReservado = relatorio.getQuartoMaisReservado();
        if (maisReservado != null) {
            System.out.println("Quarto Mais Reservado: Nº " + maisReservado.getKey() + " (" + maisReservado.getValue()
                    + " reservas)");
        } else {
            System.out.println("Quarto Mais Reservado: Nenhuma reserva encontrada no período.");
        }

        Entry<Integer, Long> menosReservado = relatorio.getQuartoMenosReservado();
        if (menosReservado != null) {
            System.out.println("Quarto Menos Reservado: Nº " + menosReservado.getKey() + " ("
                    + menosReservado.getValue() + " reservas)");
        } else {
            System.out.println("Quarto Menos Reservado: Nenhuma reserva encontrada no período.");
        }

        System.out.println("---------------------------\n");
    }

    public void exibirTaxasDeOcupacao(Map<LocalDate, Double> taxas) {
        System.out.println("--- Taxa de Ocupação para o Período da Reserva ---");

        // Define o limite para destacar visualmente
        final double LIMITE_ALERTA = 0.90;

        for (Entry<LocalDate, Double> entry : taxas.entrySet()) {
            LocalDate data = entry.getKey();
            Double taxa = entry.getValue();
            double taxaPercentual = taxa * 100;

            // Formata a saída e adiciona um ALERTA visual se a taxa for alta
            String alerta = (taxa >= LIMITE_ALERTA) ? " << ALERTA: OCUPAÇÃO ALTA!" : "";
            System.out.printf("  - Data: %s | Ocupação: %.0f%%%s\n",
                    data.format(formatadorDeData),
                    taxaPercentual,
                    alerta);
        }
        System.out.println("-------------------------------------------------");
    }

    public void exibirOcupacaoDiaria(Map<LocalDate, OcupacaoDiaria> ocupacao) {
        System.out.println("--- Ocupação para o Período da Reserva ---");

        final double LIMITE_ALERTA = 0.90;

        for (Entry<LocalDate, OcupacaoDiaria> entry : ocupacao.entrySet()) {
            LocalDate data = entry.getKey();
            OcupacaoDiaria dadosOcupacao = entry.getValue();

            String alerta = (dadosOcupacao.getTaxa() >= LIMITE_ALERTA) ? " << ALERTA: OCUPAÇÃO ALTA!" : "";

            System.out.printf("  - Data: %s | Ocupação: %d / %d quartos (%.0f%%)%s\n",
                    data.format(formatadorDeData),
                    dadosOcupacao.quartosOcupados(),
                    dadosOcupacao.totalQuartos(),
                    dadosOcupacao.getTaxa() * 100,
                    alerta);
        }
        System.out.println("------------------------------------------");
    }

}