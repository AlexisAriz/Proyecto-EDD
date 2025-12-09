import java.util.Iterator;
import auxiliares.*; // Importamos las estructuras auxiliares

/**
 * Implementación de la interfaz Grafica utilizando listas de adyacencia.
 * Utiliza una tabla hash para el acceso rápido a los vértices y listas doblemente ligadas
 * para almacenar las conexiones. Esta clase permite definir reglas de validación 
 * personalizadas en clases hijas mediante métodos protegidos.
 *
 * @param <T> El tipo de dato que almacenan los vértices.
 */
public class GraficaListaAdyacencia<T> implements Grafica<T> {

  /**
   * Clase interna protegida que representa una conexión entre vértices de la gráfica.
   * Contiene el vértice destino y el peso de la conexión.
   */
  protected class Arista {
    public Vertice destino;
    public double peso;

    /**
     * Constructor por defecto.
     */
    public Arista(Vertice destino, double peso) {
      this.destino = destino;
      this.peso = peso;
    }
  }

  /**
   * Clase interna protegida que representa un vértice en la gráfica.
   * Mantiene una lista de sus conexiones y variables auxiliares para los recorridos.
   */
  protected class Vertice {
    public T elemento;
    public ListaDoblementeLigada<Arista> vecinos;
    
    // Variables auxiliares para los algoritmos de búsqueda y rutas
    public boolean visitado;
    public Vertice padre;
    public double distancia;

    /**
     * Constructor por defecto.
     */
    public Vertice(T elemento) {
      this.elemento = elemento;
      this.vecinos = new ListaDoblementeLigada<>();
      this.distancia = Double.MAX_VALUE;
      this.visitado = false;
      this.padre = null;
    }

    /**
     * Reinicia las variables auxiliares del vértice a sus valores por defecto.
     * Se utiliza para limpiar el estado antes de iniciar un nuevo algoritmo.
     */
    public void reestablecer() {
      this.visitado = false;
      this.padre = null;
      this.distancia = Double.MAX_VALUE;
    }
  }

  /* Tabla hash para almacenar los vértices utilizando sus elemento como llaves.*/
  protected TablaHashEncadenadora<T, Vertice> vertices;
  protected int numAristas;

  /**
   * Constructor por defecto.
   */
  public GraficaListaAdyacencia() {
    this.vertices = new TablaHashEncadenadora<>();
    this.numAristas = 0;
  }

  /**
   * Genera una nueva instancia de Vertice.
   * Las clases hijas pueden sobrescribir esto para usar tipos específicos de vértices.
   * @param elemento El dato a guardar.
   * @return Un nuevo objeto Vertice.
   */
  protected Vertice nuevoVertice(T elemento) {
    return new Vertice(elemento);
  }

  /**
   * Genera una nueva instancia de Arista.
   * Las clases hijas pueden sobrescribir esto para usar tipos específicos de aristas.
   * @param destino El vértice al que apunta la conexión.
   * @param peso El valor o costo de la conexión.
   * @return Un nuevo objeto Arista.
   */
  protected Arista nuevaArista(Vertice destino, double peso) {
    return new Arista(destino, peso);
  }

  /**
   * Determina si un vértice está disponible para ser usado en los recorridos.
   * Por defecto siempre devuelve true. Las clases hijas pueden cambiar esto.
   * @param v El vértice a verificar.
   * @return true si es válido, false en caso contrario.
   */
  protected boolean esVerticeValido(Vertice v) {
    return true;
  }

  /**
   * Determina si una conexión (arista) está disponible para transitar por ella.
   * Por defecto, depende de si el vértice destino es válido.
   * @param a La arista a verificar.
   * @return true si es válida, false en caso contrario.
   */
  protected boolean esAristaValida(Arista a) {
    return esVerticeValido(a.destino);
  }

  /**
   * Agrega un nuevo vértice a la gráfica.
   * Si el elemento ya existe, no hace nada.
   * @param elemento El elemento a agregar.
   */
  @Override
  public void agregarVertice(T elemento) {
    if (!vertices.buscar(elemento)) {
      vertices.insertar(elemento, nuevoVertice(elemento));
    }
  }

  /**
   * Agrega una arista simple entre dos vértices.
   * Este método asigna automáticamente un peso de 1.0 a la conexión.
   * @param e1 Elemento origen.
   * @param e2 Elemento destino.
   */
  @Override
  public void agregarArista(T e1, T e2) {
    agregarAristaPonderada(e1, e2, 1.0);
  }

  /**
   * Agrega una conexión con un peso específico entre dos elementos existentes.
   * Si la conexión ya existe, no hace nada.
   * @param e1 Elemento origen.
   * @param e2 Elemento destino.
   * @param peso El peso de la conexión.
   */
  public void agregarAristaPonderada(T e1, T e2, double peso) {
    Vertice v1 = vertices.obtenerValorLlave(e1);
    Vertice v2 = vertices.obtenerValorLlave(e2);

    if (v1 == null || v2 == null) return;

    // Verificar si ya existe la conexión en una dirección (suficiente al ser no dirigida)
    for (Arista a : v1.vecinos) {
      if (a.destino.elemento.equals(e2)) return;
    }

    // Agregamos la conexión en ambos sentidos (Ida y Vuelta)
    v1.vecinos.insertar(nuevaArista(v2, peso));
    v2.vecinos.insertar(nuevaArista(v1, peso));
    numAristas++;
  }

  /**
   * Elimina un vértice de la gráfica y todas las aristas relacionadas con él.
   * Se encarga de limpiar tanto las conexiones salientes como las entrantes.
   * @param elemento El vértice a eliminar.
   */
  @Override
  public void eliminarVertice(T elemento) {
    if (vertices.buscar(elemento)) {

      // Eliminar referencias hacia este vértice desde otros vértices (conexiones entrantes)
      Iterator<T> it = vertices.iteradorLlaves();
      while (it.hasNext()) {
        Vertice v = vertices.obtenerValorLlave(it.next());
        ListaDoblementeLigada<Arista> nuevasAristas = new ListaDoblementeLigada<>();
        
        for (Arista a : v.vecinos) {
          if (!a.destino.elemento.equals(elemento)) {
            nuevasAristas.insertar(a);
          } else {
            // Si la arista apuntaba al vértice eliminado, reducimos el contador global
            numAristas--;
          }
        }
        v.vecinos = nuevasAristas;
      }
      
      // Eliminar las aristas que salían del vértice eliminado
      Vertice vEliminado = vertices.obtenerValorLlave(elemento);
      if (vEliminado != null) {
        numAristas -= vEliminado.vecinos.darLongitud();
      }

      // Finalmente, eliminar el vértice de la tabla hash
      vertices.elimina(elemento);
    }
  }

  /**
   * Elimina una arista directa entre dos vértices específicos.
   * @param e1 Elemento origen.
   * @param e2 Elemento destino.
   */
  @Override
  public void eliminarArista(T e1, T e2) {
    Vertice v1 = vertices.obtenerValorLlave(e1);
    Vertice v2 = vertices.obtenerValorLlave(e2);

    if (v1 == null || v2 == null) return;

    // Eliminamos la conexión en ambas direcciones
    boolean eliminado = borrarConexion(v1, e2);
    borrarConexion(v2, e1);

    if (eliminado) numAristas--;
  }

  /**
   * Realiza un recorrido BFS (Búsqueda en Anchura) comenzando desde un vértice.
   * Este algoritmo explora la gráfica nivel por nivel.
   * @param inicio El elemento desde donde comenzar.
   * @return Una lista con el orden en que se visitaron los elementos.
   */
  @Override
  public ListaDoblementeLigada<T> devolverBfs(T inicio) {
    ListaDoblementeLigada<T> recorrido = new ListaDoblementeLigada<>();
    Vertice vInicio = vertices.obtenerValorLlave(inicio);

    // Verificamos si podemos iniciar el recorrido desde este vértice (si existe y es válido)
    if (vInicio == null || !esVerticeValido(vInicio)) {
      return recorrido;
    }

    limpiarAuxiliares();
    Cola<Vertice> cola = new Cola<>();
    vInicio.visitado = true;
    cola.meter(vInicio);

    while (!cola.estaVacia()) {
      Vertice u = cola.sacar();
      recorrido.insertarFinal(u.elemento);

      for (Arista a : u.vecinos) {
        // Solo agregamos a la cola si el camino está libre y no lo hemos visitado
        if (esAristaValida(a) && !a.destino.visitado) {
          a.destino.visitado = true;
          cola.meter(a.destino);
        }
      }
    }
    return recorrido;
  }

  /**
   * Realiza un recorrido DFS (Búsqueda en Profundidad) iterativo comenzando desde un vértice.
   * @param inicio El elemento desde donde comenzar.
   * @return Una lista con el orden en que se visitaron los elementos.
   */
  @Override
  public ListaDoblementeLigada<T> devolverDfs(T inicio) {
    ListaDoblementeLigada<T> recorrido = new ListaDoblementeLigada<>();
    Vertice vInicio = vertices.obtenerValorLlave(inicio);

    if (vInicio == null || !esVerticeValido(vInicio)) {
      return recorrido;
    }

    limpiarAuxiliares();
    Pila<Vertice> pila = new Pila<>();
    pila.meter(vInicio);

    while (!pila.estaVacia()) {
      Vertice u = pila.sacar();
      
      // Procesamos el nodo solo si no ha sido visitado previamente
      if (!u.visitado) {
        u.visitado = true;
        recorrido.insertarFinal(u.elemento);
        
        for (Arista a : u.vecinos) {
          if (esAristaValida(a) && !a.destino.visitado) {
            pila.meter(a.destino);
          }
        }
      }
    }
    return recorrido;
  }

  /**
   * Calcula la ruta con menor número de aristas (saltos) entre dos vértices.
   * Utiliza una búsqueda en anchura (BFS) para encontrar el camino más corto en una gráfica no ponderada.
   * @param inicio Elemento origen.
   * @param fin Elemento destino.
   * @return Lista con la secuencia de vértices del camino.
   */
  @Override
  public ListaDoblementeLigada<T> devolverRutaMasCortaNoPonderada(T inicio, T fin) {
    ListaDoblementeLigada<T> ruta = new ListaDoblementeLigada<>();
    Vertice vInicio = vertices.obtenerValorLlave(inicio);
    Vertice vFin = vertices.obtenerValorLlave(fin);

    if (vInicio == null || vFin == null || !esVerticeValido(vInicio) || !esVerticeValido(vFin)) {
      return ruta;
    }

    limpiarAuxiliares();
    Cola<Vertice> cola = new Cola<>();
    vInicio.visitado = true;
    cola.meter(vInicio);

    boolean encontrado = false;
    while (!cola.estaVacia()) {
      Vertice u = cola.sacar();
      if (u == vFin) {
        encontrado = true;
        break;
      }
      for (Arista a : u.vecinos) {
        // Registramos el padre para poder reconstruir la ruta después
        if (esAristaValida(a) && !a.destino.visitado) {
          a.destino.visitado = true;
          a.destino.padre = u;
          cola.meter(a.destino);
        }
      }
    }

    if (encontrado) {
      reconstruirRuta(vFin, ruta);
    }
    return ruta;
  }

  /**
   * Calcula la ruta más corta considerando los pesos de las aristas.
   * Utiliza el algoritmo de Dijkstra para encontrar el camino de costo mínimo.
   * @param inicio Elemento origen.
   * @param fin Elemento destino.
   * @return Lista con la secuencia de vértices del camino.
   */
  @Override
  public ListaDoblementeLigada<T> rutaMasCortaPonderada(T inicio, T fin) {
    ListaDoblementeLigada<T> ruta = new ListaDoblementeLigada<>();
    Vertice vInicio = vertices.obtenerValorLlave(inicio);
    Vertice vFin = vertices.obtenerValorLlave(fin);

    if (vInicio == null || vFin == null || !esVerticeValido(vInicio) || !esVerticeValido(vFin)) {
      return ruta;
    }

    limpiarAuxiliares();
    vInicio.distancia = 0;

    // Llenamos la lista de pendientes con todos los vértices válidos (simula Cola de Prioridad)
    ListaDoblementeLigada<Vertice> pendientes = new ListaDoblementeLigada<>();
    Iterator<T> it = vertices.iteradorLlaves();
    while (it.hasNext()) {
      Vertice v = vertices.obtenerValorLlave(it.next());
      if (esVerticeValido(v)) {
        pendientes.insertar(v);
      }
    }

    while (pendientes.darLongitud() > 0) {
      // Extraemos el vértice con la menor distancia actual
      Vertice u = extraerMinimo(pendientes);

      if (u == null || u.distancia == Double.MAX_VALUE) break;
      if (u == vFin) break;

      // Relajación de aristas: revisamos si hay un camino más corto a través de 'u'
      for (Arista a : u.vecinos) {
        if (esAristaValida(a)) {
          double nuevaDist = u.distancia + a.peso;
          if (nuevaDist < a.destino.distancia) {
            a.destino.distancia = nuevaDist;
            a.destino.padre = u;
          }
        }
      }
    }

    // Si llegamos al destino, reconstruimos el camino
    if (vFin.padre != null || vFin == vInicio) {
      if (vFin.distancia != Double.MAX_VALUE) {
        reconstruirRuta(vFin, ruta);
      }
    }
    return ruta;
  }

  /**
   * Devuelve el número total de vértices en la gráfica.
   * @return Entero con la cantidad de vértices.
   */
  @Override
  public int devolverNumeroDeVertices() {
    return vertices.devolverElementos();
  }

  /**
   * Devuelve el número total de aristas en la gráfica.
   * @return Entero con la cantidad de aristas.
   */
  @Override
  public int devolverNumeroDeAristas() {
    return numAristas;
  }

  /**
   * Devuelve un iterador para recorrer los elementos almacenados en los vértices.
   * @return Iterador de elementos.
   */
  @Override
  public Iterator<T> iterator() {
    return vertices.iteradorLlaves();
  }

  /**
   * Restaura el estado de todos los vértices antes de ejecutar un nuevo algoritmo.
   * Limpia visitados, padres y distancias.
   */
  protected void limpiarAuxiliares() {
    Iterator<T> it = vertices.iteradorLlaves();
    while (it.hasNext()) {
      vertices.obtenerValorLlave(it.next()).reestablecer();
    }
  }

  /**
   * Reconstruye el camino desde el destino hacia el origen usando los punteros padre.
   * Llena la lista 'ruta' con los elementos en el orden correcto (Origen -> Destino).
   */
  protected void reconstruirRuta(Vertice destino, ListaDoblementeLigada<T> ruta) {
    Vertice actual = destino;
    while (actual != null) {
      // Al insertar se coloca al inicio de la lista doblemente ligada, invirtiendo el orden
      ruta.insertar(actual.elemento);
      actual = actual.padre;
    }
  }

  /**
   * Busca y elimina el vértice con la menor distancia en la lista de pendientes.
   * Simula la operación de extracción del mínimo de una cola de prioridad.
   */
  protected Vertice extraerMinimo(ListaDoblementeLigada<Vertice> lista) {
    Vertice minimo = null;
    double minDistancia = Double.MAX_VALUE;

    for (Vertice v : lista) {
      if (v.distancia < minDistancia) {
        minDistancia = v.distancia;
        minimo = v;
      }
    }

    if (minimo != null) {
      lista.eliminar(minimo);
    }
    return minimo;
  }


  /**
   * Método auxiliar que busca y elimina la conexión hacia un destino específico
   * dentro de la lista de vecinos de un vértice.
   * @param v El vértice origen donde se buscará la conexión.
   * @param elementoDestino El elemento del vértice destino a desconectar.
   * @return true si se encontró y eliminó la conexión, false si no existía.
   */
  private boolean borrarConexion(Vertice v, T elementoDestino) {
    Arista aBorrar = null;
    for (Arista a : v.vecinos) {
      if (a.destino.elemento.equals(elementoDestino)) {
        aBorrar = a;
        break;
      }
    }

    if (aBorrar != null) {
      // Reconstruimos la lista omitiendo la arista a borrar
      ListaDoblementeLigada<Arista> nueva = new ListaDoblementeLigada<>();
      for (Arista a : v.vecinos) {
        if (a != aBorrar) nueva.insertar(a);
      }
      v.vecinos = nueva;
      return true;
    }
    return false;
  }
}