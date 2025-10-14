package com.lucascampestrini.reservasrn.model.exception;

/**
 * Exceção lançada quando um hotel não é encontrado no sistema.
 * 
 * @author Lucas Campestrini
 * @version 0.3.0
 */
public class HotelNaoEncontradoException extends IllegalArgumentException {
    private final String nomeHotel;

    public HotelNaoEncontradoException(String nomeHotel) {
        super("Hotel com o nome '" + nomeHotel + "' não foi encontrado.");
        this.nomeHotel = nomeHotel;
    }

    public HotelNaoEncontradoException(String nomeHotel, Throwable causa) {
        super("Hotel com o nome '" + nomeHotel + "' não foi encontrado.", causa);
        this.nomeHotel = nomeHotel;
    }

    public String getNomeHotel() {
        return nomeHotel;
    }

}