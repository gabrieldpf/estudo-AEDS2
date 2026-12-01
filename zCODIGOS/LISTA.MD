// CONTAGEM SIMPLES
public boolean vazia() {
    for (int i = 0; i < capacidade; i++) {
        if (!tabelaHash[i].vazia())
            return false;            // achou lista com elemento
    }
    return true;
}

public int qtdePosicoesVazias() {
    int total = 0;
    for (int i = 0; i < capacidade; i++) {
        if (tabelaHash[i].vazia())
            total++;
    }
    return total;
}

public int tamanhoMaiorLista() {
    int maior = 0;                   // guarda um NUMERO
    for (int i = 0; i < capacidade; i++) {
        if (tabelaHash[i].getTamanho() > maior)
            maior = tabelaHash[i].getTamanho();
    }
    return maior;                    // devolve a variavel, nunca o i
}

//VOLTA COMPLETA
Lista<Entrada<K, V>> lista = tabelaHash[i];
int n = lista.getTamanho();                   // guarda ANTES de mexer
for (int j = 0; j < n; j++) {
    Entrada<K, V> e = lista.remover(0);       // 1) tira da frente
    // 2) USA o e
    lista.inserir(e, lista.getTamanho());     // 3) devolve ao fim (SEMPRE)
}


public boolean contemValor(V valor) {
    boolean achou = false;
    for (int i = 0; i < capacidade; i++) {
        Lista<Entrada<K, V>> lista = tabelaHash[i];
        int n = lista.getTamanho();

        for (int j = 0; j < n; j++) {
            Entrada<K, V> e = lista.remover(0);
            if (e.getItem().equals(valor))
                achou = true;                         // marca, NAO da return
            lista.inserir(e, lista.getTamanho());
        }
    }
    return achou;
}

public Lista<K> obterTodasChaves() {
    Lista<K> chaves = new Lista<>();                  // lista NOVA (devolvida)
    for (int i = 0; i < capacidade; i++) {
        Lista<Entrada<K, V>> lista = tabelaHash[i];   // lista da posicao (restaurada)
        int n = lista.getTamanho();

        for (int j = 0; j < n; j++) {
            Entrada<K, V> e = lista.remover(0);
            chaves.inserir(e.getChave(), chaves.getTamanho());
            lista.inserir(e, lista.getTamanho());
        }
    }
    return chaves;
}

public Lista<K> contemDuplicatas(V valor) {
    Lista<K> chaves = new Lista<>();
    for (int i = 0; i < capacidade; i++) {
        Lista<Entrada<K, V>> lista = tabelaHash[i];
        int n = lista.getTamanho();

        for (int j = 0; j < n; j++) {
            Entrada<K, V> e = lista.remover(0);
            if (e.getItem().equals(valor))
                chaves.inserir(e.getChave(), chaves.getTamanho());
            lista.inserir(e, lista.getTamanho());     // SEMPRE, fora do if
        }
    }
    return chaves;
}

// Quem atende volta ao fim da original; quem NAO atende vai para a nova.
public TabelaHash<K, V> removerQuemNaoAtende(Predicate<V> condicao) {
    TabelaHash<K, V> removidos = new TabelaHash<>(capacidade);   // mesma CAPACIDADE

    for (int i = 0; i < capacidade; i++) {
        Lista<Entrada<K, V>> lista = tabelaHash[i];
        int n = lista.getTamanho();

        for (int j = 0; j < n; j++) {
            Entrada<K, V> e = lista.remover(0);
            if (condicao.test(e.getItem()))
                lista.inserir(e, lista.getTamanho());              // atende: fica
            else
                removidos.inserir(e.getChave(), e.getItem());      // nao atende: sai
        }
    }
    return removidos;
}