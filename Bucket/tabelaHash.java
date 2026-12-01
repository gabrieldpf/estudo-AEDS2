package Bucket;

import java.util.NoSuchElementException;

public class tabelaHash<K, V> implements IMapeamento<K, V> {

    private Entrada<K, V>[][] tabelaHash;  // linha = posição; coluna = vaga no bucket
    private int capacidade;                // nº de linhas (posições)
    private int colunas;                   // tamanho de cada bucket

    @SuppressWarnings("unchecked")
    public tabelaHash(int capacidade, int colunas) {
        if (capacidade < 1 || colunas < 1)
            throw new IllegalArgumentException("Capacidade e colunas devem ser positivas.");

        this.capacidade = capacidade;
        this.colunas = colunas;
        tabelaHash = (Entrada<K, V>[][]) new Entrada[capacidade][colunas];
        // posições já nascem null
    }

    // h(x) = x % M : escolhe a LINHA
    private int funcaoHash(K chave) {
        return Math.abs(chave.hashCode() % capacidade);
    }

    // Vaga pode receber entrada: nunca usada ou removida
    private boolean livre(int linha, int coluna) {
        return (tabelaHash[linha][coluna] == null) || tabelaHash[linha][coluna].isRemovida();
    }

    // Coluna da chave dentro da linha, ou -1 se não estiver
    private int localizar(int linha, K chave) {
        for (int j = 0; j < colunas; j++) {
            if (!livre(linha, j) && tabelaHash[linha][j].getChave().equals(chave))
                return j;
        }
        return -1;
    }

    @Override
    public int inserir(K chave, V item) {
        int linha = funcaoHash(chave);

        // Chave repetida?
        if (localizar(linha, chave) != -1)
            throw new IllegalArgumentException("O item já havia sido inserido anteriormente na tabela hash!");

        // Primeira vaga livre do bucket (null ou removida)
        for (int j = 0; j < colunas; j++) {
            if (livre(linha, j)) {
                tabelaHash[linha][j] = new Entrada<>(chave, item);
                return linha;
            }
        }
        // Bucket cheio
        throw new IllegalStateException("O bucket da posição " + linha + " está cheio.");
    }

    @Override
    public V pesquisar(K chave) {
        int linha = funcaoHash(chave);
        int coluna = localizar(linha, chave);

        if (coluna == -1)
            throw new NoSuchElementException("Item não encontrado!");

        return tabelaHash[linha][coluna].getValor();
    }

    @Override
    public V remover(K chave) {
        int linha = funcaoHash(chave);
        int coluna = localizar(linha, chave);

        if (coluna == -1)
            throw new NoSuchElementException("Item não encontrado!");

        tabelaHash[linha][coluna].setRemovida(true);   // marca, não apaga
        return tabelaHash[linha][coluna].getValor();
    }

    @Override
    public int tamanho() {
        int tamanho = 0;
        for (int i = 0; i < capacidade; i++)
            for (int j = 0; j < colunas; j++)
                if (!livre(i, j))
                    tamanho++;
        return tamanho;
    }

    @Override
    public String toString() {
        return percorrer();
    }

    @Override
    public String percorrer() {
        String conteudo = "";
        for (int i = 0; i < capacidade; i++) {
            conteudo += "Posição[" + i + "]: ";
            boolean vazio = true;
            for (int j = 0; j < colunas; j++) {
                if (!livre(i, j)) {
                    conteudo += "[" + tabelaHash[i][j] + "] ";
                    vazio = false;
                }
            }
            conteudo += vazio ? "vazia\n" : "\n";
        }
        return conteudo;
    }
}