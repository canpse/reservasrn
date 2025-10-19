package com.lucascampestrini.reservasrn.model.domain; // Pode ficar no pacote domain

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;

public class Relatorio {

    private final double taxaOcupacaoMediaPercentual;
    private final long totalCancelamentos;
    private final Entry<Integer, Long> quartoMaisReservado;
    private final Entry<Integer, Long> quartoMenosReservado;

    /**
     * 
     * @param hotel      O hotel sobre o qual o relatório será gerado.
     * @param dataInicio A data de início do período do relatório.
     * @param dataFim    A data de fim do período do relatório.
     */
    public Relatorio(Hotel hotel, LocalDate dataInicio, LocalDate dataFim) {
        this.taxaOcupacaoMediaPercentual = calcularTaxaOcupacaoMedia(hotel, dataInicio, dataFim);
        this.totalCancelamentos = calcularTotalCancelamentos(hotel);

        Map<Integer, Long> contagemReservas = calcularContagemDeReservas(hotel);
        this.quartoMaisReservado = encontrarExtremo(contagemReservas, true);
        this.quartoMenosReservado = encontrarExtremo(contagemReservas, false);
    }

    private double calcularTaxaOcupacaoMedia(Hotel hotel, LocalDate dataInicio, LocalDate dataFim) {
        long diasNoPeriodo = ChronoUnit.DAYS.between(dataInicio, dataFim);
        if (diasNoPeriodo <= 0 || hotel.getNumeroTotalDeQuartos() == 0) {
            return 0.0;
        }

        long totalOcupacoesNoPeriodo = 0;
        for (LocalDate data = dataInicio; data.isBefore(dataFim); data = data.plusDays(1)) {
            totalOcupacoesNoPeriodo += contarQuartosOcupadosEmData(hotel, data);
        }

        double capacidadeTotal = hotel.getNumeroTotalDeQuartos() * diasNoPeriodo;
        return (totalOcupacoesNoPeriodo / capacidadeTotal) * 100;
    }

    private long contarQuartosOcupadosEmData(Hotel hotel, LocalDate data) {
        return hotel.getReservasAtivasPorCliente().getValoresEmOrdem().stream()
                .filter(reserva -> !data.isBefore(reserva.getDataCheckIn()) && data.isBefore(reserva.getDataCheckOut()))
                .count();
    }

    private long calcularTotalCancelamentos(Hotel hotel) {
        return hotel.getHistoricoCancelamentos().getValoresEmOrdem().size();
    }

    private Map<Integer, Long> calcularContagemDeReservas(Hotel hotel) {
        Map<Integer, Long> contagem = new HashMap<>();
        hotel.getReservasAtivasPorCliente().getValoresEmOrdem()
                .forEach(r -> contagem.merge(r.getNumeroQuarto(), 1L, Long::sum));
        hotel.getHistoricoCancelamentos().getValoresEmOrdem()
                .forEach(r -> contagem.merge(r.getNumeroQuarto(), 1L, Long::sum));
        return contagem;
    }

    private Entry<Integer, Long> encontrarExtremo(Map<Integer, Long> contagem, boolean buscarMaximo) {
        Optional<Entry<Integer, Long>> resultado;
        if (buscarMaximo) {
            resultado = contagem.entrySet().stream().max(Map.Entry.comparingByValue());
        } else {
            resultado = contagem.entrySet().stream().min(Map.Entry.comparingByValue());
        }
        return resultado.orElse(null);
    }

    public double getTaxaOcupacaoMediaPercentual() {
        return this.taxaOcupacaoMediaPercentual;
    }

    public long getTotalCancelamentos() {
        return this.totalCancelamentos;
    }

    public Entry<Integer, Long> getQuartoMaisReservado() {
        return this.quartoMaisReservado;
    }

    public Entry<Integer, Long> getQuartoMenosReservado() {
        return this.quartoMenosReservado;
    }

}