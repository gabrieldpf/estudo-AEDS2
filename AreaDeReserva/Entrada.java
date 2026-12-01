package AreaDeReserva;
import java.util.Objects;

public class Entrada<K, V> {

    private final K chave;
    private V valor;
    private boolean removida;              // atributo: sem ele os métodos abaixo ficam vermelhos

    public Entrada(K chave, V item) {
        this.chave = chave;
        this.valor = item;
        this.removida = false;             // toda entrada nasce válida
    }

    public K getChave() { return chave; }
    public V getValor() { return valor; }
    public void setValor(V valor) { this.valor = valor; }

    public boolean isRemovida() { return removida; }
    public void setRemovida(boolean removida) { this.removida = removida; }

    @Override
    public boolean equals(Object outroObjeto) {
        Entrada<?, ?> outraEntrada;

        if (this == outroObjeto) return true;
        else if (outroObjeto == null || !(outroObjeto.getClass() == this.getClass())) return false;
        else {
            outraEntrada = (Entrada<?, ?>) outroObjeto;
            return (outraEntrada.getChave().equals(this.chave));
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(chave);
    }

    @Override
    public String toString() {
        return (chave + "-->" + valor);
    }
}