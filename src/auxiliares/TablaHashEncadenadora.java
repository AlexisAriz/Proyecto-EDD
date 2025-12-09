package auxiliares;
import java.lang.reflect.Array;
import java.util.Iterator;
import java.util.NoSuchElementException;


/**
 * Implementación de una Tabla Hash que utiliza el método de 
 * encadenamiento para manejar colisiones.
 *
 * Cada entrada del arreglo principal contiene una referencia a una
 * lista doblemente ligada donde se almacenan todas las entradas
 * (llave-valor) que cayeron en el mismo índice.
 *
 * @param <K> El tipo de las llaves.
 * @param <V> El tipo de los valores.
 */
public class TablaHashEncadenadora<K, V> extends TablaHash<K, V>{

  /* Clase privada para iteradores de TablaHash. */
  private class Iterador {

    /* En qué lista estamos. */
    private int indice;
    /* Iterador auxiliar. */
    private Iterator<Entrada> iterador;

    /* Construye un nuevo iterador, auxiliándose de las listas de la TablaHash. */
    public Iterador() {
      ListaDoblementeLigada<Entrada> listIni = new ListaDoblementeLigada<Entrada>();
      for (int i = 0; i < entradas.length; i++){
        if (entradas[i] != null){
          for (Entrada entrada : entradas[i]){
            listIni.insertar(entrada);
          }
        }
      }
      this.iterador = listIni.iterator();
    }

    /* Nos dice si hay una siguiente entrada. */
    public boolean hasNext() {
      return iterador.hasNext();
    }

    /* Regresa la siguiente entrada. */
    public Entrada siguiente() { 
      return iterador.next();
    }
  }

  /* Clase privada para iteradores de llaves de TablaHash. */
  private class IteradorLlaves extends Iterador implements Iterator<K> {

    /* Construye un nuevo iterador de llaves del TablaHash. */
    public IteradorLlaves() {
      super();
    }

    /* Regresa el siguiente elemento. */
    @Override public K next() {
      return siguiente().llave;
    }
  }

  /* Clase privada para iteradores de valores de una TablaHash. */
  private class IteradorValores extends Iterador implements Iterator<V> {

    /* Construye un nuevo iterador de llaves de la TablaHash. */
    public IteradorValores() {
      super();
    }

    /* Regresa el siguiente elemento. */
    @Override public V next() {
      return siguiente().valor;
    }
  }

  /* Arreglo de listas que representa la tabla hash que utiliza el método de encadenamiento para manejar coliciones. */
  private ListaDoblementeLigada<Entrada>[] entradas;

  /* Truco para crear un arreglo genérico. Es necesario hacerlo así por cómo
     Java implementa sus genéricos; de otra forma obtenemos advertencias del
     compilador. */
  @SuppressWarnings("unchecked")
  private ListaDoblementeLigada<Entrada>[] crearNuevoArreglo(int n) {
    return (ListaDoblementeLigada<Entrada>[])Array.newInstance(ListaDoblementeLigada.class, n);
  }

  /**
   * Construye una TablaHash con una capacidad inicial y dispersor
   * predeterminados.
   */
  public TablaHashEncadenadora() {
    this(MINIMA_CAPACIDAD, (K p) -> p.hashCode());
  }

  /**
   * Construye una TablaHash con una capacidad inicial definida por el
   * usuario, y un dispersor predeterminados.
   * @param capacidad la capacidad a utilizar.
   */
  public TablaHashEncadenadora(int capacidad) {
    this(capacidad, (K p) -> p.hashCode());
  }

  /**
   * Construye una TablaHash con una capacidad inicial predeterminada, y un
   * dispersor definido por el usuario.
   * @param dispersor el dispersor a utilizar.
   */
  public TablaHashEncadenadora(Dispersor<K> dispersor) {
    entradas = crearNuevoArreglo(MINIMA_CAPACIDAD);
    this.dispersor = dispersor;
  }

  /**
   * Construye una TablaHash con una capacidad inicial y un método de
   * dispersor definidos por el usuario.
   * @param capacidad la capacidad inicial de una TablaHash.
   * @param dispersor el dispersor a utilizar.
   */
  public TablaHashEncadenadora(int capacidad, Dispersor<K> dispersor) {
    this.dispersor = dispersor;
    if(capacidad < MINIMA_CAPACIDAD){
      entradas = crearNuevoArreglo(MINIMA_CAPACIDAD);
    }else{
      capacidad = calcularNuevoTamanio(capacidad);
      entradas = crearNuevoArreglo(capacidad);
    }
    elementos = 0;
  }

  /**
   * Inserta un nuevo par (llave, valor) en la tabla.
   * Si la llave ya existe, actualiza el valor asociado.
   * Si la carga supera el máximo, redimensiona la tabla.
   *
   * @param llave La llave de la entrada.
   * @param valor El valor asociado.
   */
  public void insertar(K llave, V valor) 
  {
    int indiceDisperso = dispersor.dispersa(llave) % entradas.length;

    if (entradas[indiceDisperso] == null) {
      entradas[indiceDisperso] = new ListaDoblementeLigada<Entrada>();
    }

    ListaDoblementeLigada<Entrada> listaEnIndice = entradas[indiceDisperso];

    boolean llaveEncontrada = false;
    for (Entrada entrada : listaEnIndice) {
      if (entrada.llave.equals(llave)) {
        entrada.valor = valor;
        llaveEncontrada = true;
        break;
      }
    }


    if (!llaveEncontrada) {
      Entrada nuevaEntrada = new Entrada(llave, valor);
      listaEnIndice.insertar(nuevaEntrada);
      elementos++;
    }

    if (devolverCarga() > MAXIMA_CARGA) {
      this.redimencionaArreglo();
    }
  }

  /**
   * Obtiene el valor asociado a una llave específica.
   *
   * @param llave La llave de la cual se quiere obtener el valor.
   * @return El valor asociado a la llave, o null si la llave no se encuentra.
   */
  public V obtenerValorLlave(K llave) {
    int indiceDisperso = dispersor.dispersa(llave) % entradas.length;

    ListaDoblementeLigada<Entrada> listaDeEntradas = entradas[indiceDisperso];

    if (listaDeEntradas == null) {
      return null;
    }

    for (Entrada entradaBuscada : listaDeEntradas) {
      if (entradaBuscada.llave.equals(llave)) {
        return entradaBuscada.valor;
      }
    }

    return null;
  }

  /**
   * Verifica si una llave está contenida en la tabla hash.
   *
   * @param llave La llave que se desea buscar.
   * @return true si la llave existe en la tabla, false en caso contrario.
   */
  public boolean buscar(K llave) 
  {
    return obtenerValorLlave(llave) != null;
  }

  /**
   * Elimina una entrada de la tabla hash usando la llave.
   *
   * @param llave La llave de la entrada que se desea eliminar.
   */
  public void elimina(K llave) {
    int indiceDisperso = dispersor.dispersa(llave) % entradas.length;

    ListaDoblementeLigada<Entrada> listaEnIndice = entradas[indiceDisperso];

    if (listaEnIndice == null) {
      return;
    }

    
    Entrada entradaParaBorrar = null;
    for (Entrada entrada : listaEnIndice) {
      if (entrada.llave.equals(llave)) {
        entradaParaBorrar = entrada;
        break;
      }
    }

    if (entradaParaBorrar != null) {
      listaEnIndice.eliminar(entradaParaBorrar);
      elementos--;
    }
  }


  /**
   * Devuelve la capacidad total del arreglo de entradas.
   * No confundir con el número de elementos.
   *
   * @return La longitud del arreglo `entradas`.
   */
  public int devolverElementos() {
    return this.entradas.length;
  }

  /**
   * Proporciona un iterador para recorrer las llaves de la tabla.
   * @return Un IteradorLlaves.
   */
  public Iterator<K> iteradorLlaves() {
    return new IteradorLlaves();
  }

  /**
   * Proporciona un iterador para recorrer los valores de la tabla.
   * @return Un IteradorValores.
   */
  @Override public Iterator<V> iterator() {
    return new IteradorValores();
  }

  /**
   * Calcula y devuelve el factor de carga actual de la tabla.
   * Se calcula como (elementos totales / capacidad total).
   *
   * @return El factor de carga como un valor double.
   */
  public double devolverCarga() 
  {
    return (double) this.elementos / this.entradas.length;
  }


  /**
   * Redimensiona la tabla hash duplicando su capacidad.
   * Crea un nuevo arreglo de listas y re-dispersa todos los
   * elementos existentes en el nuevo arreglo.
   */
  protected void redimencionaArreglo(){
    
    int nuevaCapacidad = calcularNuevoTamanio(this.entradas.length * 2);
    
    ListaDoblementeLigada<Entrada>[] arregloAntiguo = this.entradas;
    this.entradas = crearNuevoArreglo(nuevaCapacidad);
    
    this.elementos = 0;


    for (ListaDoblementeLigada<Entrada> lista : arregloAntiguo) {
      if (lista != null) {
        for (Entrada entrada : lista) {
          this.insertar(entrada.llave, entrada.valor);
        }
      }
    }
  }

  /**
   * Devuelve una representación en cadena de la tabla hash.
   * Muestra el contenido de cada índice del arreglo.
   * @return La tabla hash como cadena.
   */
  @Override
  public String toString() {
    String cadena = "";
    for(int i = 0; i < this.entradas.length;i++){
      cadena += "entradas[" + i + "] = " + this.entradas[i] + "\n";
    }
    return cadena;
  }
}