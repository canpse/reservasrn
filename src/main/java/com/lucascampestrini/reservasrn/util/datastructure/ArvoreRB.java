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
package com.lucascampestrini.reservasrn.util.datastructure;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementação de uma Árvore Rubro-Negra (Red-Black Tree). Uma árvore
 * rubro-negra é uma árvore binária de busca auto-balanceada onde cada nó possui
 * uma cor (vermelho ou preto) e segue regras específicas para garantir que o
 * caminho mais longo da raiz até uma folha não seja mais do que o dobro do
 * caminho mais curto, garantindo assim operações eficientes de inserção,
 * remoção e busca. Esta foi feita para utilizar chaves genéricas que
 * implementam Comparable mapeando para valores genéricos.
 *
 * @author Lucas Campestrini
 * @version 0.3.0
 */
public class ArvoreRB<K extends Comparable<? super K>, V> {

    private Nodo<K, V> raiz;
    final private Nodo<K, V> nill;

    public ArvoreRB() {
        this.nill = new Nodo<>(null, null);
        this.nill.cor = Cor.PRETO;
        nill.esquerdo = nill;
        nill.direito = nill;
        nill.pai = nill;
        this.raiz = nill;
    }

    private void rotacaoEsquerda(Nodo<K, V> pivo) {
        Nodo<K, V> f = pivo.direito;
        pivo.direito = f.esquerdo;
        if (f.esquerdo != nill) {
            f.esquerdo.pai = pivo;
        }
        f.pai = pivo.pai;
        if (pivo.pai == null) {
            this.raiz = f;
        } else if (pivo == pivo.pai.esquerdo) {
            pivo.pai.esquerdo = f;
        } else {
            pivo.pai.direito = f;
        }
        f.esquerdo = pivo;
        pivo.pai = f;
    }

    private void rotacaoDireita(Nodo<K, V> pivo) {
        Nodo<K, V> f = pivo.esquerdo;
        pivo.esquerdo = f.direito;
        if (f.direito != nill) {
            f.direito.pai = pivo;
        }
        f.pai = pivo.pai;
        if (pivo.pai == null) {
            this.raiz = f;
        } else if (pivo == pivo.pai.direito) {
            pivo.pai.direito = f;
        } else {
            pivo.pai.esquerdo = f;
        }
        f.direito = pivo;
        pivo.pai = f;
    }

    public boolean inserir(K chave, V valor) {
        Nodo<K, V> novoNodo = new Nodo<>(chave, valor);
        novoNodo.esquerdo = nill;
        novoNodo.direito = nill;

        Nodo<K, V> y = null;
        Nodo<K, V> x = this.raiz;

        while (x != nill) {
            y = x;
            if (novoNodo.chave.compareTo(x.chave) < 0) {
                x = x.esquerdo;
            } else {
                x = x.direito;
            }
        }

        novoNodo.pai = y;
        if (y == null) {
            raiz = novoNodo;
        } else if (novoNodo.chave.compareTo(y.chave) < 0) {
            y.esquerdo = novoNodo;
        } else {
            y.direito = novoNodo;
        }

        novoNodo.cor = Cor.VERMELHO;
        balancearInsercao(novoNodo);
        return true;
    }

    private void balancearInsercao(Nodo<K, V> z) {
        while (z.pai != null && z.pai.cor == Cor.VERMELHO) {
            if (z.pai == z.pai.pai.esquerdo) {
                Nodo<K, V> y = z.pai.pai.direito;
                if (y != null && y.cor == Cor.VERMELHO) {
                    z.pai.cor = Cor.PRETO;
                    y.cor = Cor.PRETO;
                    z.pai.pai.cor = Cor.VERMELHO;
                    z = z.pai.pai;
                } else {
                    if (z == z.pai.direito) {
                        z = z.pai;
                        rotacaoEsquerda(z);
                    }
                    z.pai.cor = Cor.PRETO;
                    z.pai.pai.cor = Cor.VERMELHO;
                    rotacaoDireita(z.pai.pai);
                }
            } else {
                Nodo<K, V> y = z.pai.pai.esquerdo;
                if (y != null && y.cor == Cor.VERMELHO) {
                    z.pai.cor = Cor.PRETO;
                    y.cor = Cor.PRETO;
                    z.pai.pai.cor = Cor.VERMELHO;
                    z = z.pai.pai;
                } else {
                    if (z == z.pai.esquerdo) {
                        z = z.pai;
                        rotacaoDireita(z);
                    }
                    z.pai.cor = Cor.PRETO;
                    z.pai.pai.cor = Cor.VERMELHO;
                    rotacaoEsquerda(z.pai.pai);
                }
            }
        }
        this.raiz.cor = Cor.PRETO;
    }

    public V buscar(K chave) {
        Nodo<K, V> atual = this.raiz;
        while (atual != nill) {
            int cmp = chave.compareTo(atual.chave);
            if (cmp == 0) {
                return atual.valor;
            } else if (cmp < 0) {
                atual = atual.esquerdo;
            } else {
                atual = atual.direito;
            }
        }
        return null;
    }

    private void transplantar(Nodo<K, V> u, Nodo<K, V> v) {
        if (u.pai == null) {
            this.raiz = v;
        } else if (u == u.pai.esquerdo) {
            u.pai.esquerdo = v;
        } else {
            u.pai.direito = v;
        }
        v.pai = u.pai;
    }

    private Nodo<K, V> minimo(Nodo<K, V> x) {
        while (x.esquerdo != nill) {
            x = x.esquerdo;
        }
        return x;
    }

    private Nodo<K, V> maximo(Nodo<K, V> x) {
        while (x.direito != nill) {
            x = x.direito;
        }
        return x;
    }

    public V remover(K chave) {
        Nodo<K, V> z = this.raiz;
        while (z != nill) {
            int cmp = chave.compareTo(z.chave);
            if (cmp == 0) {
                break;
            } else if (cmp < 0) {
                z = z.esquerdo;
            } else {
                z = z.direito;
            }
        }

        if (z == nill) {
            return null; // Chave não encontrada
        }

        V valorRemovido = z.valor;

        Nodo<K, V> y = z;
        Cor yOriginalCor = y.cor;
        Nodo<K, V> x;

        if (z.esquerdo == nill) {
            x = z.direito;
            transplantar(z, z.direito);
        } else if (z.direito == nill) {
            x = z.esquerdo;
            transplantar(z, z.esquerdo);
        } else {
            y = minimo(z.direito);
            yOriginalCor = y.cor;
            x = y.direito;
            if (y.pai == z) {
                x.pai = y;
            } else {
                transplantar(y, y.direito);
                y.direito = z.direito;
                y.direito.pai = y;
            }
            transplantar(z, y);
            y.esquerdo = z.esquerdo;
            y.esquerdo.pai = y;
            y.cor = z.cor;
        }

        if (yOriginalCor == Cor.PRETO) {
            balancearRemocao(x);
        }
        return valorRemovido;
    }

    private void balancearRemocao(Nodo<K, V> x) {
        while (x != raiz && x.cor == Cor.PRETO) {
            if (x == x.pai.esquerdo) {
                Nodo<K, V> w = x.pai.direito;
                if (w.cor == Cor.VERMELHO) {
                    w.cor = Cor.PRETO;
                    x.pai.cor = Cor.VERMELHO;
                    rotacaoEsquerda(x.pai);
                    w = x.pai.direito;
                }
                if (w.esquerdo.cor == Cor.PRETO && w.direito.cor == Cor.PRETO) {
                    w.cor = Cor.VERMELHO;
                    x = x.pai;
                } else {
                    if (w.direito.cor == Cor.PRETO) {
                        w.esquerdo.cor = Cor.PRETO;
                        w.cor = Cor.VERMELHO;
                        rotacaoDireita(w);
                        w = x.pai.direito;
                    }
                    w.cor = x.pai.cor;
                    x.pai.cor = Cor.PRETO;
                    w.direito.cor = Cor.PRETO;
                    rotacaoEsquerda(x.pai);
                    x = raiz;
                }
            } else {
                Nodo<K, V> w = x.pai.esquerdo;
                if (w.cor == Cor.VERMELHO) {
                    w.cor = Cor.PRETO;
                    x.pai.cor = Cor.VERMELHO;
                    rotacaoDireita(x.pai);
                    w = x.pai.esquerdo;
                }
                if (w.direito.cor == Cor.PRETO && w.esquerdo.cor == Cor.PRETO) {
                    w.cor = Cor.VERMELHO;
                    x = x.pai;
                } else {
                    if (w.esquerdo.cor == Cor.PRETO) {
                        w.direito.cor = Cor.PRETO;
                        w.cor = Cor.VERMELHO;
                        rotacaoEsquerda(w);
                        w = x.pai.esquerdo;
                    }
                    w.cor = x.pai.cor;
                    x.pai.cor = Cor.PRETO;
                    w.esquerdo.cor = Cor.PRETO;
                    rotacaoDireita(x.pai);
                    x = raiz;
                }
            }
        }
        x.cor = Cor.PRETO;
    }

    /**
     * Para testes unitários
     *
     * @return raiz da arvore
     */
    public Nodo<K, V> getRoot() {
        return this.raiz;
    }

    /**
     * Para testes unitários
     *
     * @return nodo nulo folha
     */
    public Nodo<K, V> getNill() {
        return this.nill;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        inOrderString(this.raiz, sb, 0);
        return sb.toString();
    }

    private void inOrderString(Nodo<K, V> node, StringBuilder sb, int depth) {
        if (node != nill) {
            inOrderString(node.direito, sb, depth + 1);
            sb.append("  ".repeat(depth))
                    .append(node.chave)
                    .append(" (")
                    .append(node.cor)
                    .append(")\n");
            inOrderString(node.esquerdo, sb, depth + 1);
        }
    }

    /**
     * Encontra a maior chave na árvore que é menor ou igual à chave fornecida.
     * 
     * @param chave
     * @return
     */
    public K floorKey(K chave) {
        Nodo<K, V> atual = this.raiz;
        Nodo<K, V> floor = null;

        while (atual != nill) {
            int cmp = chave.compareTo(atual.chave);
            if (cmp == 0) {
                return atual.chave;
            } else if (cmp < 0) {
                atual = atual.esquerdo;
            } else {
                floor = atual;
                atual = atual.direito;
            }
        }

        return (floor != null) ? floor.chave : null;
    }

    /**
     * Retorna uma lista dos valores em ordem crescente das chaves.
     * 
     * @return lista de valores em ordem
     */
    public List<V> getValoresEmOrdem() {
        List<V> valores = new ArrayList<>();
        inOrderValores(this.raiz, valores);
        return valores;
    }

    private void inOrderValores(Nodo<K, V> node, List<V> valores) {
        if (node != nill) {
            inOrderValores(node.esquerdo, valores);
            valores.add(node.valor);
            inOrderValores(node.direito, valores);
        }
    }

    public long size() {
        return getValoresEmOrdem().size();
    }

}
