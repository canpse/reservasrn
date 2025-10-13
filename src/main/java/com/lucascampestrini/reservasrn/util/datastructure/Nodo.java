package com.lucascampestrini.reservasrn.util.datastructure;

/**
 * Representa um nodo (ou nó) em uma árvore rubro-negra. Cada nodo contém uma
 * chave genérica que implementa Comparable, um valor genérico, referências para
 * seus filhos esquerdo e direito, uma referência para seu pai e uma cor
 * (vermelho ou preto). Esta classe é fundamental para a estrutura e
 * funcionamento da árvore rubro-negra.
 *
 * @author Lucas Campestrini
 * @version 0.3.0
 *
 * @param <K> Tipo genérico que representa a chave do nodo, deve implementar
 * Comparable.
 * @param <V> Tipo genérico que representa o valor associado à chave do nodo.
 */
public class Nodo<K extends Comparable<? super K>, V> {

    K chave;
    V valor;
    Nodo<K, V> esquerdo;
    Nodo<K, V> direito;
    Nodo<K, V> pai;
    Cor cor;

    public Nodo(K chave, V valor) {
        this.chave = chave;
        this.valor = valor;
        this.esquerdo = null;
        this.direito = null;
        this.pai = null;
        this.cor = Cor.VERMELHO;
    }

    @Override
    public String toString() {
        return "Nodo{"
                + "chave=" + chave
                + ", valor=" + valor
                + ", cor=" + cor
                + '}';
    }

}
