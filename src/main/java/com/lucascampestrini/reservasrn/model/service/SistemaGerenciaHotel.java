/*
 * MIT License
 *
 * Copyright (c) 2025 Lucas Campestrini
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package com.lucascampestrini.reservasrn.model.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import com.lucascampestrini.reservasrn.model.domain.Hotel;
import com.lucascampestrini.reservasrn.model.domain.OcupacaoDiaria;
import com.lucascampestrini.reservasrn.model.domain.Quarto;
import com.lucascampestrini.reservasrn.model.domain.Relatorio;
import com.lucascampestrini.reservasrn.model.domain.Reserva;
import com.lucascampestrini.reservasrn.model.enums.CategoriaQuarto;
import com.lucascampestrini.reservasrn.model.exception.HotelNaoEncontradoException;
import com.lucascampestrini.reservasrn.model.exception.QuartoNaoEncontradoException;
import com.lucascampestrini.reservasrn.model.exception.ReservaNaoEncontradaException;
import com.lucascampestrini.reservasrn.util.datastructure.ArvoreRB;

/**
 * Serviço para gerenciar hotéis, incluindo reservas, cancelamentos e
 * relatórios.
 *
 * @author Lucas Campestrini
 * @version 0.3.0
 */
public class SistemaGerenciaHotel {

    private Map<String, Hotel> hoteis;
    private static final double LIMITE_ALERTA_OCUPACAO = 0.90; // 90%

    public SistemaGerenciaHotel() {
        this.hoteis = new HashMap<>();
    }

    /**
     * Adiciona um novo hotel à rede.
     * 
     * @param nomeHotel O nome do novo hotel.
     */
    public void adicionarHotel(String nomeHotel) {
        if (!hoteis.containsKey(nomeHotel)) {
            hoteis.put(nomeHotel, new Hotel(nomeHotel));
        }
    }

    /**
     * Obtém uma cópia dos hotéis gerenciados pelo sistema.
     * para testes unitarios
     * 
     * @return
     */
    public HashMap<String, Hotel> getHoteis() {
        return new HashMap<>(hoteis);
    }

    /**
     * Adiciona um novo quarto a um hotel existente.
     * 
     * @param nomeHotel    O nome do hotel.
     * @param numeroQuarto O número do novo quarto.
     * @param categoria    A categoria do novo quarto.
     * @throws HotelNaoEncontradoException se o hotel não existir.
     */
    public void adicionarQuarto(String nomeHotel, int numeroQuarto, CategoriaQuarto categoria) {
        Hotel hotel = hoteis.get(nomeHotel);
        if (hotel == null) {
            throw new HotelNaoEncontradoException(nomeHotel);
        }
        Quarto novoQuarto = new Quarto(numeroQuarto, categoria);
        hotel.adicionarQuarto(novoQuarto);
    }

    /**
     * Tenta cadastrar uma nova reserva em um hotel específico.
     * 
     * @param nomeHotel
     * @param novaReserva
     * @return {@code true} se a reserva foi cadastrada com sucesso,
     *         {@code false} se o quarto não estava disponivel(conflito de datas)
     */
    public boolean cadastrarReserva(String nomeHotel, Reserva novaReserva)
            throws HotelNaoEncontradoException, QuartoNaoEncontradoException {
        Hotel hotel = hoteis.get(nomeHotel);
        if (hotel == null) {
            throw new HotelNaoEncontradoException(nomeHotel);
        }

        Quarto quarto = hoteis.get(nomeHotel).getQuartos().get(novaReserva.getNumeroQuarto());
        if (quarto == null) {
            throw new QuartoNaoEncontradoException(String.valueOf(novaReserva.getNumeroQuarto()));
        }

        if (!quarto.isDisponivel(novaReserva.getDataCheckIn(), novaReserva.getDataCheckOut())) {
            return false;
        }

        quarto.adicionarReservaNaAgenda(novaReserva);
        hotel.getReservasAtivasPorCliente().inserir(novaReserva.getIdCliente(), novaReserva);
        return true;
    }

    /**
     * Calcula os dados de ocupação diária para um determinado período.
     * 
     * @return Um Map onde a chave é a data e o valor é um objeto OcupacaoDiaria.
     */
    public Map<LocalDate, OcupacaoDiaria> calcularOcupacaoPorPeriodo(String nomeHotel, LocalDate dataInicio,
            LocalDate dataFim) {
        Hotel hotel = hoteis.get(nomeHotel);
        if (hotel == null) {
            throw new HotelNaoEncontradoException(nomeHotel);
        }

        Map<LocalDate, OcupacaoDiaria> ocupacaoDiaria = new LinkedHashMap<>();
        int totalQuartos = hotel.getNumeroTotalDeQuartos();

        if (totalQuartos == 0) {
            return ocupacaoDiaria;
        }

        for (LocalDate data = dataInicio; data.isBefore(dataFim); data = data.plusDays(1)) {
            long ocupados = getQuartosOcupadosEmData(hotel, data);
            ocupacaoDiaria.put(data, new OcupacaoDiaria(ocupados, totalQuartos));
        }

        return ocupacaoDiaria;
    }

    public boolean cancelarReserva(String nomeHotel, String idCliente) throws HotelNaoEncontradoException,
            ReservaNaoEncontradaException, QuartoNaoEncontradoException {
        Hotel hotel = hoteis.get(nomeHotel);
        if (hotel == null) {
            throw new HotelNaoEncontradoException(nomeHotel);
        }
        Reserva reservaCanceladaCliente = hotel
                .getReservasAtivasPorCliente()
                .remover(idCliente);
        if (reservaCanceladaCliente == null) {
            throw new ReservaNaoEncontradaException(idCliente);
        }
        Quarto quarto = hotel.getQuartoPorNumero(reservaCanceladaCliente.getNumeroQuarto());
        if (quarto == null) {
            hotel.getReservasAtivasPorCliente().inserir(idCliente, reservaCanceladaCliente);
            throw new QuartoNaoEncontradoException(String.valueOf(reservaCanceladaCliente.getNumeroQuarto()));
        }
        Reserva reservaCanceladaQuarto = quarto.getAgendaReservas().remover(reservaCanceladaCliente.getDataCheckIn());
        if (reservaCanceladaQuarto != null) {
            hotel.getHistoricoCancelamentos().inserir(idCliente, reservaCanceladaCliente);
            return true;
        } else {
            hotel.getReservasAtivasPorCliente().inserir(idCliente, reservaCanceladaCliente);
            throw new IllegalStateException("Falha ao cancelar a reserva no quarto. Operarçao revertida");
        }
    }

    public Reserva consultarReservaPorCliente(String nomeHotel, String idCliente) {
        Hotel hotel = hoteis.get(nomeHotel);
        if (hotel == null) {
            throw new HotelNaoEncontradoException(nomeHotel);
        }
        return hotel.getReservasAtivasPorCliente().buscar(idCliente);
    }

    /**
     * Lista os quartos disponíveis em um hotel para o período e categoria
     * 
     * @param nomeHotel
     * @param dataCheckIn
     * @param dataCheckOut
     * @param categoria    (opcional, pode ser null)
     * @return
     * @throws HotelNaoEncontradoException
     */
    public List<Quarto> listarQuartosDisponiveis(String nomeHotel, java.time.LocalDate dataCheckIn,
            java.time.LocalDate dataCheckOut,
            CategoriaQuarto categoria) throws HotelNaoEncontradoException {
        if (!hoteis.containsKey(nomeHotel)) {
            throw new HotelNaoEncontradoException(nomeHotel);
        }
        Map<Integer, Quarto> quartosHotel = hoteis.get(nomeHotel).getQuartos();
        List<Quarto> quartosDisponiveis = new ArrayList<>();
        for (Quarto quarto : quartosHotel.values()) {
            boolean categoriaCorresponde = (categoria == null) || (quarto.getCategoria() == categoria);
            if (categoriaCorresponde && quarto.isDisponivel(dataCheckIn, dataCheckOut)) {
                quartosDisponiveis.add(quarto);
            }
        }
        return quartosDisponiveis;
    }

    /**
     * Lista as reservas ativas de um hotel ordenadas pela data de check-in.
     * 
     * @param nomeHotel
     * @return
     */
    public List<Reserva> listarReservasPorCheckIn(String nomeHotel) {
        if (!hoteis.containsKey(nomeHotel)) {
            throw new HotelNaoEncontradoException(nomeHotel);
        }
        Hotel hotel = hoteis.get(nomeHotel);
        List<Reserva> reservas = hotel.getReservasAtivasPorCliente().getValoresEmOrdem();
        List<Reserva> reservasEmOrdemDeCheckin = reservas.stream()
                .sorted(Comparator.comparing(Reserva::getDataCheckIn))
                .collect(Collectors.toList());
        return reservasEmOrdemDeCheckin;
    }

    public Relatorio gerarRelatorioOcupacao(String nomeHotel, java.time.LocalDate dataInicio,
            java.time.LocalDate dataFim) {
        if (!hoteis.containsKey(nomeHotel)) {
            throw new HotelNaoEncontradoException(nomeHotel);
        }
        Hotel hotel = hoteis.get(nomeHotel);
        Relatorio relatorio = new Relatorio(hotel, dataInicio, dataFim);
        return relatorio;
    }

    public boolean verificarAlertaOcupacao(String nomeHotel, double limiteOcupacao) {
        throw new UnsupportedOperationException("Método não implementado");
    }

    private long getQuartosOcupadosEmData(Hotel hotel, LocalDate data) {
        Collection<Reserva> reservasAtivas = hotel.getReservasAtivasPorCliente().getValoresEmOrdem();

        long numeroQuartosOcupados = reservasAtivas.stream()
                .filter(reserva -> !data.isBefore(reserva.getDataCheckIn()) && data.isBefore(reserva.getDataCheckOut()))
                .count();
        return numeroQuartosOcupados;
    }

}
