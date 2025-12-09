package auxiliares;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Clase para listas doblemente ligadas
 * Esta estructura de datos nos deja guardar elementos en nodos que se conectan
 * entre sí, hacia adelante y hacia atrás.
 *
 * @param <T> El tipo de elemento que guardará la lista.
 */
public class ListaDoblementeLigada<T> implements Lista<T> {

  private class Nodo {
    public T elemento;
    public Nodo siguiente;
    public Nodo anterior;

    public Nodo(T e) {
      this.elemento = e;
    }
  }

  private class IteradorDoubleLinkedList implements Iterator<T> {
    public Nodo anterior;
    public Nodo siguiente;

    public IteradorDoubleLinkedList() {
      siguiente = cabeza;
    }

    @Override
    public boolean hasNext() {
      return siguiente != null;
    }

    @Override
    public T next() {
      if (siguiente == null) {
        throw new NoSuchElementException("El elemento es null");
      }
      anterior = siguiente;
      siguiente = siguiente.siguiente;
      return anterior.elemento;
    }
  }

  private Nodo cabeza;
  private Nodo rabo;
  private int longitud;

  @Override
  public Iterator<T> iterator() {
    return new IteradorDoubleLinkedList();
  }

  public ListaDoblementeLigada(){
    this.cabeza = null;
    this.rabo = null;
    this.longitud = 0;
  }

  /**
   * Este método se encarga de meter un nuevo elemento al inicio de la lista.
   * Es útil cuando quieres que lo más nuevo quede hasta arriba.
   * @param elemento El elemento que quieres agregar
   */
  @Override
  public void insertar(T elemento) throws IllegalArgumentException {
    if (elemento == null) {
      throw new IllegalArgumentException("No puedes insertar un elemento nulo");
    }

    Nodo nuevoNodo = new Nodo(elemento);
    if ( cabeza == null ) {
      cabeza = nuevoNodo;
      rabo = nuevoNodo;
    } else {
      cabeza.anterior = nuevoNodo;
      nuevoNodo.siguiente = cabeza;
      cabeza = nuevoNodo;
    }
    longitud++;
  }

  /**
   * Elimina la primera vez que aparece un elemento en la lista.
   * Lo busca y si lo encuentra, lo saca.
   * @param elemento El elemento a eliminar.
   */
  public void eliminar(T elemento){
    if (cabeza == null || elemento == null) {
      return;
    }

    Nodo actual = cabeza;
    while (actual != null && !actual.elemento.equals(elemento))
    {
      actual = actual.siguiente;
    }

    if (actual == null) {
      return;
    }

    if (longitud == 1) {
      cabeza = null;
      rabo = null;
    } else if (actual == cabeza) {
      cabeza = cabeza.siguiente;
      cabeza.anterior = null;
    } else if (actual == rabo) {
      rabo = rabo.anterior;
      rabo.siguiente = null;
    } else {
      actual.anterior.siguiente = actual.siguiente;
      actual.siguiente.anterior = actual.anterior;
    }
    longitud--;
  }

  /**
   * Nos dice si un elemento ya está en la lista o no.
   * Devuelve true si sí está, y false si no.
   * @param elemento El elemento a buscar.
   * @return un booleano, true si lo encuentra, false si no.
   */
  @Override
  public boolean buscar(T elemento) {
    Nodo temporal = cabeza;
    while (temporal != null) {
      if (temporal.elemento.equals(elemento)) {
        return true;
      }
      temporal = temporal.siguiente;
    }
    return false;
  }

  /**
   * Elimina un elemento basándose en su posición (índice).
   * Cuidado, el primer elemento es el índice 0.
   * @param i la posicion del elemento a quitar
   */
  @Override
  public void eliminar(int i) {
    if (i < 0 || i >= longitud) {
      return;
    }

    if (longitud == 1) {
      cabeza = null;
      rabo = null;
    } else if (i == 0) {
      cabeza = cabeza.siguiente;
      cabeza.anterior = null;
    } else if (i == longitud - 1) {
      rabo = rabo.anterior;
      rabo.siguiente = null;
    } else {
      Nodo nodoParaBorrar = accederNodo(i);
      nodoParaBorrar.anterior.siguiente = nodoParaBorrar.siguiente;
      nodoParaBorrar.siguiente.anterior = nodoParaBorrar.anterior;
    }
    longitud--;
  }

  /**
   * Te da el elemento que está en una posición específica.
   * @param i el índice del elemento que quieres.
   * @return el elemento en esa posicion.
   */
  @Override
  public T acceder(int i) throws IllegalArgumentException {
    if (i < 0 || i >= longitud) {
      throw new IllegalArgumentException("El indice está fuera del rango");
    }
    Nodo nodoBuscado = accederNodo(i);
    return nodoBuscado.elemento;
  }

  /**
   * Te regresa el índice de un elemento.
   * Si el elemento está repetido, te da el del primero que encuentra.
   * @param elemento el elemento del que quieres saber el índice.
   * @return el índice (un entero). si no lo encuentra, -1.
   */
  public int devolverIndiceElemento(T elemento) throws IllegalArgumentException{
    if (elemento == null) throw new IllegalArgumentException("No se permite buscar nulos");

    Nodo actual = cabeza;
    int indice = 0;
    while(actual != null) {
      if (actual.elemento.equals(elemento)) {
        return indice;
      }
      actual = actual.siguiente;
      indice++;
    }
    return -1;
  }

  /**
   * Para saber cuántos elementos hay en la lista.
   * @return el tamaño de la lista.
   */
  public int darLongitud(){
    return this.longitud;
  }

  /**
   * Agrega un elemento pero hasta el final de la lista.
   * @param elemento El elemento que quieres agregar.
   */
  public void insertarFinal(T elemento) throws IllegalArgumentException {
    if (elemento == null) {
      throw new IllegalArgumentException("No puedes meter elementos nulos");
    }

    Nodo nuevo = new Nodo(elemento);

    if ( rabo == null )
    {
      cabeza = nuevo;
      rabo = nuevo;
    } else {
      rabo.siguiente = nuevo;
      nuevo.anterior = rabo;
      rabo = nuevo;
    }

    longitud = longitud + 1;
  }

  /**
   * Crea una lista nueva pero con todos los elementos al revés.
   * La lista original no se modifica.
   * @return una nueva lista que es la reversa de la original.
   */
  public ListaDoblementeLigada<T> reversa(){
    ListaDoblementeLigada<T> listaAlReves = new ListaDoblementeLigada<>();
    Nodo actual = this.cabeza;

    while (actual != null) {
      listaAlReves.insertar(actual.elemento);
      actual = actual.siguiente;
    }
    return listaAlReves;
  }

  /**
   * Método privado para llegar a un nodo por su índice.
   * Está optimizado para buscar desde el inicio o el final,
   * lo que sea más corto.
   * @param i el índice del nodo
   * @return el nodo en esa posicion
   */
  private Nodo accederNodo(int i) {
    if (i < 0 || i >= longitud) {
      return null;
    }

    Nodo nodoActual;

    if (i < longitud / 2) {
      nodoActual = cabeza;
      for (int j = 0; j < i; j++) {
        nodoActual = nodoActual.siguiente;
      }
    } else {
      nodoActual = rabo;
      for (int j = longitud - 1; j > i; j--) {
        nodoActual = nodoActual.anterior;
      }
    }
    return nodoActual;
  }

  public String toString(){
    String s = "[";
    Nodo iterador = cabeza;
    while(iterador != null){
      s += iterador.elemento;
      if(iterador.siguiente != null){
        s += ",";
      }
      iterador = iterador.siguiente;
    }
    s += "]";
    return s;
  }
}