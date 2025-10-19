package com.lucascampestrini.reservasrn.model.domain;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*; // Importação estática chave do Mockito
import com.lucascampestrini.reservasrn.util.datastructure.ArvoreRB;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

// Habilita a mágica do Mockito para esta classe de teste
@ExtendWith(MockitoExtension.class)
@DisplayName("Testes para a classe Relatorio")
class RelatorioTest {

	// Cria um objeto FALSO de Hotel. Nós vamos controlar o comportamento dele.
	@Mock
	private Hotel hotelMock;

	// A classe ArvoreRB também precisa ser mockada, pois o Hotel a utiliza
	@Mock
	private ArvoreRB<String, Reserva> reservasAtivasMock;

	@Mock
	private ArvoreRB<String, Reserva> historicoCancelamentosMock;

	private final LocalDate dataInicio = LocalDate.of(2025, 1, 1);
	private final LocalDate dataFim = LocalDate.of(2025, 1, 31);

	@BeforeEach
	void setUp() {
		// Configura o mock do Hotel para retornar os mocks das árvores quando seus
		// métodos forem chamados
		when(hotelMock.getReservasAtivasPorCliente()).thenReturn(reservasAtivasMock);
		when(hotelMock.getHistoricoCancelamentos()).thenReturn(historicoCancelamentosMock);
	}

	// Método auxiliar para criar reservas de teste
	private Reserva criarReserva(int numeroQuarto, LocalDate checkIn, LocalDate checkOut) {
		return new Reserva("id", "nome", numeroQuarto, checkIn, checkOut, null);
	}

	@Test
	@DisplayName("Deve calcular a taxa de ocupação corretamente")
	void testCalcularTaxaOcupacao() {
		// Arrange
		Reserva r1 = criarReserva(101, LocalDate.of(2025, 1, 5), LocalDate.of(2025, 1, 10)); // 5 dias
		Reserva r2 = criarReserva(102, LocalDate.of(2025, 1, 15), LocalDate.of(2025, 1, 25)); // 10 dias

		when(hotelMock.getNumeroTotalDeQuartos()).thenReturn(2);
		when(reservasAtivasMock.getValoresEmOrdem()).thenReturn(List.of(r1, r2));
		when(historicoCancelamentosMock.getValoresEmOrdem()).thenReturn(List.of());

		// Act
		Relatorio relatorio = new Relatorio(hotelMock, dataInicio, dataFim);

		// Assert
		// Total de dias no período: 30
		// Total de quartos: 2
		// Capacidade total: 30 * 2 = 60 "quartos-dia"
		// Ocupações: r1 (5 dias) + r2 (10 dias) = 15 "quartos-dia"
		// Taxa de ocupação: (15 / 60) * 100 = 25%
		assertEquals(25.0, relatorio.getTaxaOcupacaoMediaPercentual(), 0.01);
	}

	@Test
	@DisplayName("Deve contar o total de cancelamentos corretamente")
	void testCalcularTotalCancelamentos() {
		// Arrange
		when(reservasAtivasMock.getValoresEmOrdem()).thenReturn(List.of());
		when(historicoCancelamentosMock.getValoresEmOrdem())
				.thenReturn(List.of(criarReserva(1, null, null), criarReserva(2, null, null)));

		// Act
		Relatorio relatorio = new Relatorio(hotelMock, dataInicio, dataFim);

		// Assert
		assertEquals(2L, relatorio.getTotalCancelamentos());
	}

	@Test
	@DisplayName("Deve identificar o quarto mais e menos reservado")
	void testEncontrarQuartosExtremos() {
		// Arrange
		Reserva rAtiva101 = criarReserva(101, null, null); // Quarto 101: 2 reservas
		Reserva rAtiva102 = criarReserva(102, null, null); // Quarto 102: 1 reserva
		Reserva rCancelada101 = criarReserva(101, null, null);

		when(reservasAtivasMock.getValoresEmOrdem()).thenReturn(List.of(rAtiva101, rAtiva102));
		when(historicoCancelamentosMock.getValoresEmOrdem()).thenReturn(List.of(rCancelada101));

		// Act
		Relatorio relatorio = new Relatorio(hotelMock, dataInicio, dataFim);

		// Assert
		assertNotNull(relatorio.getQuartoMaisReservado());
		assertEquals(101, relatorio.getQuartoMaisReservado().getKey());
		assertEquals(2L, relatorio.getQuartoMaisReservado().getValue());

		assertNotNull(relatorio.getQuartoMenosReservado());
		assertEquals(102, relatorio.getQuartoMenosReservado().getKey());
		assertEquals(1L, relatorio.getQuartoMenosReservado().getValue());
	}
}