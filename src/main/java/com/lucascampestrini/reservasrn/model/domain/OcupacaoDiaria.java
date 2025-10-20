package com.lucascampestrini.reservasrn.model.domain;

/**
 * Um DTO (Data Transfer Object) para encapsular os dados de ocupação de um dia.
 * 
 * @param quartosOcupados O número de quartos ocupados.
 * @param totalQuartos    O número total de quartos no hotel.
 */
public record OcupacaoDiaria(long quartosOcupados, int totalQuartos) {

    /**
     * Calcula a taxa de ocupação como uma fração (0.0 a 1.0).
     * 
     * @return A taxa de ocupação.
     */
    public double getTaxa() {
        if (totalQuartos == 0) {
            return 0.0;
        }
        return (double) quartosOcupados / totalQuartos;
    }
}