package com.lucascampestrini.reservasrn.model.exception;

/**
 * Exceção lançada quando um hotel não é encontrado no sistema.
 * 
 * @author Lucas Campestrini
 * @version 0.3.0
 */
public class ClienteNaoEncontradoException extends IllegalArgumentException {
    private final String clienteId;

    public ClienteNaoEncontradoException(String idCliente) {
        super("Cliente com ID '" + idCliente + "' não foi encontrado.");
        this.clienteId = idCliente;
    }

    public ClienteNaoEncontradoException(String clienteId, Throwable causa) {
        super("Cliente com ID '" + clienteId + "' não foi encontrado.", causa);
        this.clienteId = clienteId;
    }

    public String getIdCliente() {
        return clienteId;
    }

}