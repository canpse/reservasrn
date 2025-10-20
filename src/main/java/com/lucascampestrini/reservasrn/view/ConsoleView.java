package com.lucascampestrini.reservasrn.view;

import java.util.Scanner;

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
}