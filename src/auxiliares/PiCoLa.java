package auxiliares;

/**
 * Interfaz que define el contrato base para estructuras de datos
 * como Pilas y Colas. Establece las operaciones fundamentales
 * que ambas deben implementar.
 * @param <T> El tipo de elemento que contendrá la estructura.
 */
public interface PiCoLa<T> {
    
    /**
     * Agrega un elemento a la estructura.
     * @param elemento el elemento a ser añadido.
     */
    public void meter(T elemento);   
    
    /**
     * Elimina y devuelve el elemento principal de la estructura,
     * siguiendo la política de acceso (LIFO o FIFO).
     * @return el elemento que fue eliminado.
     */
    public T sacar();                
    
    /**
     * Devuelve el elemento principal de la estructura sin eliminarlo.
     * @return el elemento que está al frente o en el tope.
     */
    public T mira();            
    
    /**
     * Verifica si la estructura no contiene elementos.
     * @return true si está vacía, false en caso contrario.
     */
    public boolean estaVacia();
    
    /**
     * Devuelve el número de elementos en la estructura.
     * @return el tamaño actual.
     */
    public int devolverTamanio();

    /**
     * Compara esta estructura con otro objeto para ver si son iguales.
     * @param obj el objeto con el cual se va a comparar.
     * @return true si los objetos son del mismo tipo y contienen los mismos
     * elementos en el mismo orden.
     */
    @Override
    public boolean equals(Object obj);

    /**
     * Devuelve una representación en cadena de la estructura.
     * @return una cadena con los elementos de la estructura.
     */
    @Override
    public String toString();
}