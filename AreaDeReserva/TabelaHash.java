package AreaDeReserva;

import java.util.NoSuchElementException;

public class TabelaHash<K, V> implements IMapeamento<K, V> {

    private Entrada<K, V>[] tabelaHash;
    private int capacidade;   // M: área principal (posições 0 a M-1)
    private int reserva;      // R: área de reserva (posições M a M+R-1)

    @SuppressWarnings("unchecked")
    public TabelaHash(int capacidade, int reserva) {
        this.capacidade = capacidade;
        this.reserva = reserva;
        tabelaHash = (Entrada<K, V>[]) new Entrada[capacidade + reserva];
    }

    // h(x) = x % M: só endereça a área principal
    private int funcaoHash(K chave) {
        return Math.abs(chave.hashCode() % capacidade);
    }

    // vaga pode receber entrada: nunca usada ou removida
    private boolean livre(int pos) {
        return (tabelaHash[pos] == null) || tabelaHash[pos].isRemovida();
    }

    // posição da chave (principal ou reserva), ou -1
    private int localizar(K chave) {
        int pos = funcaoHash(chave);

        if (!livre(pos) && tabelaHash[pos].getChave().equals(chave))
            return pos;

        // reserva: para no primeiro null
        int i = capacidade;
        while ((i < capacidade + reserva) && (tabelaHash[i] != null)) {
            if (!tabelaHash[i].isRemovida() && tabelaHash[i].getChave().equals(chave))
                return i;
            i++;
        }
        return -1;
    }

    @Override
    public int inserir(K chave, V item) {
        if (localizar(chave) != -1)
            throw new IllegalArgumentException("O item já havia sido inserido anteriormente na tabela hash!");

        int pos = funcaoHash(chave);

        if (livre(pos)) {                       // sem colisão
            tabelaHash[pos] = new Entrada<>(chave, item);
            return pos;
        }

        for (int i = capacidade; i < capacidade + reserva; i++) {   // colisão: reserva
            if (livre(i)) {
                tabelaHash[i] = new Entrada<>(chave, item);
                return i;
            }
        }
        throw new IllegalStateException("A tabela hash está cheia: não foi possível inserir o novo elemento.");
    }

    @Override
    public V pesquisar(K chave) {
        int pos = localizar(chave);
        if (pos == -1)
            throw new NoSuchElementException("Item não encontrado!");
        return tabelaHash[pos].getValor();
    }

    @Override
    public V remover(K chave) {
        int pos = localizar(chave);
        if (pos == -1)
            throw new NoSuchElementException("Item não encontrado!");
        tabelaHash[pos].setRemovida(true);      // marca, não apaga
        return tabelaHash[pos].getValor();
    }

    @Override
    public int tamanho() {
        int tamanho = 0;
        for (int i = 0; i < capacidade + reserva; i++)
            if (!livre(i)) tamanho++;
        return tamanho;
    }

    @Override
    public String toString() { return percorrer(); }

    @Override
    public String percorrer() {
        String conteudo = "";
        for (int i = 0; i < capacidade + reserva; i++) {
            if (i == capacidade) conteudo += "--- reserva ---\n";
            conteudo += "Posição[" + i + "]: ";
            conteudo += livre(i) ? "vazia\n" : tabelaHash[i] + "\n";
        }
        return conteudo;
    }
}