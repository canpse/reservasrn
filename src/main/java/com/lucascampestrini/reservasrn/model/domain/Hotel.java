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
package com.lucascampestrini.reservasrn.model.domain;

import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import com.lucascampestrini.reservasrn.util.datastructure.ArvoreRB;

/**
 * Representa um hotel com seus quartos e reservas.
 *
 * @author Lucas Campestrini
 * @version 0.3.0
 */
public class Hotel {

    private String nome;
    private Map<Integer, Quarto> quartos;
    private ArvoreRB<String, Reserva> reservasAtivasPorCliente;
    private ArvoreRB<String, Reserva> historicoCancelamentos;

    public Hotel(String nome, Map<Integer, Quarto> quartos, ArvoreRB<String, Reserva> reservasAtivasPorCliente,
            ArvoreRB<String, Reserva> historicoCancelamentos) {
        this.nome = nome;
        this.quartos = quartos;
        this.reservasAtivasPorCliente = reservasAtivasPorCliente;
        this.historicoCancelamentos = historicoCancelamentos;
    }

    public Hotel(String nome) {
        this.nome = nome;
        this.quartos = new HashMap<>();
        this.reservasAtivasPorCliente = new ArvoreRB<>();
        this.historicoCancelamentos = new ArvoreRB<>();
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Map<Integer, Quarto> getQuartos() {
        return quartos;
    }

    public Quarto getQuartoPorNumero(int numero) {
        return this.quartos.get(numero);
    }

    public void setQuartos(Map<Integer, Quarto> quartos) {
        this.quartos = quartos;
    }

    public void adicionarQuarto(Quarto quarto) {
        this.quartos.put(quarto.getNumero(), quarto);
    }

    public ArvoreRB<String, Reserva> getReservasAtivasPorCliente() {
        return reservasAtivasPorCliente;
    }

    public void setReservasAtivasPorCliente(ArvoreRB<String, Reserva> reservasAtivasPorCliente) {
        this.reservasAtivasPorCliente = reservasAtivasPorCliente;
    }

    public ArvoreRB<String, Reserva> getHistoricoCancelamentos() {
        return historicoCancelamentos;
    }

    public void setHistoricoCancelamentos(ArvoreRB<String, Reserva> historicoCancelamentos) {
        this.historicoCancelamentos = historicoCancelamentos;
    }

    public int getNumeroTotalDeQuartos() {
        return this.quartos.size();
    }

    public long getQuartosOcupadosEmData(LocalDate data) {
        Collection<Reserva> reservasAtivas = this.getReservasAtivasPorCliente().getValoresEmOrdem();

        long numeroQuartosOcupados = reservasAtivas.stream()
                .filter(reserva -> !data.isBefore(reserva.getDataCheckIn()) && data.isBefore(reserva.getDataCheckOut()))
                .count();
        return numeroQuartosOcupados;
    }
}
