package com.lucascampestrini.reservasrn.model.exception;

public class ReservaNaoEncontradaException extends IllegalArgumentException {
    private final String identificadorReserva;

    public ReservaNaoEncontradaException(String identificadorReserva) {
        super("Reserva com o identificador '" + identificadorReserva + "' não foi encontrada.");
        this.identificadorReserva = identificadorReserva;
    }

    public ReservaNaoEncontradaException(String identificadorReserva, Throwable causa) {
        super("Reserva com o identificador '" + identificadorReserva + "' não foi encontrada.", causa);
        this.identificadorReserva = identificadorReserva;
    }

    public String getIdentificadorReserva() {
        return identificadorReserva;
    }

}
