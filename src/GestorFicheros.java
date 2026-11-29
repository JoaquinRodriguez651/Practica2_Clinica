import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

/**
 * Guarda y carga los datos de la clínica en un fichero binario. Solo tiene
 * métodos static, por eso el constructor es privado y no se pueden crear objetos.
 *
 * @author Joaquín Rodríguez, Mario Cancela, Antonio Cano, Nicolas Zippold
 * @version 1.0
 */
public class GestorFicheros {

    /** Nombre del fichero de datos. */
    public static final String FICHERO = "clinica.dat";

    private GestorFicheros() {
    }

    /**
     * Guarda en directorio/clinica.dat los veterinarios (con sus agendas), las
     * mascotas y el historial, por este orden y con un único flujo. Si el
     * directorio no existe, lo crea.
     *
     * @param clinica    clínica que se guarda
     * @param directorio carpeta donde se guarda el fichero
     * @throws ArgumentoException si algún argumento es null
     * @throws IOException        si hay un error al escribir
     */
    public static void guardar(Clinica clinica, Path directorio) throws ArgumentoException, IOException {
        if (clinica == null || directorio == null) {
            throw new ArgumentoException("La clínica y el directorio no pueden ser null");
        }
        Files.createDirectories(directorio);
        Path fichero = directorio.resolve(FICHERO);
        // Un único flujo para todo: así una mascota que está en la lista y en varias
        // citas se guarda una sola vez y al leer sigue siendo el mismo objeto
        try (ObjectOutputStream salida = new ObjectOutputStream(new FileOutputStream(fichero.toFile()))) {
            salida.writeObject(clinica.getVeterinarios());
            salida.writeObject(clinica.getMascotas());
            salida.writeObject(clinica.getHistorial());
        }
    }

    /**
     * Lee directorio/clinica.dat y reconstruye la clínica con addVeterinario,
     * addMascota y addHistorial.
     *
     * @param nombre     nombre de la clínica (no se guarda en el fichero)
     * @param directorio carpeta donde está el fichero
     * @return la clínica leída
     * @throws ArgumentoException si el nombre está vacío o el directorio es null
     * @throws ClinicaException   si el fichero no contiene una clínica
     * @throws IOException        si hay un error al leer (por ejemplo, el fichero no existe)
     */
    public static Clinica cargar(String nombre, Path directorio)
            throws ArgumentoException, ClinicaException, IOException {
        if (directorio == null) {
            throw new ArgumentoException("El directorio no puede ser null");
        }
        Clinica clinica = new Clinica(nombre);
        Path fichero = directorio.resolve(FICHERO);
        try (ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(fichero.toFile()))) {
            // Si el fichero está dañado puede "decir" que hay una lista de millones de
            // elementos y Java se quedaría sin memoria. Con este filtro rechaza arrays
            // de más de 100000 elementos y lanza una InvalidClassException (IOException)
            entrada.setObjectInputFilter(ObjectInputFilter.Config.createFilter("maxarray=100000"));
            // Se lee en el mismo orden en que se guardó. Cada objeto se comprueba con
            // instanceof antes de usarlo, para no tener un ClassCastException
            for (Object o : leerLista(entrada)) {
                if (!(o instanceof Veterinario)) {
                    throw new ClinicaException("El fichero no contiene una clínica: la lista de veterinarios no es válida");
                }
                clinica.addVeterinario((Veterinario) o);
            }
            for (Object o : leerLista(entrada)) {
                if (!(o instanceof Mascota)) {
                    throw new ClinicaException("El fichero no contiene una clínica: la lista de mascotas no es válida");
                }
                clinica.addMascota((Mascota) o);
            }
            for (Object o : leerLista(entrada)) {
                if (!(o instanceof CitaVeterinaria)) {
                    throw new ClinicaException("El fichero no contiene una clínica: el historial no es válido");
                }
                clinica.addHistorial((CitaVeterinaria) o);
            }
        } catch (ClassNotFoundException e) {
            throw new ClinicaException("El fichero no contiene una clínica: no se encuentra la clase " + e.getMessage());
        } catch (RuntimeException e) {
            // Si el fichero está dañado (bytes cambiados a mano, por ejemplo) Java puede
            // lanzar excepciones no comprobadas al leerlo. Las convertimos en una
            // ClinicaException para que el programa no se cierre de golpe
            throw new ClinicaException("El fichero está dañado: " + e);
        }
        return clinica;
    }

    // ---------- métodos auxiliares ----------

    // Lee el siguiente objeto del fichero y comprueba que es una lista. Es ArrayList<?>
    // ("lista de no sabemos qué") porque el tipo de cada elemento se comprueba después
    private static ArrayList<?> leerLista(ObjectInputStream entrada)
            throws IOException, ClassNotFoundException, ClinicaException {
        Object leido = entrada.readObject();
        if (!(leido instanceof ArrayList)) {
            throw new ClinicaException("El fichero no contiene una clínica: se esperaba una lista");
        }
        return (ArrayList<?>) leido;
    }
}
