package auxiliares;
import java.util.NoSuchElementException;

/**
 * Implementación de una Pila (Stack) genérica utilizando una estructura de nodos enlazados.
 * Sigue un comportamiento LIFO (Last-In, First-Out).
 * @param <T> El tipo de elementos que se almacenarán en la pila.
 */
public class Pila<T> implements PiCoLa<T> {

    private class Nodo {
        public T elemento;
        public Nodo siguiente;

        public Nodo(T elemento) {
            this.elemento = elemento;
            this.siguiente = null;
        }
    }

    private Nodo tope;
    private int tamanio;

    public Pila() {
        this.tope = null;
        this.tamanio = 0;
    }

    /**
     * Agrega un elemento en el tope de la pila.
     * @param elemento el elemento a ser añadido.
     */
    @Override
    public void meter(T elemento) {
        if (elemento == null) {
            throw new IllegalArgumentException("No se pueden insertar elementos nulos.");
        }
        Nodo nuevoNodo = new Nodo(elemento);
        nuevoNodo.siguiente = this.tope;
        this.tope = nuevoNodo;
        this.tamanio++;
    }

    /**
     * Elimina y devuelve el elemento que se encuentra en el tope de la pila.
     * @return el elemento que fue eliminado del tope.
     * @throws NoSuchElementException si la pila está vacía.
     */
    @Override
    public T sacar() {
        if (this.estaVacia()) {
            throw new NoSuchElementException("No se puede sacar un elemento de una pila vacía.");
        }
        T elementoSacado = this.tope.elemento;
        this.tope = this.tope.siguiente;
        this.tamanio--;
        return elementoSacado;
    }

    /**
     * Devuelve el elemento en el tope de la pila sin eliminarlo.
     * @return el elemento actual en el tope.
     * @throws NoSuchElementException si la pila está vacía.
     */
    @Override
    public T mira() {
        if (this.estaVacia()) {
            throw new NoSuchElementException("La pila está vacía.");
        }
        return this.tope.elemento;
    }

    /**
     * Verifica si la pila no contiene elementos.
     * @return true si la pila está vacía, false en caso contrario.
     */
    @Override
    public boolean estaVacia() {
        return this.tamanio == 0;
    }

    /**
     * Devuelve el número de elementos que contiene la pila.
     * @return el tamaño actual de la pila.
     */
    @Override
    public int devolverTamanio() {
        return this.tamanio;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()){
            return false;
        }
        @SuppressWarnings("unchecked") Pila<T> m = (Pila<T>)o;
        Nodo n1 = this.tope;
        Nodo n2 = m.tope;
        while (n1 !=null && n2 != null){
            if (!n1.elemento.equals(n2.elemento))
                return false;
            n1 = n1.siguiente;
            n2 = n2.siguiente;
        }
        return (n1 == null && n2 == null);
    }

    @Override
    public String toString() {
        String resultado = "[";
        Nodo actual = tope;

        while (actual != null) {
            resultado += actual.elemento;
            if (actual.siguiente != null) {
                resultado += ", ";
            }
            actual = actual.siguiente;
        }

        resultado += "]";
        return resultado;
    }

}