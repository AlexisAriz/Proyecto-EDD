import java.io.*;
import java.util.Iterator;
import auxiliares.*; // Importamos las estructuras auxiliares

/**
 * Clase especializada que representa la red del Metro de la CDMX.
 * Extiende GraficaListaAdyacencia para incluir lógica de manejo de estados (abierto/cerrado)
 * en estaciones y tramos, además de permitir guardar y cargar la red desde un archivo.
 */
public class GraficaMetro extends GraficaListaAdyacencia<String> {

  /**
   * Subclase de vértice que incluye un estado de clausura.
   * Permite saber si una estación está operativa o cerrada.
   */
  protected class VerticeEstacion extends Vertice {
    public boolean cerrada;

    public VerticeEstacion(String nombre) {
      super(nombre);
      this.cerrada = false;
    }
  }

  /**
   * Subclase de arista que incluye un estado de reparación.
   * Permite saber si un tramo entre estaciones está en mantenimiento.
   */
  protected class AristaRuta extends Arista {
    public boolean enReparacion;

    public AristaRuta(Vertice destino, double tiempo) {
      super(destino, tiempo);
      this.enReparacion = false;
    }
  }

  // Banderas de configuración para los algoritmos de búsqueda
  private boolean considerarEstacionesCerradas;
  private boolean considerarTramosCerrados;

  /**
   * Constructor por defecto.
   * Inicializa la gráfica habilitando por defecto las restricciones de cierre.
   */
  public GraficaMetro() {
    super();
    this.considerarEstacionesCerradas = true;
    this.considerarTramosCerrados = true;
  }

  /**
   * Configura si los algoritmos de búsqueda deben evitar las estaciones que están marcadas como cerradas.
   * @param valor true para evitarlas, false para ignorar su estado y pasar por ellas.
   */
  public void setConsiderarEstacionesCerradas(boolean valor) {
    this.considerarEstacionesCerradas = valor;
  }

  /**
   * Configura si los algoritmos de búsqueda deben evitar los tramos que están en reparación.
   * @param valor true para evitarlos, false para ignorar su estado.
   */
  public void setConsiderarTramosCerrados(boolean valor) {
    this.considerarTramosCerrados = valor;
  }

  /**
   * Crea un nuevo vértice de tipo VerticeEstacion en lugar de un vértice genérico.
   * @param elemento El nombre de la estación.
   */
  @Override
  protected Vertice nuevoVertice(String elemento) {
    return new VerticeEstacion(elemento);
  }

  /**
   * Crea una nueva arista de tipo AristaRuta en lugar de una arista genérica.
   * @param destino El vértice destino.
   * @param peso El tiempo de recorrido.
   */
  @Override
  protected Arista nuevaArista(Vertice destino, double peso) {
    return new AristaRuta(destino, peso);
  }

  /**
   * Verifica si una estación es válida para el recorrido.
   * Si la configuración lo indica, revisa si la estación está cerrada.
   */
  @Override
  protected boolean esVerticeValido(Vertice v) {
    // Si el usuario decidió ignorar los cierres, la estación siempre es válida
    if (!considerarEstacionesCerradas) return true;

    // Si es un vértice de tipo estación, verificamos su propiedad 'cerrada'
    if (v instanceof VerticeEstacion) {
      return !((VerticeEstacion) v).cerrada;
    }
    return true;
  }

  /**
   * Verifica si un tramo es válido para el recorrido.
   * Revisa primero si el destino es válido y luego si el tramo está en reparación.
   */
  @Override
  protected boolean esAristaValida(Arista a) {
    // Primero verificamos que la estación destino esté abierta
    if (!esVerticeValido(a.destino)) return false;

    // Si la configuración lo pide, verificamos si el tramo está en reparación
    if (considerarTramosCerrados && a instanceof AristaRuta) {
      if (((AristaRuta) a).enReparacion) return false;
    }
    return true;
  }

  /**
   * Cambia el estado (Abierto/Cerrado) de una estación específica.
   * @param nombre Nombre de la estación.
   * @param cerrada true para cerrar la estación, false para abrirla.
   */
  public void setEstadoEstacion(String nombre, boolean cerrada) {
    Vertice v = vertices.obtenerValorLlave(nombre);
    if (v instanceof VerticeEstacion) {
      ((VerticeEstacion) v).cerrada = cerrada;
    }
  }

  /**
   * Cambia el estado (En reparación/Operativo) de un tramo entre dos estaciones.
   * Al ser una red bidireccional, intenta aplicar el cambio en ambos sentidos.
   * @param origen Estación origen.
   * @param destino Estación destino.
   * @param cerrado true para poner en reparación, false para habilitar.
   */
  public void setEstadoTramo(String origen, String destino, boolean cerrado) {
    // Actualizar sentido Origen -> Destino
    Vertice v = vertices.obtenerValorLlave(origen);
    if (v != null) {
      for (Arista a : v.vecinos) {
        if (a.destino.elemento.equals(destino) && a instanceof AristaRuta) {
          ((AristaRuta) a).enReparacion = cerrado;
        }
      }
    }

    // Actualizar sentido Destino -> Origen
    Vertice v2 = vertices.obtenerValorLlave(destino);
    if (v2 != null) {
      for (Arista a : v2.vecinos) {
        if (a.destino.elemento.equals(origen) && a instanceof AristaRuta) {
          ((AristaRuta) a).enReparacion = cerrado;
        }
      }
    }
  }

  /**
   * Agrega un tramo entre dos estaciones con un tiempo definido.
   * Asegura que ambas estaciones existan antes de conectar.
   * @param e1 Nombre de la primera estación.
   * @param e2 Nombre de la segunda estación.
   * @param tiempo Tiempo en minutos que toma el recorrido.
   */
  public void agregarTramoMetro(String e1, String e2, double tiempo) {
    agregarVertice(e1);
    agregarVertice(e2);
    // Al ser la gráfica base No Dirigida, esto crea la conexión en ambos sentidos automáticamente
    agregarAristaPonderada(e1, e2, tiempo);
  }

  /**
   * Guarda el estado actual de la red en un archivo de texto.
   * El formato incluye las estaciones con su estado y los tramos con su estado.
   * @param rutaArchivo El nombre o ruta del archivo donde se guardará.
   */
  public void guardarEnArchivo(String rutaArchivo) {
    try (BufferedWriter writer = new BufferedWriter(new FileWriter(rutaArchivo))) {
      // 1. Guardar Estaciones: Formato ESTACION,NOMBRE,CERRADA
      Iterator<String> it = vertices.iteradorLlaves();
      while (it.hasNext()) {
        String nombre = it.next();
        VerticeEstacion v = (VerticeEstacion) vertices.obtenerValorLlave(nombre);
        writer.write("ESTACION," + nombre + "," + v.cerrada);
        writer.newLine();
      }

      // 2. Guardar Tramos: Formato TRAMO,ORIGEN,DESTINO,TIEMPO,EN_REPARACION
      it = vertices.iteradorLlaves();
      while (it.hasNext()) {
        String origen = it.next();
        Vertice v = vertices.obtenerValorLlave(origen);
        for (Arista a : v.vecinos) {
          AristaRuta ruta = (AristaRuta) a;
          // Guardamos todas las aristas encontradas
          writer.write("TRAMO," + origen + "," + ruta.destino.elemento + "," + ruta.peso + "," + ruta.enReparacion);
          writer.newLine();
        }
      }
      System.out.println("Red guardada correctamente en " + rutaArchivo);
    } catch (IOException e) {
      System.out.println("Error al guardar la red: " + e.getMessage());
    }
  }

  /**
   * Carga el estado de la red desde un archivo de texto.
   * Reconstruye las estaciones, conexiones y sus estados particulares.
   * @param rutaArchivo El nombre o ruta del archivo a leer.
   */
  public void cargarDesdeArchivo(String rutaArchivo) {
    try (BufferedReader reader = new BufferedReader(new FileReader(rutaArchivo))) {
      String linea;
      while ((linea = reader.readLine()) != null) {
        String[] partes = linea.split(",");
        
        if (partes.length < 3) continue; // Validación básica de línea

        if (partes[0].equals("ESTACION")) {
          String nombre = partes[1];
          boolean cerrada = Boolean.parseBoolean(partes[2]);
          this.agregarVertice(nombre);
          this.setEstadoEstacion(nombre, cerrada);
        } else if (partes[0].equals("TRAMO") && partes.length >= 5) {
          String origen = partes[1];
          String destino = partes[2];
          double peso = Double.parseDouble(partes[3]);
          boolean reparacion = Boolean.parseBoolean(partes[4]);
          
          // Agregamos vértices y conexión
          this.agregarVertice(origen);
          this.agregarVertice(destino);
          
          // Usamos agregarAristaPonderada. Nota: Al cargar desde archivo donde están guardadas
          // todas las aristas (ida y vuelta), esto podría intentar duplicar, pero 
          // el método agregarAristaPonderada ya tiene protección contra duplicados.
          this.agregarAristaPonderada(origen, destino, peso);
          
          // Restauramos el estado específico de reparación de este tramo
          // Esto se hace manualmente porque agregarAristaPonderada crea la arista "limpia"
          Vertice v = vertices.obtenerValorLlave(origen);
          for (Arista a : v.vecinos) {
            if (a.destino.elemento.equals(destino) && a instanceof AristaRuta) {
              ((AristaRuta) a).enReparacion = reparacion;
            }
          }
        }
      }
      System.out.println("Datos cargados exitosamente desde " + rutaArchivo);
    } catch (IOException e) {
      System.out.println("Error al leer el archivo o archivo no encontrado.");
    }
  }
}