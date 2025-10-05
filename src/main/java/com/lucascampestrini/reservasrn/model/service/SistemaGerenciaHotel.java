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

import java.util.List;
import java.util.Map;

import com.lucascampestrini.reservasrn.model.domain.Hotel;
import com.lucascampestrini.reservasrn.model.domain.Quarto;
import com.lucascampestrini.reservasrn.model.domain.Reserva;

/**
 * Serviço para gerenciar hotéis, incluindo reservas, cancelamentos e
 * relatórios.
 *
 * @author Lucas Campestrini
 * @version 0.3.0
 */
public class SistemaGerenciaHotel {

    @SuppressWarnings("unused")
    private Map<String, Hotel> hoteis;

    public void cadastrarReserva(String nomeHotel, Reserva novaReserva) {
        throw new UnsupportedOperationException("Método não implementado");
    }

    public void cancelarReserva(String nomeHotel, String codigoReserva) {
        throw new UnsupportedOperationException("Método não implementado");
    }

    public List<Reserva> consultarReservaPorCliente(String nomeHotel, String idCliente) {
        throw new UnsupportedOperationException("Método não implementado");
    }

    public List<Quarto> listarQuartosDisponiveis(String nomeHotel, java.time.LocalDate data) {
        throw new UnsupportedOperationException("Método não implementado");
    }

    public List<Quarto> listarQuartosPorCheckIn(String nomeHotel, java.time.LocalDate dataCheckIn) {
        throw new UnsupportedOperationException("Método não implementado");
    }

    public String gerarRelatorioOcupacao(String nomeHotel, java.time.LocalDate dataInicio, java.time.LocalDate dataFim) {
        throw new UnsupportedOperationException("Método não implementado");
    }

    public boolean verificarAlertaOcupacao(String nomeHotel, double limiteOcupacao) {
        throw new UnsupportedOperationException("Método não implementado");
    }

}
