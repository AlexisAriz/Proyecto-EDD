package auxiliares;

/**
 * Representa una interfaz funcional para la operación de dispersión (hash).
 *
 * Su propósito es proveer un método estandarizado para calcular el 
 * valor de dispersión de una llave, el cual será utilizado por 
 * las implementaciones de TablaHash.
 *
 * @param <K> El tipo de dato de la llave que se va a dispersar.
 */
@FunctionalInterface
public interface Dispersor<K> {

  /**
   * Calcula y devuelve el valor de dispersión (hash) para una 
   * llave proporcionada.
   *
   * @param llave La llave a dispersar.
   * @return Un entero que representa el valor de dispersión de la llave.
   */
  public int dispersa(K llave);
}