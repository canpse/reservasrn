package com.lucascampestrini.reservasrn.model.service;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.lucascampestrini.reservasrn.model.domain.Reserva;
import com.lucascampestrini.reservasrn.model.enums.CategoriaQuarto;
import com.lucascampestrini.reservasrn.model.exception.HotelNaoEncontradoException;
import com.lucascampestrini.reservasrn.model.exception.QuartoNaoEncontradoException;
import com.lucascampestrini.reservasrn.model.exception.ReservaNaoEncontradaException;

import java.time.LocalDate;

/**
 * Testes unitários para a classe de serviço SistemaGerenciaHotel.
 *
 * @author Lucas Campestrini (com a ajuda de João Alberto)
 * @version 1.0.0
 */
class SistemaGerenciaHotelTest {

	private SistemaGerenciaHotel servico;
	private final String NOME_HOTEL_PADRAO = "Hotel Paradiso";

	// Datas e IDs padrão para facilitar a criação de reservas
	private final LocalDate CHECKIN_PADRAO = LocalDate.of(2025, 12, 20);
	private final LocalDate CHECKOUT_PADRAO = LocalDate.of(2025, 12, 25);
	private final String ID_CLIENTE_PADRAO = "123.456.789-00";
	private final int NUMERO_QUARTO_LUXO = 101;

	/**
	 * Configura um estado inicial limpo para cada teste.
	 */
	@BeforeEach
	void setUp() {
		servico = new SistemaGerenciaHotel();
		servico.adicionarHotel(NOME_HOTEL_PADRAO);
		servico.adicionarQuarto(NOME_HOTEL_PADRAO, NUMERO_QUARTO_LUXO, CategoriaQuarto.LUXO);
		servico.adicionarQuarto(NOME_HOTEL_PADRAO, 202, CategoriaQuarto.ECONOMICO);
	}

	/**
	 * Método auxiliar para criar uma reserva de teste padrão.
	 */
	private Reserva criarReservaPadrao() {
		return new Reserva(ID_CLIENTE_PADRAO, "Cliente Teste", NUMERO_QUARTO_LUXO,
				CHECKIN_PADRAO, CHECKOUT_PADRAO, CategoriaQuarto.LUXO);
	}

	// ========================================================================
	// TESTES PARA cadastrarReserva()
	// ========================================================================

	@Test
	@DisplayName("Deve cadastrar uma reserva com sucesso em um quarto disponível")
	void cadastrarReserva_CaminhoFeliz() {
		// Arrange
		Reserva novaReserva = criarReservaPadrao();

		// Act
		boolean sucesso = servico.cadastrarReserva(NOME_HOTEL_PADRAO, novaReserva);

		// Assert
		assertTrue(sucesso, "O cadastro deveria ter sido bem-sucedido.");
		// Verificação extra: consulta a reserva para garantir que ela foi inserida
		assertNotNull(servico.consultarReservaPorCliente(NOME_HOTEL_PADRAO, ID_CLIENTE_PADRAO));
	}

	@Test
	@DisplayName("Deve retornar false ao tentar cadastrar em um período com conflito")
	void cadastrarReserva_ComConflitoDeDatas() {
		// Arrange
		servico.cadastrarReserva(NOME_HOTEL_PADRAO, criarReservaPadrao()); // Reserva original
		Reserva reservaConflitante = new Reserva("987", "Outro Cliente", NUMERO_QUARTO_LUXO,
				CHECKIN_PADRAO.plusDays(1), // Data conflitante
				CHECKOUT_PADRAO.plusDays(1),
				CategoriaQuarto.LUXO);

		// Act
		boolean sucesso = servico.cadastrarReserva(NOME_HOTEL_PADRAO, reservaConflitante);

		// Assert
		assertFalse(sucesso, "O cadastro deveria falhar devido a conflito de datas.");
	}

	@Test
	@DisplayName("Deve lançar QuartoNaoEncontradoException para quarto inexistente")
	void cadastrarReserva_QuartoInexistente() {
		// Arrange
		Reserva reservaQuartoRuim = new Reserva("111", "Cliente Azarado", 999, // Quarto 999 não existe
				CHECKIN_PADRAO, CHECKOUT_PADRAO, CategoriaQuarto.LUXO);

		// Act & Assert
		assertThrows(QuartoNaoEncontradoException.class, () -> {
			servico.cadastrarReserva(NOME_HOTEL_PADRAO, reservaQuartoRuim);
		});
	}

	// ========================================================================
	// TESTES PARA cancelarReserva()
	// ========================================================================

	@Test
	@DisplayName("Deve cancelar uma reserva existente com sucesso")
	void cancelarReserva_CaminhoFeliz() {
		// Arrange
		servico.cadastrarReserva(NOME_HOTEL_PADRAO, criarReservaPadrao());
		// Garante que a reserva existe antes de cancelar
		assertNotNull(servico.consultarReservaPorCliente(NOME_HOTEL_PADRAO, ID_CLIENTE_PADRAO));

		// Act
		boolean sucesso = servico.cancelarReserva(NOME_HOTEL_PADRAO, ID_CLIENTE_PADRAO);

		// Assert
		assertTrue(sucesso, "O cancelamento deveria ter sido bem-sucedido.");
		// Verificação extra: consulta novamente para garantir que foi removida
		assertNull(servico.consultarReservaPorCliente(NOME_HOTEL_PADRAO, ID_CLIENTE_PADRAO));
		// Verificação de consistência: o quarto agora deve estar disponível para o
		// mesmo período
		assertTrue(servico.getHoteis().get(NOME_HOTEL_PADRAO).getQuartoPorNumero(NUMERO_QUARTO_LUXO)
				.isDisponivel(CHECKIN_PADRAO, CHECKOUT_PADRAO));
	}

	@Test
	@DisplayName("Deve lançar ReservaNaoEncontradaException ao cancelar reserva inexistente")
	void cancelarReserva_ReservaInexistente() {
		// Arrange
		String idClienteInexistente = "cliente.fantasma@email.com";

		// Act & Assert
		assertThrows(ReservaNaoEncontradaException.class, () -> {
			servico.cancelarReserva(NOME_HOTEL_PADRAO, idClienteInexistente);
		});
	}

	@Test
	@DisplayName("Deve lançar HotelNaoEncontradoException ao cancelar em hotel inexistente")
	void cancelarReserva_HotelInexistente() {
		// Arrange
		String nomeHotelFantasma = "Hotel que não existe";

		// Act & Assert
		assertThrows(HotelNaoEncontradoException.class, () -> {
			servico.cancelarReserva(nomeHotelFantasma, ID_CLIENTE_PADRAO);
		});
	}
}