package TabelaHashPilha;

import java.util.NoSuchElementException;

public class Pilha<E> {

    private Celula<E> topo;
    private int tamanho;

    public Pilha() { topo = null; tamanho = 0; }

    public boolean vazia() { return topo == null; }
    public int tamanho() { return tamanho; }

    public void empilhar(E item) {
        Celula<E> nova = new Celula<>(item);
        nova.setProximo(topo);        // a nova aponta para o antigo topo
        topo = nova;                  // a nova vira o topo
        tamanho++;
    }

    public E desempilhar() {
        if (vazia())
            throw new NoSuchElementException("Pilha vazia!");
        E item = topo.getItem();
        topo = topo.getProximo();
        tamanho--;
        return item;
    }

    // Procura por equals. Desempilha até achar, depois devolve tudo à pilha original.
    public E pesquisar(E procurado) {
        Pilha<E> aux = new Pilha<>();
        E achado = null;
        boolean achou = false;

        while (!vazia() && !achou) {
            E atual = desempilhar();
            aux.empilhar(atual);                 // guarda para restaurar
            if (atual.equals(procurado)) {
                achado = atual;
                achou = true;
            }
        }

        while (!aux.vazia())                     // restaura a ordem original
            empilhar(aux.desempilhar());

        if (!achou)
            throw new NoSuchElementException("Item não encontrado!");
        return achado;
    }

    // Igual ao pesquisar, mas o item achado NÃO volta para a pilha.
    public E remover(E procurado) {
        Pilha<E> aux = new Pilha<>();
        E removido = null;
        boolean achou = false;

        while (!vazia() && !achou) {
            E atual = desempilhar();
            if (atual.equals(procurado)) {
                removido = atual;
                achou = true;                    // não vai para aux
            } else {
                aux.empilhar(atual);
            }
        }

        while (!aux.vazia())
            empilhar(aux.desempilhar());

        if (!achou)
            throw new NoSuchElementException("Item não encontrado!");
        return removido;
    }

    @Override
    public String toString() {
        String s = "";
        Celula<E> atual = topo;
        while (atual != null) {
            s += "[" + atual.getItem() + "] ";
            atual = atual.getProximo();
        }
        return s;
    }
}