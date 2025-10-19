package com.lucascampestrini.reservasrn.model.service;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.lucascampestrini.reservasrn.model.domain.Quarto;
import com.lucascampestrini.reservasrn.model.domain.Reserva;
import com.lucascampestrini.reservasrn.model.enums.CategoriaQuarto;
import com.lucascampestrini.reservasrn.model.exception.HotelNaoEncontradoException;
import com.lucascampestrini.reservasrn.model.exception.QuartoNaoEncontradoException;
import com.lucascampestrini.reservasrn.model.exception.ReservaNaoEncontradaException;

import java.time.LocalDate;
import java.util.List;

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

	private final LocalDate DATA_INICIO_OCUPADO = LocalDate.of(2025, 12, 10);
	private final LocalDate DATA_FIM_OCUPADO = LocalDate.of(2025, 12, 20);

	private final int NUMERO_QUARTO_ECONOMICO_OCUPADO = 202;
	private final int NUMERO_QUARTO_ECONOMICO_LIVRE = 203;

	/**
	 * Configura um estado inicial limpo para cada teste.
	 */
	@BeforeEach
	void setUp() {
		servico = new SistemaGerenciaHotel();
		servico.adicionarHotel(NOME_HOTEL_PADRAO);
		servico.adicionarQuarto(NOME_HOTEL_PADRAO, NUMERO_QUARTO_LUXO, CategoriaQuarto.LUXO);
		servico.adicionarQuarto(NOME_HOTEL_PADRAO, NUMERO_QUARTO_ECONOMICO_OCUPADO, CategoriaQuarto.ECONOMICO);
		servico.adicionarQuarto(NOME_HOTEL_PADRAO, NUMERO_QUARTO_ECONOMICO_LIVRE, CategoriaQuarto.ECONOMICO);

		Reserva reservaExistente = new Reserva("cliente.antigo", "Cliente Ocupado", NUMERO_QUARTO_ECONOMICO_OCUPADO,
				DATA_INICIO_OCUPADO, DATA_FIM_OCUPADO, CategoriaQuarto.ECONOMICO);
		servico.cadastrarReserva(NOME_HOTEL_PADRAO, reservaExistente);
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

	// ========================================================================
	// TESTES PARA listarQuartosDisponiveis()
	// ========================================================================

	@Test
	@DisplayName("Deve listar apenas quartos de LUXO disponíveis no período livre")
	void listarQuartosDisponiveis_FiltroPorCategoriaComSucesso() {
		// Arrange
		LocalDate dataLivreInicio = LocalDate.of(2025, 11, 11);
		LocalDate dataLivreFim = LocalDate.of(2025, 11, 15);

		// Act
		List<Quarto> disponiveis = servico.listarQuartosDisponiveis(NOME_HOTEL_PADRAO, dataLivreInicio, dataLivreFim,
				CategoriaQuarto.LUXO);

		// Assert
		assertNotNull(disponiveis);
		assertEquals(1, disponiveis.size(), "Deveria encontrar exatamente 1 quarto de luxo disponível.");
		assertEquals(NUMERO_QUARTO_LUXO, disponiveis.get(0).getNumero());
	}

	@Test
	@DisplayName("Deve listar TODOS os quartos disponíveis quando a categoria é null")
	void listarQuartosDisponiveis_ComCategoriaNull() {
		// Arrange
		LocalDate dataLivreInicio = LocalDate.of(2025, 12, 11);
		LocalDate dataLivreFim = LocalDate.of(2025, 12, 15);

		// Act
		List<Quarto> disponiveis = servico.listarQuartosDisponiveis(NOME_HOTEL_PADRAO, dataLivreInicio, dataLivreFim,
				null);

		// Assert
		assertNotNull(disponiveis);
		// Esperamos encontrar o de LUXO e o ECONOMICO_LIVRE. O ECONOMICO_OCUPADO não
		// deve aparecer.
		assertEquals(2, disponiveis.size(), "Deveria encontrar todos os 2 quartos disponíveis (1 Luxo, 1 Econômico).");
	}

	@Test
	@DisplayName("Deve retornar uma lista vazia se a categoria solicitada está ocupada")
	void listarQuartosDisponiveis_CategoriaOcupada() {
		// Arrange: O quarto 202 (Econômico) está ocupado de 10/11 a 20/11.
		// O quarto 203 (Econômico) está livre.

		// Act: Procurando por quartos ECONÔMICOS em um período que conflita com a
		// reserva do 202.
		List<Quarto> disponiveis = servico.listarQuartosDisponiveis(NOME_HOTEL_PADRAO,
				DATA_INICIO_OCUPADO.plusDays(1),
				DATA_FIM_OCUPADO.minusDays(1),
				CategoriaQuarto.ECONOMICO);

		// Assert
		assertNotNull(disponiveis);
		// Deveria encontrar apenas o quarto 203, pois o 202 está ocupado.
		assertEquals(1, disponiveis.size(), "Deveria encontrar apenas o quarto econômico livre.");
		assertEquals(NUMERO_QUARTO_ECONOMICO_LIVRE, disponiveis.get(0).getNumero());
	}

	@Test
	@DisplayName("Deve retornar uma lista vazia se todos os quartos da categoria estão ocupados")
	void listarQuartosDisponiveis_TodaCategoriaOcupada() {
		// Arrange: Adiciona uma reserva também no quarto de luxo.
		Reserva reservaLuxo = new Reserva("cliente.luxo", "Cliente Rico", NUMERO_QUARTO_LUXO,
				DATA_INICIO_OCUPADO, DATA_FIM_OCUPADO, CategoriaQuarto.LUXO);
		servico.cadastrarReserva(NOME_HOTEL_PADRAO, reservaLuxo);

		// Act: Procura por quartos de LUXO no período agora ocupado.
		List<Quarto> disponiveis = servico.listarQuartosDisponiveis(NOME_HOTEL_PADRAO, DATA_INICIO_OCUPADO,
				DATA_FIM_OCUPADO, CategoriaQuarto.LUXO);

		// Assert
		assertNotNull(disponiveis);
		assertTrue(disponiveis.isEmpty(), "A lista deveria estar vazia, pois o único quarto de luxo está ocupado.");
	}

	@Test
	@DisplayName("Deve lançar HotelNaoEncontradoException para hotel inexistente")
	void listarQuartosDisponiveis_HotelInexistente() {
		// Arrange
		String nomeHotelFantasma = "Hotel que não existe";

		// Act & Assert
		assertThrows(HotelNaoEncontradoException.class, () -> {
			servico.listarQuartosDisponiveis(nomeHotelFantasma, LocalDate.now(), LocalDate.now().plusDays(1), null);
		});
	}

	// ========================================================================
	// TESTES PARA listarReservasPorCheckIn()
	// ========================================================================

	@Test
	@DisplayName("Deve listar as reservas ordenadas por data de check-in, não por ordem de inserção")
	void listarReservasPorCheckIn_OrdenacaoCorreta() {
		// Arrange: Cadastra 3 reservas com datas de check-in fora de ordem

		// Reserva 2: A do meio
		Reserva reservaMeio = new Reserva("cliente2", "Meio", 101,
				LocalDate.of(2025, 11, 15), LocalDate.of(2025, 11, 20), CategoriaQuarto.LUXO);
		servico.cadastrarReserva(NOME_HOTEL_PADRAO, reservaMeio);

		// Reserva 3: A última
		Reserva reservaUltima = new Reserva("cliente3", "Ultimo", 202,
				LocalDate.of(2025, 12, 1), LocalDate.of(2025, 12, 5), CategoriaQuarto.ECONOMICO);
		servico.cadastrarReserva(NOME_HOTEL_PADRAO, reservaUltima);

		// Reserva 1: A primeira
		Reserva reservaPrimeira = new Reserva("cliente1", "Primeiro", 203,
				LocalDate.of(2025, 10, 10), LocalDate.of(2025, 10, 15), CategoriaQuarto.ECONOMICO);
		servico.cadastrarReserva(NOME_HOTEL_PADRAO, reservaPrimeira);

		// Act
		List<Reserva> resultado = servico.listarReservasPorCheckIn(NOME_HOTEL_PADRAO);

		// Assert
		assertNotNull(resultado);
		assertEquals(4, resultado.size(), "A lista deve conter todas as 4 reservas cadastradas.");

		// A verificação mais importante: a ordem das datas de check-in
		assertEquals(LocalDate.of(2025, 10, 10), resultado.get(0).getDataCheckIn(),
				"A primeira reserva da lista deve ser a mais antiga.");
		assertEquals(LocalDate.of(2025, 11, 15), resultado.get(1).getDataCheckIn(),
				"A segunda reserva da lista deve ser a do meio.");
		assertEquals(LocalDate.of(2025, 12, 1), resultado.get(2).getDataCheckIn(),
				"A última reserva da lista deve ser a mais recente.");

		// Verificação extra da identidade do cliente para garantir que a reserva
		// inteira está correta
		assertEquals("cliente1", resultado.get(0).getIdCliente());
		assertEquals("cliente2", resultado.get(1).getIdCliente());
		assertEquals("cliente3", resultado.get(2).getIdCliente());
	}

	@Test
	@DisplayName("Deve retornar uma lista vazia para um hotel sem reservas")
	void listarReservasPorCheckIn_HotelSemReservas() {
		// Arrange: Nosso @BeforeEach cria um hotel com quartos e com uma reserva vou
		// cancelala
		servico.cancelarReserva(NOME_HOTEL_PADRAO, "cliente.antigo");
		// Act
		List<Reserva> resultado = servico.listarReservasPorCheckIn(NOME_HOTEL_PADRAO);

		// Assert
		assertNotNull(resultado);
		assertTrue(resultado.isEmpty(),
				"A lista de reservas deve estar vazia para um hotel sem nenhuma reserva ativa.");
	}

	@Test
	@DisplayName("Deve lançar HotelNaoEncontradoException para hotel inexistente")
	void listarReservasPorCheckIn_HotelInexistente() {
		// Arrange
		String nomeHotelFantasma = "Hotel que não existe";

		// Act & Assert
		assertThrows(HotelNaoEncontradoException.class, () -> {
			servico.listarReservasPorCheckIn(nomeHotelFantasma);
		});
	}

}