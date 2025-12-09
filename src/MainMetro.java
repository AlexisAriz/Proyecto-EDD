import java.io.File;

/**
 * Clase principal que inicializa el sistema y lanza el menú.
 * Carga los datos de la red del ejemplo concreto si no existe un archivo ya creado.
 */
public class MainMetro {
  
  private static final String ARCHIVO_DATOS = "datos_metro.txt";

  public static void main(String[] args) {
    GraficaMetro sistemaMetro = new GraficaMetro();
    
    // Verificamos si ya existe una base de datos guardada
    File archivo = new File(ARCHIVO_DATOS);
    if (archivo.exists()) {
      sistemaMetro.cargarDesdeArchivo(ARCHIVO_DATOS);
    } else {
      System.out.println("No se encontraron datos guardados. Cargando red inicial desde el diagrama...");
      cargarRedImagen(sistemaMetro);
      // Guardamos inmediatamente para crear el archivo
      sistemaMetro.guardarEnArchivo(ARCHIVO_DATOS);
    }

    MenuMetro menu = new MenuMetro(sistemaMetro);
    menu.iniciar();
  }

  /**
   * Carga los datos correspondientes al diagrama de red proporcionado en las imágenes.
   * Los tiempos están basados estrictamente en los números visibles sobre las aristas.
   */
  private static void cargarRedImagen(GraficaMetro metro) {

    metro.agregarTramoMetro("El Rosario", "Aquiles Serdán", 5.0);
    metro.agregarTramoMetro("Aquiles Serdán", "Camarones", 3.0);
    metro.agregarTramoMetro("Camarones", "Refinería", 7.0);
    metro.agregarTramoMetro("Refinería", "Tacuba", 2.0);
    metro.agregarTramoMetro("Cuatro Caminos", "Panteones", 6.0);
    metro.agregarTramoMetro("Panteones", "Tacuba", 3.0);
    metro.agregarTramoMetro("Tacuba", "Cuitláhuac", 8.0);
    metro.agregarTramoMetro("Cuitláhuac", "Popotla", 5.0);
    metro.agregarTramoMetro("Popotla", "Colegio Militar", 4.0);
    metro.agregarTramoMetro("Colegio Militar", "Normal", 7.0);
    metro.agregarTramoMetro("Normal", "Tacubaya", 2.0);
    metro.agregarTramoMetro("Tacuba", "Polanco", 6.0);
    metro.agregarTramoMetro("Polanco", "San Joaquín", 4.0);
    metro.agregarTramoMetro("Polanco", "Zapata", 4.0); 
    metro.agregarTramoMetro("Observatorio", "Tacubaya", 3.0);
    metro.agregarTramoMetro("Tacubaya", "Juanacatlán", 7.0);
    metro.agregarTramoMetro("Juanacatlán", "Chapultepec", 5.0);
    metro.agregarTramoMetro("Chapultepec", "Sevilla", 6.0);
    metro.agregarTramoMetro("Sevilla", "Insurgentes", 2.0);
    metro.agregarTramoMetro("Insurgentes", "Zapata", 8.0);
    metro.agregarTramoMetro("Zapata", "Coyoacán", 3.0);
    metro.agregarTramoMetro("Coyoacán", "Viveros", 7.0);
    metro.agregarTramoMetro("Viveros", "Miguel Ángel de Quevedo", 5.0);
    metro.agregarTramoMetro("Miguel Ángel de Quevedo", "Copilco", 4.0);
    metro.agregarTramoMetro("Copilco", "Universidad", 8.0);
    metro.agregarTramoMetro("Zapata", "Chabacano", 6.0);
    metro.agregarTramoMetro("Chabacano", "Obrera", 6.0);
    metro.agregarTramoMetro("Obrera", "Doctores", 3.0);
    metro.agregarTramoMetro("Doctores", "Salto del Agua", 7.0);
    metro.agregarTramoMetro("Salto del Agua", "San Juan de Letrán", 4.0); // Tramo verde
    metro.agregarTramoMetro("San Juan de Letrán", "Bellas Artes", 2.0);
    metro.agregarTramoMetro("Bellas Artes", "Garibaldi", 8.0);
  }
}