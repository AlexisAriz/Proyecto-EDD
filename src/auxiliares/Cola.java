package auxiliares;
import java.util.NoSuchElementException;

/**
 * Implementación de una Cola (Queue) genérica utilizando una estructura de nodos enlazados.
 * Sigue un comportamiento FIFO (First-In, First-Out).
 * @param <T> El tipo de elementos que se almacenarán en la cola.
 */
public class Cola<T> implements PiCoLa<T> {

    private class Nodo {
        public T elemento;
        public Nodo siguiente;

        public Nodo(T elemento) {
            this.elemento = elemento;
            this.siguiente = null;
        }
    }

    private Nodo frente;
    private Nodo rabo;
    private int tamanio;

    public Cola() {
        this.frente = null;
        this.rabo = null;
        this.tamanio = 0;
    }

    /**
     * Agrega un elemento al final de la cola.
     * @param elemento el elemento a ser añadido.
     */
    @Override
    public void meter(T elemento) {
        if (elemento == null) {
            throw new IllegalArgumentException("No se pueden insertar elementos nulos.");
        }
        Nodo nuevoNodo = new Nodo(elemento);
        if (this.estaVacia()) {
            this.frente = nuevoNodo;
            this.rabo = nuevoNodo;
        } else {
            this.rabo.siguiente = nuevoNodo;
            this.rabo = nuevoNodo;
        }
        this.tamanio++;
    }

    /**
     * Elimina y devuelve el elemento que se encuentra al frente de la cola.
     * @return el elemento que fue eliminado del frente.
     * @throws NoSuchElementException si la cola está vacía.
     */
    @Override
    public T sacar() {
        if (this.estaVacia()) {
            throw new NoSuchElementException("No se puede sacar un elemento de una cola vacía.");
        }
        T elementoSacado = this.frente.elemento;
        this.frente = this.frente.siguiente;
        this.tamanio--;
        if (this.frente == null) {
            this.rabo = null;
        }
        return elementoSacado;
    }

    /**
     * Devuelve el elemento al frente de la cola sin eliminarlo.
     * @return el elemento actual en el frente.
     * @throws NoSuchElementException si la cola está vacía.
     */
    @Override
    public T mira() {
        if (this.estaVacia()) {
            throw new NoSuchElementException("La cola está vacía.");
        }
        return this.frente.elemento;
    }

    /**
     * Verifica si la cola no contiene elementos.
     * @return true si la cola está vacía, false en caso contrario.
     */
    @Override
    public boolean estaVacia() {
        return this.tamanio == 0;
    }

    /**
     * Devuelve el número de elementos que contiene la cola.
     * @return el tamaño actual de la cola.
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
        @SuppressWarnings("unchecked") Cola<T> otra = (Cola<T>)o;
        if (this.tamanio != otra.tamanio) {
            return false;
        }
        Nodo actualThis = this.frente;
        Nodo actualOtra = otra.frente;
        while (actualThis != null){
            if (!actualThis.elemento.equals(actualOtra.elemento))
                return false;
            actualThis = actualThis.siguiente;
            actualOtra = actualOtra.siguiente;
        }
        return true;
    }

    @Override
    public String toString() {
        if (estaVacia()) {
            return "[]";
        }
        String resultado = "[";
        Nodo actual = frente;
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