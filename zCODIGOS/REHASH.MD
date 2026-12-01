
//MOLDE "OLHO TUDO"

// Quantas posicoes estao marcadas como removidas
public int qtdeRemovidas() {
    int soma = 0;
    for (int i = 0; i < capacidade; i++) {
        if (tabelaHash[i] != null && tabelaHash[i].isRemovida())
            soma++;
    }
    return soma;
}

// Entradas validas / capacidade
public double fatorDeCarga() {
    int validas = 0;
    for (int i = 0; i < capacidade; i++) {
        if (tabelaHash[i] != null && !tabelaHash[i].isRemovida())
            validas++;
    }
    return (double) validas / capacidade;      // (double) evita divisao inteira
}

// Busca por VALOR: nao tem chave, entao nao usa funcaoHash. Varre tudo.
public boolean contemValor(V valor) {
    for (int i = 0; i < capacidade; i++) {
        Entrada<K, V> e = tabelaHash[i];
        if (e != null && !e.isRemovida() && e.getValor().equals(valor))
            return true;
    }
    return false;
}

// Colisao: entrada valida fora da posicao ideal (tentativa 0).
// i = onde ESTA; posicaoIdeal = onde QUERIA estar.
public int qtdeColisoes() {
    int total = 0;
    for (int i = 0; i < capacidade; i++) {
        Entrada<K, V> e = tabelaHash[i];
        if (e != null && !e.isRemovida()) {
            int posicaoIdeal = funcaoHash(e.getChave(), 0);
            if (posicaoIdeal != i)
                total++;
        }
    }
    return total;
}

//MOLDE SEI A CHAVE 
public boolean contemChave(K chave) {
    int tentativas = 0;
    int posicao = funcaoHash(chave, tentativas);

    while (tentativas < capacidade) {
        if (tabelaHash[posicao] == null)
            return false;                                   // nunca usada: nao existe

        if (tabelaHash[posicao].getChave().equals(chave) && !tabelaHash[posicao].isRemovida())
            return true;                                    // achou e esta valida

        tentativas++;
        posicao = funcaoHash(chave, tentativas);            // recalcula e GUARDA
    }
    return false;
}

public int posicaoDe(K chave) {
    int tentativas = 0;
    int posicao = funcaoHash(chave, tentativas);

    while (tentativas < capacidade) {
        if (tabelaHash[posicao] == null)
            return -1;

        if (tabelaHash[posicao].getChave().equals(chave) && !tabelaHash[posicao].isRemovida())
            return posicao;

        tentativas++;
        posicao = funcaoHash(chave, tentativas);
    }
    return -1;
}

// Troca so o valor; a entrada nao sai do lugar, entao tamanho() nao muda.
public void substituir(K chave, V novoValor) {
    int tentativas = 0;
    int posicao = funcaoHash(chave, tentativas);

    while (tentativas < capacidade) {
        if (tabelaHash[posicao] == null)
            throw new NoSuchElementException("Item nao encontrado!");

        if (tabelaHash[posicao].getChave().equals(chave) && !tabelaHash[posicao].isRemovida()) {
            tabelaHash[posicao].setValor(novoValor);
            return;
        }

        tentativas++;
        posicao = funcaoHash(chave, tentativas);
    }
    throw new NoSuchElementException("Item nao encontrado!");
}
//REORGANIZO
// Descarta removidas e reposiciona as validas.
@SuppressWarnings("unchecked")
private void restaurar() {
    Entrada<K, V>[] antiga = tabelaHash;
    tabelaHash = (Entrada<K, V>[]) new Entrada[capacidade];   // troca ANTES de reinserir

    for (int i = 0; i < capacidade; i++) {
        if (antiga[i] != null && !antiga[i].isRemovida())
            inserir(antiga[i].getChave(), antiga[i].getValor());
    }
}

// Remove da original quem NAO atende; devolve nova tabela com os removidos.
public TabelaHash<K, V> removerQuemNaoAtende(Predicate<V> condicao) {
    TabelaHash<K, V> removidos = new TabelaHash<>(capacidade);   // CAPACIDADE, nao tamanho()

    for (int i = 0; i < capacidade; i++) {
        Entrada<K, V> e = tabelaHash[i];

        // existe E ainda vale E NAO atende
        if (e != null && !e.isRemovida() && !condicao.test(e.getValor())) {
            removidos.inserir(e.getChave(), e.getValor());
            e.setRemovida(true);
        }
    }
    restaurar();            // UMA vez, no final
    return removidos;
}

// capacidade e atualizada ANTES de reinserir: inserir() usa funcaoHash (% capacidade).
@SuppressWarnings("unchecked")
public void redimensionar(int novaCapacidade) {
    if (novaCapacidade < tamanho())
        throw new IllegalArgumentException("A nova capacidade nao comporta os itens atuais.");

    Entrada<K, V>[] antiga = tabelaHash;
    tabelaHash = (Entrada<K, V>[]) new Entrada[novaCapacidade];
    capacidade = novaCapacidade;                 // ANTES do laco

    for (int i = 0; i < antiga.length; i++) {    // le o vetor ANTIGO
        if (antiga[i] != null && !antiga[i].isRemovida())
            inserir(antiga[i].getChave(), antiga[i].getValor());
    }
}
// Por que nao basta copiar o vetor? Porque a posicao depende da capacidade
// (hashCode % capacidade): outra capacidade = outra posicao. Tem que reinserir.



//REHASH QUADRÁTICO
private int contarTentativas(K chave) {
    int tentativas = 0;
    int pos = funcaoHash(chave, tentativas);

    while (tentativas < capacidade) {
        if (tabelaHash[pos] != null && tabelaHash[pos].getChave().equals(chave)
                && !tabelaHash[pos].isRemovida())
            return tentativas;

        tentativas++;
        pos = funcaoHash(chave, tentativas);
    }
    return -1;
}

public int maiorNumeroDeTentativas() {
    int maiorTent = 0;
    for (int i = 0; i < capacidade; i++) {
        if (tabelaHash[i] != null && !tabelaHash[i].isRemovida()) {
            int t = contarTentativas(tabelaHash[i].getChave());
            if (t > maiorTent)
                maiorTent = t;
        }
    }
    return maiorTent;
}