import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;

/**
 * Guarda y carga los datos de la clínica en un fichero binario y escribe el
 * informe de actividad en un fichero de texto. Solo tiene métodos static, por
 * eso el constructor es privado y no se pueden crear objetos.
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

    /**
     * Escribe en un fichero de texto el informe de actividad entre dos fechas,
     * ambas incluidas, con las citas de clinica.historialEntre(desde, hasta).
     *
     * @param clinica clínica del informe
     * @param desde   primer día del periodo
     * @param hasta   último día del periodo
     * @param fichero fichero de texto que se crea (si existe, se sobrescribe)
     * @throws ArgumentoException si algún argumento es null o desde es posterior a hasta
     * @throws IOException        si hay un error al escribir
     */
    public static void escribirInforme(Clinica clinica, LocalDate desde, LocalDate hasta, Path fichero)
            throws ArgumentoException, IOException {
        if (clinica == null || fichero == null) {
            throw new ArgumentoException("La clínica y el fichero no pueden ser null");
        }
        ArrayList<CitaVeterinaria> citas = clinica.historialEntre(desde, hasta);
        String linea = "=".repeat(70);
        try (PrintWriter pw = new PrintWriter(fichero.toFile())) {
            pw.println(linea);
            pw.println("INFORME DE ACTIVIDAD - " + clinica.getNombre());
            pw.println("Periodo: " + fecha(desde) + " a " + fecha(hasta));
            pw.println(linea);
            pw.println();
            escribirResumen(pw, citas);
            pw.println();
            escribirVeterinarios(pw, clinica, citas, desde, hasta);
            pw.println();
            escribirTipos(pw, citas);
            pw.println();
            escribirEspecies(pw, citas);
            pw.println();
            escribirMascota(pw, clinica, citas);
        }
    }

    // ---------- secciones del informe ----------

    private static void escribirResumen(PrintWriter pw, ArrayList<CitaVeterinaria> citas) {
        int atendidas = contar(citas, Resultado.ATENDIDA);
        int noPresentados = contar(citas, Resultado.NO_PRESENTADO);
        int minutos = 0;
        int ingresos = 0;
        for (CitaVeterinaria c : citas) {
            if (c.getResultado() == Resultado.ATENDIDA) {
                minutos = minutos + c.getDuracion();
            }
            ingresos = ingresos + c.ingreso();
        }
        pw.println("RESUMEN");
        pw.println(String.format("  %-30s%15d", "Citas atendidas", atendidas));
        pw.println(String.format("  %-30s%15d", "No presentados", noPresentados));
        pw.println(String.format("  %-30s%15d", "Canceladas", contar(citas, Resultado.CANCELADA)));
        // las canceladas no cuentan en la tasa porque se avisaron a tiempo
        pw.println(String.format("  %-30s%15s", "Tasa de no presentados",
                porcentaje(noPresentados, atendidas + noPresentados)));
        pw.println(String.format("  %-30s%15s", "Tiempo atendido", tiempo(minutos)));
        pw.println(String.format("  %-30s%15s", "INGRESOS", Clinica.euros(ingresos)));
    }

    private static void escribirVeterinarios(PrintWriter pw, Clinica clinica, ArrayList<CitaVeterinaria> citas,
                                             LocalDate desde, LocalDate hasta) throws ArgumentoException {
        // Días que abre la clínica en el periodo (todos menos los domingos).
        // Cada semana completa tiene 6 días de apertura y los días que sobran se
        // miran uno a uno. Así no recorremos día a día un periodo de muchos años.
        long total = ChronoUnit.DAYS.between(desde, hasta) + 1;
        long semanas = total / 7;
        long dias = semanas * 6;
        for (long i = semanas * 7; i < total; i++) {
            if (Clinica.abre(desde.plusDays(i))) {
                dias++;
            }
        }
        String formato = "  %-6s%-17s%9s%14s%11s%12s";
        pw.println("ACTIVIDAD POR VETERINARIO");
        pw.println(String.format(formato, "Cód.", "Nombre", "Atendidas", "Tiempo", "Ocupación", "Ingresos"));
        for (Veterinario v : clinica.getVeterinarios()) {
            int atendidas = 0;
            int minutos = 0;
            int ingresos = 0;
            for (CitaVeterinaria c : citas) {
                if (c.getResultado() == Resultado.ATENDIDA
                        && c.getVeterinario().getCodigo().equalsIgnoreCase(v.getCodigo())) {
                    atendidas++;
                    minutos = minutos + c.getDuracion();
                    ingresos = ingresos + c.ingreso();
                }
            }
            String ocupacion = porcentaje(minutos, dias * v.getAgenda().getJornada());
            pw.println(String.format(formato, v.getCodigo(), v.getNombre(), atendidas, tiempo(minutos), ocupacion,
                    Clinica.euros(ingresos)));
        }
    }

    private static void escribirTipos(PrintWriter pw, ArrayList<CitaVeterinaria> citas) {
        pw.println("CITAS ATENDIDAS POR TIPO");
        String[] tipos = {"Consulta", "Cirugía"};
        for (String tipo : tipos) {
            int numero = 0;
            int ingresos = 0;
            for (CitaVeterinaria c : citas) {
                if (c.getResultado() == Resultado.ATENDIDA && c.getTipo().equals(tipo)) {
                    numero++;
                    ingresos = ingresos + c.ingreso();
                }
            }
            pw.println(String.format("  %-15s%3d%13s", tipo, numero, Clinica.euros(ingresos)));
        }
    }

    private static void escribirEspecies(PrintWriter pw, ArrayList<CitaVeterinaria> citas) {
        pw.println("CITAS ATENDIDAS POR ESPECIE");
        for (Especie e : Especie.values()) {
            int numero = 0;
            for (CitaVeterinaria c : citas) {
                if (c.getResultado() == Resultado.ATENDIDA && c.getMascota().getEspecie() == e) {
                    numero++;
                }
            }
            pw.println(String.format("  %-15s%3d", e.getNombre(), numero));
        }
    }

    private static void escribirMascota(PrintWriter pw, Clinica clinica, ArrayList<CitaVeterinaria> citas) {
        // se recorren las mascotas en orden de alta y solo se cambia si otra tiene MÁS
        // citas, así en caso de empate gana la primera dada de alta
        Mascota mejor = null;
        int maximo = 0;
        for (Mascota m : clinica.getMascotas()) {
            int numero = 0;
            for (CitaVeterinaria c : citas) {
                if (c.getResultado() == Resultado.ATENDIDA && c.getMascota().getId().equalsIgnoreCase(m.getId())) {
                    numero++;
                }
            }
            if (numero > maximo) {
                mejor = m;
                maximo = numero;
            }
        }
        pw.println("MASCOTA CON MÁS CITAS ATENDIDAS");
        if (mejor == null) {
            pw.println("  Ninguna");
        } else if (maximo == 1) {
            pw.println("  " + mejor + ": 1 cita");
        } else {
            pw.println("  " + mejor + ": " + maximo + " citas");
        }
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

    private static int contar(ArrayList<CitaVeterinaria> citas, Resultado resultado) {
        int numero = 0;
        for (CitaVeterinaria c : citas) {
            if (c.getResultado() == resultado) {
                numero++;
            }
        }
        return numero;
    }

    // Porcentaje con un decimal y coma, por ejemplo "25,0 %". Se calcula en décimas
    // (por mil) y redondeado, para que salga con coma en cualquier ordenador
    private static String porcentaje(long parte, long total) {
        if (total == 0) {
            return "0,0 %";
        }
        long decimas = Math.round(parte * 1000.0 / total);
        return decimas / 10 + "," + decimas % 10 + " %";
    }

    // Minutos como "3 h 15 min"
    private static String tiempo(int minutos) {
        return String.format("%d h %02d min", minutos / 60, minutos % 60);
    }

    // Fecha como "19/10/2026", igual que en los apuntes del Tema 4
    private static String fecha(LocalDate f) {
        return String.format("%1$td/%1$tm/%1$tY", f);
    }
}
