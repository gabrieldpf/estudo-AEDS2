package ABB;

import java.util.Comparator;
import java.util.NoSuchElementException;

public class tabelaHash<K, V> implements IMapeamento<K, V> {

    private ABB<K, Entrada<K, V>>[] tabelaHash;
    private int capacidade;

    @SuppressWarnings("unchecked")
    public tabelaHash(int capacidade, Comparator<K> comparador) {
        if (capacidade < 1)
            throw new IllegalArgumentException("A capacidade da tabela hash não pode ser menor do que 1.");

        this.capacidade = capacidade;
        tabelaHash = (ABB<K, Entrada<K, V>>[]) new ABB[capacidade];
        for (int i = 0; i < capacidade; i++)
            tabelaHash[i] = new ABB<>(comparador);   // uma árvore vazia por posição
    }

    private int funcaoHash(K chave) {
        return Math.abs(chave.hashCode() % capacidade);
    }

    @Override
    public int inserir(K chave, V item) {
        int pos = funcaoHash(chave);

        try {
            tabelaHash[pos].pesquisar(chave);   // se achar, é repetida
            throw new IllegalArgumentException("O item já havia sido inserido anteriormente na tabela hash!");
        } catch (NoSuchElementException e) {
            tabelaHash[pos].inserir(chave, new Entrada<>(chave, item));
            return pos;
        }
    }

    @Override
    public V pesquisar(K chave) {
        return tabelaHash[funcaoHash(chave)].pesquisar(chave).getValor();
    }

    @Override
    public V remover(K chave) {
        return tabelaHash[funcaoHash(chave)].remover(chave).getValor();
    }

    @Override
    public int tamanho() {
        int tamanho = 0;
        for (int i = 0; i < capacidade; i++)
            tamanho += tabelaHash[i].getTamanho();
        return tamanho;
    }

    @Override
    public String toString() { return percorrer(); }

    @Override
    public String percorrer() {
        String conteudo = "";
        for (int i = 0; i < capacidade; i++) {
            conteudo += "Posição[" + i + "]: ";
            conteudo += tabelaHash[i].vazia() ? "vazia\n" : "(árvore com " + tabelaHash[i].getTamanho() + " itens)\n";
        }
        return conteudo;
    }
}