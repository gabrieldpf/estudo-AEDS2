// MOLDE OLHO TUDO
public boolean vazia() {
    for (int i = 0; i < tamanho; i++)
        for (int j = 0; j < tabela[i].length; j++)
            if (tabela[i][j] != null && !tabela[i][j].isRemovida())
                return false;                  // achou uma valida: NAO esta vazia
    return true;                               // varreu tudo: esta vazia
}

public int qtdeEntradas() {
    int soma = 0;
    for (int i = 0; i < tamanho; i++)
        for (int j = 0; j < tabela[i].length; j++) {
            Entrada<K, V> e = tabela[i][j];            // dois indices: linha e coluna
            if (e != null && !e.isRemovida())
                soma++;
        }
    return soma;
}

public int qtdeRemovidas() {
    int soma = 0;
    for (int i = 0; i < tamanho; i++)
        for (int j = 0; j < tabela[i].length; j++)
            if (tabela[i][j] != null && tabela[i][j].isRemovida())
                soma++;
    return soma;
}

public int qtdeVagasLivres() {
    int soma = 0;
    for (int i = 0; i < tamanho; i++)
        for (int j = 0; j < tabela[i].length; j++)
            if (tabela[i][j] == null || tabela[i][j].isRemovida())
                soma++;
    return soma;
}

public double fatorDeCarga() {
    int total = 0;                                     // total de vagas (linhas x colunas)
    for (int i = 0; i < tamanho; i++)
        total += tabela[i].length;
    return (double) qtdeEntradas() / total;            // (double) evita divisao inteira
}

// linhas sem nenhuma entrada valida
public int qtdeLinhasVazias() {
    int total = 0;
    for (int i = 0; i < tamanho; i++) {
        boolean vazia = true;
        for (int j = 0; j < tabela[i].length; j++)
            if (tabela[i][j] != null && !tabela[i][j].isRemovida())
                vazia = false;
        if (vazia)
            total++;
    }
    return total;
}

// linhas sem nenhuma vaga livre
public int qtdeBucketsCheios() {
    int total = 0;
    for (int i = 0; i < tamanho; i++) {
        boolean cheia = true;
        for (int j = 0; j < tabela[i].length; j++)
            if (tabela[i][j] == null || tabela[i][j].isRemovida())
                cheia = false;
        if (cheia)
            total++;
    }
    return total;
}

// indice da linha com mais entradas validas (empate: a primeira)
public int linhaMaisCheia() {
    int melhorLinha = 0;
    int maior = -1;
    for (int i = 0; i < tamanho; i++) {
        int cont = 0;
        for (int j = 0; j < tabela[i].length; j++)
            if (tabela[i][j] != null && !tabela[i][j].isRemovida())
                cont++;
        if (cont > maior) {                            // '>' estrito: empate fica com a 1a
            maior = cont;
            melhorLinha = i;
        }
    }
    return melhorLinha;
}

// Colisao: entrada valida fora da coluna 0 (aproximacao: remocoes e reinsercoes
// podem fazer uma entrada que colidiu ocupar a coluna 0 depois)
public int qtdeColisoes() {
    int total = 0;
    for (int i = 0; i < tamanho; i++)
        for (int j = 1; j < tabela[i].length; j++)     // comeca em 1
            if (tabela[i][j] != null && !tabela[i][j].isRemovida())
                total++;
    return total;
}

// Versao pelo estado atual: em cada linha, validas - 1 (a primeira nao colidiu)
public int qtdeColisoesPorLinha() {
    int total = 0;
    for (int i = 0; i < tamanho; i++) {
        int cont = 0;
        for (int j = 0; j < tabela[i].length; j++)
            if (tabela[i][j] != null && !tabela[i][j].isRemovida())
                cont++;
        if (cont > 1)
            total += cont - 1;
    }
    return total;
}

// BUSCA POR VALOR 
public boolean contemValor(V valor) {
    for (int i = 0; i < tamanho; i++)
        for (int j = 0; j < tabela[i].length; j++) {
            Entrada<K, V> e = tabela[i][j];
            if (e != null && !e.isRemovida() && e.getValor().equals(valor))
                return true;
        }
    return false;
}

public int contarValor(V valor) {
    int total = 0;
    for (int i = 0; i < tamanho; i++)
        for (int j = 0; j < tabela[i].length; j++) {
            Entrada<K, V> e = tabela[i][j];
            if (e != null && !e.isRemovida() && e.getValor().equals(valor))
                total++;
        }
    return total;
}

// Se Lista<E> tem inserir(item, pos) e getTamanho():
public Lista<K> obterTodasChaves() {
    Lista<K> chaves = new Lista<>();
    for (int i = 0; i < tamanho; i++)
        for (int j = 0; j < tabela[i].length; j++)
            if (tabela[i][j] != null && !tabela[i][j].isRemovida())
                chaves.inserir(tabela[i][j].getChave(), chaves.getTamanho());
    return chaves;
}

public Lista<K> contemDuplicatas(V valor) {
    Lista<K> chaves = new Lista<>();
    for (int i = 0; i < tamanho; i++)
        for (int j = 0; j < tabela[i].length; j++) {
            Entrada<K, V> e = tabela[i][j];
            if (e != null && !e.isRemovida() && e.getValor().equals(valor))
                chaves.inserir(e.getChave(), chaves.getTamanho());
        }
    return chaves;
}

// BUSCA POR CHAVES
public boolean contemChave(K chave) {
    return localizarColuna(funcaoHash(chave), chave) != -1;
}

public int colunaDe(K chave) {
    return localizarColuna(funcaoHash(chave), chave);      // -1 se nao existir
}

public int linhaDe(K chave) {
    int linha = funcaoHash(chave);
    return localizarColuna(linha, chave) == -1 ? -1 : linha;
}

// Troca so o valor; qtdeEntradas() nao muda. Versao SEM helper:
public void substituir(K chave, V novoValor) {
    int linha = funcaoHash(chave);                         // so esta linha importa
    for (int j = 0; j < tabela[linha].length; j++) {
        Entrada<K, V> e = tabela[linha][j];
        if (e != null && !e.isRemovida() && e.getChave().equals(chave)) {
            e.setValor(novoValor);
            return;
        }
    }
    throw new NoSuchElementException("Item nao encontrado!");
}

// REORGANIZAR
// Em cada linha: empurra as validas para as primeiras colunas, descarta as
// removidas, mantem a ordem. Dois indices: um LE (j), um ESCREVE (escreve).
public void compactarLinhas() {
    for (int i = 0; i < tamanho; i++) {
        int escreve = 0;
        for (int j = 0; j < tabela[i].length; j++) {
            Entrada<K, V> e = tabela[i][j];
            if (e != null && !e.isRemovida()) {
                tabela[i][escreve] = e;                    // move para a frente
                escreve++;
            }
        }
        for (int k = escreve; k < tabela[i].length; k++)
            tabela[i][k] = null;                           // limpa o que sobrou
    }
}

// Remove da original quem NAO atende; devolve nova tabela com MESMAS linhas e colunas.
public TabelaHash<K, V> removerQuemNaoAtende(Predicate<V> condicao) {
    TabelaHash<K, V> removidos = new TabelaHash<>(tamanho, tabela[0].length);

    for (int i = 0; i < tamanho; i++) {
        for (int j = 0; j < tabela[i].length; j++) {
            Entrada<K, V> e = tabela[i][j];
            // existe E vale E NAO atende
            if (e != null && !e.isRemovida() && !condicao.test(e.getValor())) {
                removidos.inserir(e.getChave(), e.getValor());    // vai para a nova
                e.setRemovida(true);                              // sai da original
            }
        }
    }
    return removidos;
}

// Novo numero de LINHAS (colunas continuam as mesmas). funcaoHash usa `tamanho`,
// entao ele e atualizado ANTES de reinserir.
@SuppressWarnings("unchecked")
public void redimensionar(int novasLinhas) {
    int colunas = tabela[0].length;                // guarda ANTES de trocar a matriz
    Entrada<K, V>[][] antiga = tabela;
    tabela = (Entrada<K, V>[][]) new Entrada[novasLinhas][colunas];
    tamanho = novasLinhas;                         // ANTES do laco

    for (int i = 0; i < antiga.length; i++)        // le a matriz ANTIGA
        for (int j = 0; j < antiga[i].length; j++)
            if (antiga[i][j] != null && !antiga[i][j].isRemovida())
                inserir(antiga[i][j].getChave(), antiga[i][j].getValor());
}
// Pode lancar "Bucket cheio!" se muitas chaves cairem na mesma linha.
// Por que nao basta copiar a matriz? A linha depende de `tamanho` (% tamanho).