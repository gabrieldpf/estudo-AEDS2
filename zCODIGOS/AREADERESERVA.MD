// MOLDE OLHO TUDO
public int qtdeNaPrincipal() {
    int soma = 0;
    for (int i = 0; i < areaUtil; i++)
        if (tabelaHash[i] != null && !tabelaHash[i].isRemovida())
            soma++;
    return soma;
}

public int qtdeNaReserva() {
    int soma = 0;
    for (int i = areaUtil; i < areaUtil + reserva; i++)
        if (tabelaHash[i] != null && !tabelaHash[i].isRemovida())
            soma++;
    return soma;
}

// Colisoes = entradas validas na reserva (so vao para la se a ideal estava ocupada)
public int qtdeColisoes() {
    return qtdeNaReserva();
}

public int qtdeRemovidas() {
    int soma = 0;
    for (int i = 0; i < areaUtil + reserva; i++)
        if (tabelaHash[i] != null && tabelaHash[i].isRemovida())
            soma++;
    return soma;
}

public int qtdeVagasLivresNaReserva() {
    int soma = 0;
    for (int i = areaUtil; i < areaUtil + reserva; i++)
        if (livre(i))
            soma++;
    return soma;
}

public boolean reservaCheia() {
    return qtdeVagasLivresNaReserva() == 0;
}

public double fatorDeCarga() {
    return (double) (qtdeNaPrincipal() + qtdeNaReserva()) / (areaUtil + reserva);
}

// Quantas posicoes da principal ja tem colisao "pendurada" na reserva:
// quantas entradas da reserva tem a mesma posicao ideal de uma entrada valida da principal
public int qtdePosicoesComColisao() {
    int total = 0;
    for (int p = 0; p < areaUtil; p++) {
        boolean achou = false;
        for (int i = areaUtil; i < areaUtil + reserva && !achou; i++)
            if (tabelaHash[i] != null && !tabelaHash[i].isRemovida()
                    && funcaoHash(tabelaHash[i].getChave()) == p)
                achou = true;
        if (achou)
            total++;
    }
    return total;
}



// BUSCA POR VALOR
public boolean contemValor(V valor) {
    for (int i = 0; i < areaUtil + reserva; i++)
        if (tabelaHash[i] != null && !tabelaHash[i].isRemovida()
                && tabelaHash[i].getValor().equals(valor))
            return true;
    return false;
}

// quantas entradas validas tem esse valor
public int contarValor(V valor) {
    int total = 0;
    for (int i = 0; i < areaUtil + reserva; i++)
        if (tabelaHash[i] != null && !tabelaHash[i].isRemovida()
                && tabelaHash[i].getValor().equals(valor))
            total++;
    return total;
}

// Se Lista<E> tem inserir(item, pos) e getTamanho(): todas as chaves validas
public Lista<K> obterTodasChaves() {
    Lista<K> chaves = new Lista<>();
    for (int i = 0; i < areaUtil + reserva; i++)
        if (tabelaHash[i] != null && !tabelaHash[i].isRemovida())
            chaves.inserir(tabelaHash[i].getChave(), chaves.getTamanho());
    return chaves;
}

// chaves que tem esse valor (duplicatas)
public Lista<K> contemDuplicatas(V valor) {
    Lista<K> chaves = new Lista<>();
    for (int i = 0; i < areaUtil + reserva; i++)
        if (tabelaHash[i] != null && !tabelaHash[i].isRemovida()
                && tabelaHash[i].getValor().equals(valor))
            chaves.inserir(tabelaHash[i].getChave(), chaves.getTamanho());
    return chaves;
}


//BUSCA POR CHAVE
public boolean contemChave(K chave) {
    return localizar(chave) != -1;
}

public int posicaoDe(K chave) {
    return localizar(chave);                 // -1 se nao existir
}

public boolean estaNaReserva(K chave) {
    return localizar(chave) >= areaUtil;     // false tambem se nao existir (-1)
}

// Troca so o valor; tamanho nao muda. Versao SEM helper:
public void substituir(K chave, V novoValor) {
    int pos = funcaoHash(chave);
    if (tabelaHash[pos] != null && !tabelaHash[pos].isRemovida()
            && tabelaHash[pos].getChave().equals(chave)) {
        tabelaHash[pos].setValor(novoValor);
        return;
    }
    for (int i = areaUtil; i < areaUtil + reserva; i++) {
        if (tabelaHash[i] != null && !tabelaHash[i].isRemovida()
                && tabelaHash[i].getChave().equals(chave)) {
            tabelaHash[i].setValor(novoValor);
            return;
        }
    }
    throw new NoSuchElementException("Item nao encontrado!");
}

// REORGANIZAR
// Descarta removidas da reserva e DEVOLVE a principal quem puder.
private void compactarReserva() {
    for (int i = areaUtil; i < areaUtil + reserva; i++) {
        if (tabelaHash[i] != null) {
            if (tabelaHash[i].isRemovida()) {
                tabelaHash[i] = null;                              // descarta a removida
            } else {
                int pos = funcaoHash(tabelaHash[i].getChave());    // posicao ideal
                if (tabelaHash[pos] == null || tabelaHash[pos].isRemovida()) {
                    tabelaHash[pos] = tabelaHash[i];               // MOVE a entrada
                    tabelaHash[i] = null;                          // libera a vaga
                }
                // senao: principal ocupada, a entrada continua na reserva
            }
        }
    }
}

// Reinsere tudo em vetor novo (mesmas dimensoes): limpa todas as marcacoes.
@SuppressWarnings("unchecked")
private void restaurar() {
    Entrada<K, V>[] antiga = tabelaHash;
    tabelaHash = (Entrada<K, V>[]) new Entrada[areaUtil + reserva];   // troca ANTES de reinserir

    for (int i = 0; i < antiga.length; i++)
        if (antiga[i] != null && !antiga[i].isRemovida())
            inserir(antiga[i].getChave(), antiga[i].getValor());
}

// Remove da original quem NAO atende; devolve nova tabela de mesmo tam com os removidos.
public TabelaHash<K, V> removerQuemNaoAtende(Predicate<V> condicao) {
    TabelaHash<K, V> removidos = new TabelaHash<>(areaUtil + reserva);   // mesmo tam
    for (int i = 0; i < areaUtil + reserva; i++) {
        if (tabelaHash[i] != null && !tabelaHash[i].isRemovida()
                && !condicao.test(tabelaHash[i].getValor())) {
            removidos.inserir(tabelaHash[i].getChave(), tabelaHash[i].getValor());
            tabelaHash[i].setRemovida(true);        // marca na original
        }
    }
    return removidos;
}

// Novo tamanho total: reserva e areaUtil sao RECALCULADOS (areaUtil entra no funcaoHash).
@SuppressWarnings("unchecked")
public void redimensionar(int novoTam) {
    if (novoTam < qtdeNaPrincipal() + qtdeNaReserva())
        throw new IllegalArgumentException("Novo tamanho nao comporta os itens atuais.");

    Entrada<K, V>[] antiga = tabelaHash;
    reserva = (int) (0.1 * novoTam);                // ANTES de reinserir
    areaUtil = novoTam - reserva;
    tabelaHash = (Entrada<K, V>[]) new Entrada[novoTam];

    for (int i = 0; i < antiga.length; i++)         // le o vetor ANTIGO
        if (antiga[i] != null && !antiga[i].isRemovida())
            inserir(antiga[i].getChave(), antiga[i].getValor());
}
