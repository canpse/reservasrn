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

import com.lucascampestrini.reservasrn.model.enums.CategoriaQuarto;
import com.lucascampestrini.reservasrn.util.datastructure.ArvoreRB;

/**
 * Representa um quarto de hotel com sua categoria e agenda de reservas.
 *
 * @author Lucas Campestrini
 * @version 0.3.0
 */
public class Quarto {

    private int numero;
    private CategoriaQuarto categoria;
    private ArvoreRB<LocalDate, Reserva> agendaReservas;

    public Quarto(int numero, CategoriaQuarto categoria, ArvoreRB<LocalDate, Reserva> agendaReservas) {
        this.numero = numero;
        this.categoria = categoria;
        this.agendaReservas = agendaReservas;
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public CategoriaQuarto getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaQuarto categoria) {
        this.categoria = categoria;
    }

    public ArvoreRB<LocalDate, Reserva> getAgendaReservas() {
        return agendaReservas;
    }

    public void setAgendaReservas(ArvoreRB<LocalDate, Reserva> agendaReservas) {
        this.agendaReservas = agendaReservas;
    }

}
