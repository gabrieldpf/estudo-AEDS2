package TabelaHashFila;

import java.util.NoSuchElementException;

public class TabelaHash<E> {

    private Celula<E> primeiro;
    private Celula<E> ultimo;
    private int tamanho;

    public TabelaHash() { primeiro = null; ultimo = null; tamanho = 0; }

    public boolean vazia() { return primeiro == null; }
    public int tamanho() { return tamanho; }

    public void enfileirar(E item) {
        Celula<E> nova = new Celula<>(item);
        if (vazia())
            primeiro = nova;
        else
            ultimo.setProximo(nova);      // pendura no fim
        ultimo = nova;
        tamanho++;
    }

    public E desenfileirar() {
        if (vazia())
            throw new NoSuchElementException("Fila vazia!");
        E item = primeiro.getItem();
        primeiro = primeiro.getProximo();
        if (primeiro == null)
            ultimo = null;                // esvaziou
        tamanho--;
        return item;
    }

    // Dá uma volta completa: tira cada item da frente e o põe no fim.
    // Ao final de n voltas, a ordem original está restaurada.
    public E pesquisar(E procurado) {
        E achado = null;
        int n = tamanho;                  // guarda: tamanho não muda aqui, mas é boa prática

        for (int i = 0; i < n; i++) {
            E atual = desenfileirar();
            if (atual.equals(procurado))
                achado = atual;
            enfileirar(atual);
        }

        if (achado == null)
            throw new NoSuchElementException("Item não encontrado!");
        return achado;
    }

    // Dá a volta completa, mas o item achado NÃO volta para a fila.
    public E remover(E procurado) {
        E removido = null;
        int n = tamanho;                  // IMPORTANTE: tamanho vai diminuir durante o laço

        for (int i = 0; i < n; i++) {
            E atual = desenfileirar();
            if (removido == null && atual.equals(procurado))
                removido = atual;         // não reenfileira
            else
                enfileirar(atual);
        }

        if (removido == null)
            throw new NoSuchElementException("Item não encontrado!");
        return removido;
    }

    @Override
    public String toString() {
        String s = "";
        Celula<E> atual = primeiro;
        while (atual != null) {
            s += "[" + atual.getItem() + "] ";
            atual = atual.getProximo();
        }
        return s;
    }
}