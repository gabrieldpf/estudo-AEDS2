package TabelaHashPilha;

import java.util.NoSuchElementException;

public class TabelaHash<K, V> implements IMapeamento<K, V> {

    private Pilha<Entrada<K, V>>[] tabelaHash;
    private int capacidade;

    @SuppressWarnings("unchecked")
    public TabelaHash(int capacidade) {
        if (capacidade < 1)
            throw new IllegalArgumentException("A capacidade da tabela hash não pode ser menor do que 1.");
        this.capacidade = capacidade;
        tabelaHash = (Pilha<Entrada<K, V>>[]) new Pilha[capacidade];
        for (int i = 0; i < capacidade; i++)
            tabelaHash[i] = new Pilha<>();
    }

    private int funcaoHash(K chave) {
        return Math.abs(chave.hashCode() % capacidade);
    }

    @Override
    public int inserir(K chave, V item) {
        int posicao = funcaoHash(chave);
        Entrada<K, V> entrada = new Entrada<>(chave, item);

        try {
            tabelaHash[posicao].pesquisar(entrada);   // achou: repetida
            throw new IllegalArgumentException("O item já havia sido inserido anteriormente na tabela hash!");
        } catch (NoSuchElementException e) {
            tabelaHash[posicao].empilhar(entrada);    // novo item vai para o TOPO
            return posicao;
        }
    }

    @Override
    public V pesquisar(K chave) {
        Entrada<K, V> procurado = new Entrada<>(chave, null);
        return tabelaHash[funcaoHash(chave)].pesquisar(procurado).getValor();
    }

    @Override
    public V remover(K chave) {
        Entrada<K, V> procurado = new Entrada<>(chave, null);
        return tabelaHash[funcaoHash(chave)].remover(procurado).getValor();
    }

    @Override
    public int tamanho() {
        int total = 0;
        for (Pilha<Entrada<K, V>> p : tabelaHash)
            total += p.tamanho();
        return total;
    }

    @Override
    public String toString() { return percorrer(); }

    @Override
    public String percorrer() {
        String conteudo = "Tabela com " + capacidade + " posições e " + tamanho() + " itens\n";
        for (int i = 0; i < capacidade; i++) {
            conteudo += "Posição[" + i + "]: ";
            conteudo += tabelaHash[i].vazia() ? "vazia\n" : tabelaHash[i] + "\n";
        }
        return conteudo;
    }
}

