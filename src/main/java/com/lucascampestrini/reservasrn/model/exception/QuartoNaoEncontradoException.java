package com.lucascampestrini.reservasrn.model.exception;

public class QuartoNaoEncontradoException extends IllegalArgumentException {
    private final String identificadorQuarto;

    public QuartoNaoEncontradoException(String identificadorQuarto) {
        super("Quarto com o identificador '" + identificadorQuarto + "' não foi encontrado.");
        this.identificadorQuarto = identificadorQuarto;
    }

    public QuartoNaoEncontradoException(String identificadorQuarto, Throwable causa) {
        super("Quarto com o identificador '" + identificadorQuarto + "' não foi encontrado.", causa);
        this.identificadorQuarto = identificadorQuarto;
    }

    public String getIdentificadorQuarto() {
        return identificadorQuarto;
    }

}
