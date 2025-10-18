package com.lucascampestrini.reservasrn.model.domain;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.lucascampestrini.reservasrn.model.enums.CategoriaQuarto;
import com.lucascampestrini.reservasrn.util.datastructure.ArvoreRB;

/**
 * Testes unitários para a classe Quarto, com foco no método isDisponivel.
 *
 * @author Lucas Campestrini (com a ajuda de João Alberto)
 * @version 1.0.0
 */
class QuartoTest {

	private Quarto quarto;
	private ArvoreRB<LocalDate, Reserva> agenda;

	// Datas base para a maioria dos testes
	private final LocalDate checkInBase = LocalDate.of(2025, 10, 10);
	private final LocalDate checkOutBase = LocalDate.of(2025, 10, 20);

	/**
	 * Configura um ambiente limpo antes de cada teste.
	 */
	@BeforeEach
	void setUp() {
		this.agenda = new ArvoreRB<>();
		this.quarto = new Quarto(101, CategoriaQuarto.LUXO, this.agenda);
	}

	/**
	 * Método auxiliar para criar reservas de teste rapidamente.
	 */
	private Reserva criarReserva(LocalDate checkIn, LocalDate checkOut) {
		return new Reserva("123", "Cliente Teste", 101, checkIn, checkOut, CategoriaQuarto.LUXO);
	}

	@Test
	@DisplayName("Deve estar disponível quando a agenda de reservas está vazia")
	void givenAgendaVazia_whenVerificarDisponibilidade_thenDeveEstarDisponivel() {
		assertTrue(quarto.isDisponivel(checkInBase, checkOutBase),
				"Quarto com agenda vazia deve estar sempre disponível.");
	}

	@Test
	@DisplayName("Deve estar disponível para um período totalmente ANTES de uma reserva existente")
	void testDisponibilidadeAntes() {
		quarto.adicionarReservaNaAgenda(criarReserva(checkInBase, checkOutBase)); // Reserva: 10/10 a 20/10

		LocalDate novoCheckIn = LocalDate.of(2025, 10, 1);
		LocalDate novoCheckOut = LocalDate.of(2025, 10, 5);

		assertTrue(quarto.isDisponivel(novoCheckIn, novoCheckOut));
	}

	@Test
	@DisplayName("Deve estar disponível para um período totalmente DEPOIS de uma reserva existente")
	void testDisponibilidadeDepois() {
		quarto.adicionarReservaNaAgenda(criarReserva(checkInBase, checkOutBase)); // Reserva: 10/10 a 20/10

		LocalDate novoCheckIn = LocalDate.of(2025, 10, 25);
		LocalDate novoCheckOut = LocalDate.of(2025, 10, 30);

		assertTrue(quarto.isDisponivel(novoCheckIn, novoCheckOut));
	}

	@Test
	@DisplayName("Deve estar disponível quando os períodos apenas se 'tocam' nas bordas")
	void testDisponibilidadeNasBordas() {
		quarto.adicionarReservaNaAgenda(criarReserva(checkInBase, checkOutBase)); // Reserva: 10/10 a 20/10

		// Nova reserva termina exatamente quando a existente começa
		assertTrue(quarto.isDisponivel(LocalDate.of(2025, 10, 5), LocalDate.of(2025, 10, 10)));

		// Nova reserva começa exatamente quando a existente termina
		assertTrue(quarto.isDisponivel(LocalDate.of(2025, 10, 20), LocalDate.of(2025, 10, 25)));
	}

	@Test
	@DisplayName("NÃO deve estar disponível quando o novo período está totalmente DENTRO de uma reserva existente")
	void testConflitoTotalmenteDentro() {
		quarto.adicionarReservaNaAgenda(criarReserva(checkInBase, checkOutBase)); // Reserva: 10/10 a 20/10

		LocalDate novoCheckIn = LocalDate.of(2025, 10, 12);
		LocalDate novoCheckOut = LocalDate.of(2025, 10, 15);

		assertFalse(quarto.isDisponivel(novoCheckIn, novoCheckOut));
	}

	@Test
	@DisplayName("NÃO deve estar disponível quando o novo período ENVELOPA uma reserva existente")
	void testConflitoEnvelopando() {
		quarto.adicionarReservaNaAgenda(criarReserva(checkInBase, checkOutBase)); // Reserva: 10/10 a 20/10

		LocalDate novoCheckIn = LocalDate.of(2025, 10, 5);
		LocalDate novoCheckOut = LocalDate.of(2025, 10, 25);

		assertFalse(quarto.isDisponivel(novoCheckIn, novoCheckOut));
	}

	@Test
	@DisplayName("NÃO deve estar disponível quando o novo período SOBREPÕE o início de uma reserva existente")
	void testConflitoSobrepoeInicio() {
		quarto.adicionarReservaNaAgenda(criarReserva(checkInBase, checkOutBase)); // Reserva: 10/10 a 20/10

		LocalDate novoCheckIn = LocalDate.of(2025, 10, 8);
		LocalDate novoCheckOut = LocalDate.of(2025, 10, 12);

		assertFalse(quarto.isDisponivel(novoCheckIn, novoCheckOut));
	}

	@Test
	@DisplayName("NÃO deve estar disponível quando o novo período SOBREPÕE o fim de uma reserva existente")
	void testConflitoSobrepoeFim() {
		quarto.adicionarReservaNaAgenda(criarReserva(checkInBase, checkOutBase)); // Reserva: 10/10 a 20/10

		LocalDate novoCheckIn = LocalDate.of(2025, 10, 18);
		LocalDate novoCheckOut = LocalDate.of(2025, 10, 22);

		assertFalse(quarto.isDisponivel(novoCheckIn, novoCheckOut));
	}

	@Test
	@DisplayName("Deve estar disponível no espaço entre duas reservas existentes")
	void testDisponibilidadeEntreDuasReservas() {
		// Reserva 1: 10/10 a 15/10
		quarto.adicionarReservaNaAgenda(criarReserva(LocalDate.of(2025, 10, 10), LocalDate.of(2025, 10, 15)));
		// Reserva 2: 20/10 a 25/10
		quarto.adicionarReservaNaAgenda(criarReserva(LocalDate.of(2025, 10, 20), LocalDate.of(2025, 10, 25)));

		// Tentando reservar no espaço livre entre as duas
		assertTrue(quarto.isDisponivel(LocalDate.of(2025, 10, 15), LocalDate.of(2025, 10, 20)));
	}
}