import java.util.Scanner;
import auxiliares.ListaDoblementeLigada;

/**
 * Clase encargada de la interacción con el usuario a través de la consola.
 * Gestiona los menús de navegación y las opciones tanto para pasajeros
 * como para administradores del sistema.
 */
public class MenuMetro {

  private GraficaMetro metro;
  private Scanner scanner;
  private static final String ARCHIVO_DATOS = "datos_metro.txt";

  public MenuMetro(GraficaMetro metro) {
    this.metro = metro;
    this.scanner = new Scanner(System.in);
  }

  /**
   * Inicia la ejecución del menú principal.
   */
  public void iniciar() {
    boolean salir = false;
    while (!salir) {
      System.out.println("\n--- SISTEMA DE TRANSPORTE COLECTIVO METRO ---");
      System.out.println("1. Modo Pasajero (Buscar Rutas)");
      System.out.println("2. Modo Administrador (Gestionar Red)");
      System.out.println("3. Guardar cambios en el sistema");
      System.out.println("4. Salir");
      System.out.print("Seleccione una opción: ");
      
      int opcion = leerEntero();
      
      switch (opcion) {
        case 1:
          menuPasajero();
          break;
        case 2:
          menuAdministrador();
          break;
        case 3:
          metro.guardarEnArchivo(ARCHIVO_DATOS);
          break;
        case 4:
          metro.guardarEnArchivo(ARCHIVO_DATOS);
          salir = true;
          break;
        default:
          System.out.println("Por favor, elija una opción válida.");
      }
    }
  }

  /**
   * Muestra las opciones disponibles para los usuarios que desean buscar rutas.
   */
  private void menuPasajero() {
    System.out.println("\n--- MODO PASAJERO ---");
    System.out.print("Ingrese el nombre de la estación de Origen: ");
    String origen = scanner.nextLine();
    System.out.print("Ingrese el nombre de la estación de Destino: ");
    String destino = scanner.nextLine();

    System.out.println("¿Qué prefiere priorizar?");
    System.out.println("1. Mínimo número de estaciones (Transbordos simples)");
    System.out.println("2. Menor tiempo de viaje estimado");
    int criterio = leerEntero();

    System.out.println("¿Desea evitar estaciones que estén cerradas? (1: SÍ, 0: NO)");
    boolean considerarEstaciones = (leerEntero() == 1);

    System.out.println("¿Desea evitar tramos en reparación? (1: SÍ, 0: NO)");
    boolean considerarTramos = (leerEntero() == 1);

    // Configuramos la gráfica según las preferencias del pasajero
    metro.setConsiderarEstacionesCerradas(considerarEstaciones);
    metro.setConsiderarTramosCerrados(considerarTramos);

    ListaDoblementeLigada<String> ruta;
    
    if (criterio == 2) {
      ruta = metro.rutaMasCortaPonderada(origen, destino);
    } else {
      ruta = metro.devolverRutaMasCortaNoPonderada(origen, destino);
    }

    System.out.println("\nResultados de la búsqueda:");
    if (ruta.darLongitud() > 0) {
      System.out.println("Ruta sugerida: " + ruta);
    } else {
      System.out.println("No fue posible encontrar una ruta con las condiciones actuales.");
      System.out.println("Intente habilitar el paso por estaciones cerradas o verifique los nombres.");
    }
  }

  /**
   * Muestra las opciones avanzadas para modificar el estado de la red.
   */
  private void menuAdministrador() {
    boolean regresar = false;
    while (!regresar) {
      System.out.println("\n--- MODO ADMINISTRADOR ---");
      System.out.println("1. Cambiar estado de una Estación (Abrir/Cerrar)");
      System.out.println("2. Cambiar estado de un Tramo (Reparación/Operativo)");
      System.out.println("3. Agregar una nueva estación a la red");
      System.out.println("4. Agregar un nuevo tramo entre estaciones");
      System.out.println("5. Eliminar un tramo permanentemente");
      System.out.println("6. Eliminar una estación permanentemente");
      System.out.println("7. Volver al menú principal");
      System.out.print("Opción: ");

      int opcion = leerEntero();

      switch (opcion) {
        case 1:
          gestionarEstacion();
          break;
        case 2:
          gestionarTramo();
          break;
        case 3:
          System.out.print("Nombre de la nueva estación: ");
          String nueva = scanner.nextLine();
          metro.agregarVertice(nueva);
          System.out.println("Estación registrada exitosamente.");
          break;
        case 4:
          agregarNuevoTramo();
          break;
        case 5:
          eliminarTramoPermanente();
          break;
        case 6:
          System.out.print("Nombre de la estación a eliminar: ");
          String aEliminar = scanner.nextLine();
          metro.eliminarVertice(aEliminar);
          System.out.println("Estación eliminada de la red.");
          break;
        case 7:
          regresar = true;
          break;
        default:
          System.out.println("Opción no reconocida.");
      }
    }
  }

  private void gestionarEstacion() {
    System.out.print("Nombre de la estación: ");
    String nombre = scanner.nextLine();
    System.out.println("Seleccione el nuevo estado:");
    System.out.println("1. CERRADA (Fuera de servicio)");
    System.out.println("0. ABIERTA (Operativa)");
    int estado = leerEntero();
    
    metro.setEstadoEstacion(nombre, estado == 1);
    System.out.println("Estado de la estación actualizado.");
  }

  private void gestionarTramo() {
    System.out.print("Estación Origen del tramo: ");
    String origen = scanner.nextLine();
    System.out.print("Estación Destino del tramo: ");
    String destino = scanner.nextLine();
    
    System.out.println("Seleccione el nuevo estado del tramo:");
    System.out.println("1. EN REPARACIÓN (Cerrado)");
    System.out.println("0. OPERATIVO (Abierto)");
    int estado = leerEntero();
    
    metro.setEstadoTramo(origen, destino, estado == 1);
    System.out.println("Estado del tramo actualizado en ambas direcciones.");
  }

  private void agregarNuevoTramo() {
    System.out.print("Estación Origen: ");
    String origen = scanner.nextLine();
    System.out.print("Estación Destino: ");
    String destino = scanner.nextLine();
    System.out.print("Tiempo estimado en minutos: ");
    
    double tiempo = -1;
    try {
      tiempo = Double.parseDouble(scanner.nextLine());
    } catch (NumberFormatException e) {
      System.out.println("Error: El tiempo debe ser un número.");
      return;
    }

    metro.agregarTramoMetro(origen, destino, tiempo);
    System.out.println("Tramo agregado correctamente.");
  }

  private void eliminarTramoPermanente() {
    System.out.print("Estación Origen del tramo a eliminar: ");
    String origen = scanner.nextLine();
    System.out.print("Estación Destino del tramo a eliminar: ");
    String destino = scanner.nextLine();

    // Utilizamos el método eliminarArista que ya maneja la bidireccionalidad
    metro.eliminarArista(origen, destino);
    System.out.println("Tramo eliminado permanentemente de la red.");
  }

  /**
   * Método auxiliar para leer enteros de forma segura, evitando errores
   * si el usuario ingresa texto.
   */
  private int leerEntero() {
    try {
      String entrada = scanner.nextLine();
      return Integer.parseInt(entrada);
    } catch (NumberFormatException e) {
      return -1;
    }
  }
}