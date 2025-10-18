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

import com.lucascampestrini.reservasrn.model.enums.CategoriaQuarto;

/**
 * Representa uma reserva de hotel com detalhes do cliente, quarto e datas.
 *
 * @author Lucas Campestrini
 * @version 0.3.0
 */
public class Reserva {

    private String idCliente;
    private String nomeCliente;
    private int numeroQuarto;
    private java.time.LocalDate dataCheckIn;
    private java.time.LocalDate dataCheckOut;
    private CategoriaQuarto categoria;

    public Reserva(String idCliente, String nomeCliente, int numeroQuarto, java.time.LocalDate dataCheckIn,
            java.time.LocalDate dataCheckOut, CategoriaQuarto categoria) {
        this.idCliente = idCliente;
        this.nomeCliente = nomeCliente;
        this.numeroQuarto = numeroQuarto;
        this.dataCheckIn = dataCheckIn;
        this.dataCheckOut = dataCheckOut;
        this.categoria = categoria;
    }

    public String getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(String idCliente) {
        this.idCliente = idCliente;
    }

    public String getNomeCliente() {
        return nomeCliente;
    }

    public void setNomeCliente(String nomeCliente) {
        this.nomeCliente = nomeCliente;
    }

    public int getNumeroQuarto() {
        return numeroQuarto;
    }

    public void setNumeroQuarto(int numeroQuarto) {
        this.numeroQuarto = numeroQuarto;
    }

    public java.time.LocalDate getDataCheckIn() {
        return dataCheckIn;
    }

    public void setDataCheckIn(java.time.LocalDate dataCheckIn) {
        this.dataCheckIn = dataCheckIn;
    }

    public java.time.LocalDate getDataCheckOut() {
        return dataCheckOut;
    }

    public void setDataCheckOut(java.time.LocalDate dataCheckOut) {
        this.dataCheckOut = dataCheckOut;
    }

    public CategoriaQuarto getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaQuarto categoria) {
        this.categoria = categoria;
    }

}
