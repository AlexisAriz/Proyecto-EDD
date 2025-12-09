package auxiliares;
import java.lang.reflect.Array;
import java.util.Iterator;

/**
 * Clase abstracta que define la estructura y comportamiento base
 * de una Tabla Hash.
 *
 * Proporciona los componentes comunes como las entradas (llave-valor),
 * el dispersor, el conteo de elementos y las constantes de carga y capacidad.
 * Obliga a las clases hijas a implementar los métodos específicos
 * de inserción, eliminación, búsqueda, etc., según la estrategia
 * de manejo de colisiones que elijan.
 *
 * @param <K> El tipo de las llaves.
 * @param <V> El tipo de los valores.
 */
public abstract class TablaHash<K, V> implements Iterable<V> {

  /**
   * Clase interna protegida que representa una entrada en la tabla hash.
   * Almacena un par de (llave, valor).
   */
  protected class Entrada {

    public K llave;

    public V valor;

    /**
     * Constructor de una entrada.
     * @param llave La llave de esta entrada.
     * @param valor El valor asociado a la llave.
     */
    public Entrada(K llave, V valor) {
      this.llave = llave;
      this.valor = valor;
    }

    /**
     * Representación en cadena de la entrada.
     * @return Una cadena con el formato (llave , valor).
     */
    @Override
    public String toString(){
      return "(" + this.llave + " , " + this.valor + ")";
    }
  }

  /** Máxima carga permitida antes de redimensionar. */
  protected static final double MAXIMA_CARGA = 0.72;

  /** Capacidad mínima inicial (potencia de 2). */
  protected static final int MINIMA_CAPACIDAD = 64;

  /** Dispersor utilizado por la tabla. */
  protected Dispersor<K> dispersor;

  /** Número actual de elementos almacenados. */
  protected int elementos;


  /**
   * Calcula un nuevo tamaño para la tabla que sea la siguiente
   * potencia de 2, asegurando que sea al menos MINIMA_CAPACIDAD.
   *
   * @param x El tamaño base para el cálculo (generalmente el doble del actual).
   * @return La siguiente potencia de 2 mayor o igual a x.
   */
  protected int calcularNuevoTamanio(int x) {
    x = Math.max(x, MINIMA_CAPACIDAD);
    int log2 = (int)(Math.log(x) / Math.log(2));
    return (int)(Math.pow(2, log2 + 1));
  }

  /**
   * Devuelve el factor de carga actual de la tabla.
   * @return El factor de carga (elementos / capacidad).
   */
  public abstract double devolverCarga();

  /**
   * Inserta un nuevo par (llave, valor) en la tabla.
   * @param llave La llave de la entrada.
   * @param valor El valor asociado.
   */
  public abstract void insertar(K llave, V valor);

  /**
   * Elimina una entrada de la tabla usando su llave.
   * @param llave La llave de la entrada a eliminar.
   */
  public abstract void elimina(K llave);

  /**
   * Obtiene el valor asociado a una llave.
   * @param llave La llave de la cual se quiere el valor.
   * @return El valor asociado, or null si la llave no existe.
   */
  public abstract V obtenerValorLlave(K llave);

  /**
   * Verifica si una llave existe en la tabla.
   * @param llave La llave a buscar.
   * @return true si la llave se encuentra, false en otro caso.
   */
  public abstract boolean buscar(K llave);

  /**
   * Método protegido para redimensionar el arreglo interno
   * cuando se supera el factor de carga.
   */
  protected abstract void redimencionaArreglo();

  /**
   * Devuelve un iterador para recorrer las llaves de la tabla.
   * @return Un iterador de llaves.
   */
  public abstract Iterator<K> iteradorLlaves();

  /**
   * Devuelve un iterador para recorrer los valores de la tabla.
   * @return Un iterador de valores.
   */
  @Override
  public abstract Iterator<V> iterator();
}