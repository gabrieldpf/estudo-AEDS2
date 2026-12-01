package ABB;

import java.util.Comparator;
import java.util.NoSuchElementException;

public class ABB<K, V> {

    private No<K, V> raiz;
    private Comparator<K> comparador;
    private int tamanho;                       // quantidade de nós

    public ABB(Comparator<K> comparador) {
        this.raiz = null;
        this.comparador = comparador;
        this.tamanho = 0;
    }

    public boolean vazia() {
        return raiz == null;
    }

    public int getTamanho() {
        return tamanho;
    }

    // ===== PESQUISAR =====
    public V pesquisar(K chave) {
        return pesquisarRec(raiz, chave);
    }

    private V pesquisarRec(No<K, V> noAtual, K chave) {
        if (noAtual == null)
            throw new NoSuchElementException("Item não encontrado!");

        int comparacao = comparador.compare(chave, noAtual.getChave());

        if (comparacao == 0)
            return noAtual.getItem();
        else if (comparacao < 0)
            return pesquisarRec(noAtual.getEsquerda(), chave);
        else
            return pesquisarRec(noAtual.getDireita(), chave);
    }

    // ===== INSERIR =====
    public void inserir(K chave, V item) {
        raiz = inserirRec(raiz, chave, item);
        tamanho++;                             // só roda se não lançou exceção
    }

    private No<K, V> inserirRec(No<K, V> noAtual, K chave, V item) {
        if (noAtual == null)
            return new No<>(chave, item);      // ponto de inserção

        int comparacao = comparador.compare(chave, noAtual.getChave());

        if (comparacao < 0)
            noAtual.setEsquerda(inserirRec(noAtual.getEsquerda(), chave, item));
        else if (comparacao > 0)
            noAtual.setDireita(inserirRec(noAtual.getDireita(), chave, item));
        else
            throw new IllegalArgumentException("Chave já inserida!");

        return noAtual;
    }

    // ===== REMOVER =====
    public V remover(K chave) {
        V removido = pesquisar(chave);         // lança exceção se não existir
        raiz = removerRec(raiz, chave);
        tamanho--;
        return removido;
    }

    private No<K, V> removerRec(No<K, V> noAtual, K chave) {
        int comparacao = comparador.compare(chave, noAtual.getChave());

        if (comparacao < 0)
            noAtual.setEsquerda(removerRec(noAtual.getEsquerda(), chave));
        else if (comparacao > 0)
            noAtual.setDireita(removerRec(noAtual.getDireita(), chave));
        else {
            // achou o nó a remover
            if (noAtual.getDireita() == null)            // grau 0 ou só filho esquerdo
                return noAtual.getEsquerda();
            else if (noAtual.getEsquerda() == null)      // só filho direito
                return noAtual.getDireita();
            else                                         // grau 2: usa o antecessor
                noAtual.setEsquerda(antecessor(noAtual, noAtual.getEsquerda()));
        }
        return noAtual;
    }

    // Copia o maior da subárvore esquerda para o nó removido e o apaga de lá
    private No<K, V> antecessor(No<K, V> noRetirar, No<K, V> noAtual) {
        if (noAtual.getDireita() != null) {
            noAtual.setDireita(antecessor(noRetirar, noAtual.getDireita()));
        } else {
            noRetirar.setChave(noAtual.getChave());
            noRetirar.setItem(noAtual.getItem());
            noAtual = noAtual.getEsquerda();
        }
        return noAtual;
    }

    // ===== CAMINHAMENTO EM ORDEM (útil para imprimir) =====
    public String caminhamentoEmOrdem() {
        if (vazia())
            throw new IllegalStateException("Árvore vazia!");
        return emOrdemRec(raiz);
    }

    private String emOrdemRec(No<K, V> noAtual) {
        if (noAtual == null)
            return "";
        return emOrdemRec(noAtual.getEsquerda())
             + noAtual.getItem() + "\n"
             + emOrdemRec(noAtual.getDireita());
    }
}