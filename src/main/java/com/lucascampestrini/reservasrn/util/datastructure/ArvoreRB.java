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

}
