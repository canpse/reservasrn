package com.lucascampestrini.reservasrn.util.datastructure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class ArvoreRBTest {

    private ArvoreRB<Integer, String> tree;

    @BeforeEach
    void setUp() {
        tree = new ArvoreRB<>();
    }

    @Test
    @DisplayName("Deve inserir um único nó como uma raiz PRETA")
    void testInserirRaiz() {
        // Ação
        tree.inserir(10, "Dez");

        // Verificação
        Nodo<Integer, String> raiz = tree.getRoot();

        assertNotNull(raiz, "A raiz não deve ser nula.");
        assertEquals(10, raiz.chave, "A chave da raiz deve ser a inserida.");
        assertEquals(Cor.PRETO, raiz.cor, "A raiz deve ser sempre PRETA.");
        assertEquals(tree.getNill(), raiz.esquerdo, "Filho esquerdo da raiz deve ser NILL.");
        assertEquals(tree.getNill(), raiz.direito, "Filho direito da raiz deve ser NILL.");
    }

    @Test
    @DisplayName("Deve inserir um segundo nó como um filho VERMELHO")
    void testInserirSegundoNo() {
        // Preparação
        tree.inserir(10, "Dez");

        // Ação
        tree.inserir(20, "Vinte");

        // Verificação
        Nodo<Integer, String> raiz = tree.getRoot();
        Nodo<Integer, String> filho = raiz.direito;

        assertEquals(Cor.PRETO, raiz.cor);
        assertNotNull(filho, "O filho direito não deve ser nulo.");
        assertEquals(20, filho.chave);
        assertEquals(Cor.VERMELHO, filho.cor, "O novo nó deve ser inserido como VERMELHO.");
    }

    @Test
    @DisplayName("Balanceamento Caso 1: Deve recolorir quando o tio é VERMELHO")
    void testInserirComTioVermelho() {
        // Preparação
        tree.inserir(10, "Dez"); // Raiz preta
        tree.inserir(5, "Cinco"); // Filho esquerdo vermelho
        tree.inserir(15, "Quinze"); // Filho direito vermelho

        // Verificações intermediárias (a árvore está balanceada até aqui)
        Nodo<Integer, String> raizInicial = tree.getRoot();
        assertEquals(Cor.PRETO, raizInicial.cor);
        assertEquals(Cor.VERMELHO, raizInicial.esquerdo.cor);
        assertEquals(Cor.VERMELHO, raizInicial.direito.cor);

        // Ação: Inserir 3 força o Caso 1
        // Pai(5) é VERMELHO, Tio(15) é VERMELHO
        tree.inserir(3, "Três");

        // Verificação Final: Pai(5) e Tio(15) devem ficar PRETOS, Avô(10) fica VERMELHO
        // (mas como é raiz, volta a ser PRETO)
        Nodo<Integer, String> raizFinal = tree.getRoot();
        assertEquals(Cor.PRETO, raizFinal.cor, "Raiz deve permanecer preta.");
        assertEquals(Cor.PRETO, raizFinal.esquerdo.cor, "Pai (5) deveria ser recolorido para PRETO.");
        assertEquals(Cor.PRETO, raizFinal.direito.cor, "Tio (15) deveria ser recolorido para PRETO.");
        assertEquals(Cor.VERMELHO, raizFinal.esquerdo.esquerdo.cor, "Novo nó (3) deve permanecer VERMELHO.");
    }

    @Test
    @DisplayName("Balanceamento Caso 3: Deve rotacionar à direita em uma linha reta")
    void testInserirComTioPretoLinhaReta() {
        // Preparação
        tree.inserir(30, "Trinta");
        tree.inserir(20, "Vinte");

        // Ação: Inserir 10 força uma rotação.
        // Pai(20) é VERMELHO, Tio é NILL (PRETO)
        tree.inserir(10, "Dez");

        // Verificação Final: A árvore deve ter rotacionado.
        Nodo<Integer, String> novaRaiz = tree.getRoot();

        assertEquals(20, novaRaiz.chave, "O nó 20 deveria ser a nova raiz.");
        assertEquals(Cor.PRETO, novaRaiz.cor, "A nova raiz deve ser PRETA.");

        assertEquals(10, novaRaiz.esquerdo.chave, "O nó 10 deve ser o filho esquerdo.");
        assertEquals(Cor.VERMELHO, novaRaiz.esquerdo.cor, "O nó 10 deve ser VERMELHO.");

        assertEquals(30, novaRaiz.direito.chave, "O nó 30 deve ser o filho direito.");
        assertEquals(Cor.VERMELHO, novaRaiz.direito.cor, "O nó 30 deve ser VERMELHO.");
    }

    @Test
    @DisplayName("Balanceamento Caso 2 & 3: Deve fazer rotação dupla em um triângulo")
    void testInserirComTioPretoTriangulo() {
        System.err.println(tree.toString());
        // Preparação
        tree.inserir(30, "Trinta");
        tree.inserir(10, "Dez");
        System.err.println(tree.toString());

        // Ação: Inserir 20 força uma rotação dupla.
        // Pai(10) é VERMELHO, Tio é NILL (PRETO), forma um "joelho"
        tree.inserir(20, "Vinte");
        System.err.println(tree.toString());

        // Verificação Final: A árvore deve ter rotacionado duas vezes.
        Nodo<Integer, String> novaRaiz = tree.getRoot();

        assertEquals(20, novaRaiz.chave, "O nó 20 deveria ser a nova raiz após a rotação dupla.");
        assertEquals(Cor.PRETO, novaRaiz.cor);
        assertEquals(10, novaRaiz.esquerdo.chave);
        assertEquals(Cor.VERMELHO, novaRaiz.esquerdo.cor);
        assertEquals(30, novaRaiz.direito.chave);
        assertEquals(Cor.VERMELHO, novaRaiz.direito.cor);
    }

    @Test
    @DisplayName("Deve remover um nó VERMELHO sem precisar de balanceamento")
    void testRemoverNoVermelhoSimples() {
        // Preparação
        tree.inserir(10, "Dez");
        tree.inserir(5, "Cinco"); // Nó vermelho

        // Ação
        tree.remover(5);

        // Verificação
        Nodo<Integer, String> raiz = tree.getRoot();
        assertEquals(10, raiz.chave);
        assertEquals(Cor.PRETO, raiz.cor);
        assertEquals(tree.getNill(), raiz.esquerdo, "Filho esquerdo deveria ser NILL após remoção.");
        assertNull(tree.buscar(5), "O nó 5 não deveria mais ser encontrado.");
    }

    @Test
    @DisplayName("Deve remover a raiz com 2 filhos usando o sucessor VERMELHO")
    void testRemoverRaizComSucessorVermelho() {
        // Preparação
        tree.inserir(20, "Vinte");
        tree.inserir(10, "Dez");
        tree.inserir(30, "Trinta");
        tree.inserir(25, "Vinte e cinco"); // Sucessor de 20 será 25(VERMELHO)

        // Ação
        tree.remover(20);

        // Verificação
        Nodo<Integer, String> novaRaiz = tree.getRoot();
        assertEquals(25, novaRaiz.chave, "A chave do sucessor (25) deveria ser a nova chave da raiz.");
        assertEquals(Cor.PRETO, novaRaiz.cor, "A cor da raiz original (PRETO) deve ser mantida.");
        assertEquals(10, novaRaiz.esquerdo.chave);
        assertEquals(30, novaRaiz.direito.chave);
        assertNull(tree.buscar(20));
    }

    @Test
    @DisplayName("Balanceamento Remoção Caso 2: Irmão PRETO com filhos PRETOS")
    void testRemoverComIrmaoPretoEFilhosPretos() {
        // ---- FASE 1: ESCULPIR O CENÁRIO PARA O CASO 2 ----

        // 1. Crie a estrutura básica.
        tree.inserir(10, "Dez");
        tree.inserir(5, "Cinco");
        tree.inserir(20, "Vinte");

        // 2. FORCE as cores para o cenário exato que queremos.
        // Objetivo: 10(B), 5(B), 20(B).
        Nodo<Integer, String> raiz = tree.getRoot();
        findNodo(raiz, 5).cor = Cor.PRETO; // Nó a ser removido
        findNodo(raiz, 20).cor = Cor.PRETO; // Irmão PRETO

        // Cenário final antes da remoção:
        // 10(B)
        // / \
        // 5(B) 20(B)

        // ---- FASE 2: AÇÃO E VERIFICAÇÃO ----

        // Ação: Remover 5(PRETO). Seu irmão (20) é PRETO e tem filhos PRETOS (nill).
        tree.remover(5);

        // Verificação: NENHUMA rotação deve ocorrer. O problema deve "subir".
        // O irmão (20) deve ficar VERMELHO. A raiz (10) continua sendo a raiz,
        // mas o "preto extra" é resolvido no final, deixando-a PRETA.
        Nodo<Integer, String> raizFinal = tree.getRoot();

        assertEquals(10, raizFinal.chave, "A raiz NÃO deveria mudar no Caso 2."); // ESTA É A VERIFICAÇÃO CORRETA
        assertEquals(Cor.PRETO, raizFinal.cor);

        Nodo<Integer, String> irmao = raizFinal.direito;
        assertEquals(20, irmao.chave);
        assertEquals(Cor.VERMELHO, irmao.cor, "O irmão (20) deveria ser recolorido para VERMELHO.");
    }

    @Test
    @DisplayName("Balanceamento Remoção Caso 1: Irmão VERMELHO")
    void testRemoverComIrmaoVermelho() {
        // ---- FASE 1: ESCULPIR O CENÁRIO ----

        // 1. Crie a estrutura de nós mais simples possível.
        // A inserção de 10, 5, 20 nos dará a estrutura que queremos: 10 no topo, 5 à
        // esquerda, 20 à direita.
        tree.inserir(10, "Dez");
        tree.inserir(5, "Cinco");
        tree.inserir(20, "Vinte");

        // 2. Agora, ignore as cores que a inserção definiu e FORCE as cores que
        // PRECISAMOS para o teste.
        // O objetivo é ter: 10(PRETO), 5(PRETO), 20(VERMELHO).
        // O nó 5 precisa ser PRETO para que sua remoção acione o fixup.
        // O nó 20 precisa ser VERMELHO para que ele seja o "irmão vermelho" do Caso 1.

        Nodo<Integer, String> raiz = tree.getRoot();
        findNodo(raiz, 5).cor = Cor.PRETO; // Força o nó a ser removido a ser PRETO
        findNodo(raiz, 20).cor = Cor.VERMELHO; // Força o irmão a ser VERMELHO

        // Agora, a árvore está no estado EXATO que precisamos para acionar o Caso 1.
        // 10(B)
        // / \
        // 5(B) 20(R) <-- Cenário perfeito!

        // ---- FASE 2: AÇÃO E VERIFICAÇÃO ----

        // Ação: Remover 5(PRETO). Seu irmão (20) é VERMELHO.
        tree.remover(5);

        // Verificação: O resultado final esperado após o fluxo Caso 1 -> Caso 2
        Nodo<Integer, String> novaRaiz = tree.getRoot();

        assertEquals(20, novaRaiz.chave, "Nova raiz deveria ser 20.");
        assertEquals(Cor.PRETO, novaRaiz.cor);

        Nodo<Integer, String> antigoPai = novaRaiz.esquerdo;
        assertEquals(10, antigoPai.chave, "O antigo pai (10) deveria ser o filho esquerdo.");

        // A VERIFICAÇÃO CORRIGIDA:
        assertEquals(Cor.PRETO, antigoPai.cor, "O antigo pai (10) deve ficar PRETO no final deste fluxo.");
    }

    @Test
    @DisplayName("Balanceamento Remoção Caso 3->4: Irmão PRETO, filho interno VERMELHO")
    void testRemoverComIrmaoPretoEFilhoInternoVermelho() {
        // Preparação: 10(B), 5(B), 30(B), 20(R)
        tree.inserir(10, "Dez");
        tree.inserir(5, "Cinco");
        tree.inserir(30, "Trinta");
        tree.inserir(20, "Vinte");
        findNodo(tree.getRoot(), 5).cor = Cor.PRETO;

        // Ação: Remover 5(PRETO). Seu irmão é 30(PRETO), com filho interno
        // 20(VERMELHO).
        tree.remover(5);

        // Verificação: A nova raiz local é 20
        Nodo<Integer, String> raiz = tree.getRoot();
        assertEquals(20, raiz.chave, "O nó 20 deveria ser a nova raiz.");
        assertEquals(Cor.PRETO, raiz.cor);
        assertEquals(10, raiz.esquerdo.chave);
        assertEquals(Cor.PRETO, raiz.esquerdo.cor);
        assertEquals(30, raiz.direito.chave);
        assertEquals(Cor.PRETO, raiz.direito.cor);
    }

    @Test
    @DisplayName("Balanceamento Remoção Caso 4: Irmão PRETO, filho externo VERMELHO")
    void testRemoverComIrmaoPretoEFilhoExternoVermelho() {
        // Preparação: 10(B), 5(B), 20(B), 30(R)
        tree.inserir(10, "Dez");
        tree.inserir(5, "Cinco");
        tree.inserir(20, "Vinte");
        tree.inserir(30, "Trinta");
        findNodo(tree.getRoot(), 5).cor = Cor.PRETO;

        // Ação: Remover 5(PRETO). Seu irmão é 20(PRETO), com filho externo
        // 30(VERMELHO).
        tree.remover(5);

        // Verificação: Ocorre uma rotação à esquerda em 10.
        Nodo<Integer, String> novaRaiz = tree.getRoot();
        assertEquals(20, novaRaiz.chave, "O nó 20 deveria ser a nova raiz.");
        assertEquals(Cor.PRETO, novaRaiz.cor);
        assertEquals(10, novaRaiz.esquerdo.chave);
        assertEquals(Cor.PRETO, novaRaiz.esquerdo.cor);
        assertEquals(30, novaRaiz.direito.chave);
        assertEquals(Cor.PRETO, novaRaiz.direito.cor);
    }

    // Em RedBlackTree.java ou RedBlackTreeTest.java
    private Nodo<Integer, String> findNodo(Nodo<Integer, String> no, Integer chave) {
        if (no == tree.getNill() || chave.equals(no.chave)) {
            return no;
        }
        int cmp = chave.compareTo(no.chave);
        if (cmp < 0) {
            return findNodo(no.esquerdo, chave);
        } else {
            return findNodo(no.direito, chave);
        }
    }

}
