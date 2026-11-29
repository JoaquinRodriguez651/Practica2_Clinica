import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;

/**
 * Clínica veterinaria: sus veterinarios, las mascotas de los clientes y el
 * historial de citas terminadas. Las citas pendientes están en la agenda de
 * cada veterinario. Antes de tocar una agenda, la clínica comprueba sus normas.
 *
 * @author Joaquín Rodríguez, Mario Cancela, Antonio Cano, Nicolas Zippold
 * @version 2.0
 */
public class Clinica {

    /** Hora de apertura, de lunes a sábado. */
    public static final LocalTime APERTURA = LocalTime.of(9, 0);
    /** Hora de cierre, de lunes a sábado. */
    public static final LocalTime CIERRE = LocalTime.of(20, 0);

    private final String nombre;
    private ArrayList<Veterinario> veterinarios;
    private ArrayList<Mascota> mascotas;
    private ArrayList<CitaVeterinaria> historial;

    /**
     * Crea una clínica sin veterinarios, sin mascotas y sin historial.
     *
     * @param nombre nombre de la clínica
     * @throws ArgumentoException si el nombre es null o está vacío
     */
    public Clinica(String nombre) throws ArgumentoException {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ArgumentoException("El nombre de la clínica no puede estar vacío");
        }
        this.nombre = nombre;
        veterinarios = new ArrayList<>();
        mascotas = new ArrayList<>();
        historial = new ArrayList<>();
    }

    /** @return nombre de la clínica */
    public String getNombre() {
        return nombre;
    }

    /**
     * Dice si la clínica abre un día. Cierra los domingos.
     *
     * @param fecha día que se consulta
     * @return false si es domingo, true en otro caso
     * @throws ArgumentoException si la fecha es null
     */
    public static boolean abre(LocalDate fecha) throws ArgumentoException {
        if (fecha == null) {
            throw new ArgumentoException("La fecha no puede ser null");
        }
        return fecha.getDayOfWeek() != DayOfWeek.SUNDAY;
    }

    /**
     * Da de alta un veterinario.
     *
     * @param v veterinario nuevo
     * @throws ArgumentoException si v es null
     * @throws ClinicaException   si ya hay un veterinario con ese código
     */
    public void addVeterinario(Veterinario v) throws ArgumentoException, ClinicaException {
        if (v == null) {
            throw new ArgumentoException("El veterinario no puede ser null");
        }
        if (buscarVeterinario(v.getCodigo()) != null) {
            throw new ClinicaException("Ya existe un veterinario con el código " + v.getCodigo());
        }
        veterinarios.add(v);
    }

    /**
     * Da de alta una mascota.
     *
     * @param m mascota nueva
     * @throws ArgumentoException si m es null
     * @throws ClinicaException   si ya hay una mascota con ese identificador
     */
    public void addMascota(Mascota m) throws ArgumentoException, ClinicaException {
        if (m == null) {
            throw new ArgumentoException("La mascota no puede ser null");
        }
        if (buscarMascota(m.getId()) != null) {
            throw new ClinicaException("Ya existe una mascota con el identificador " + m.getId());
        }
        mascotas.add(m);
    }

    /**
     * Añade al historial una cita ya terminada, sin comprobar las normas. Se usa
     * al cargar los datos y para preparar escenarios de prueba.
     *
     * @param c cita terminada
     * @throws ArgumentoException si c es null
     */
    public void addHistorial(CitaVeterinaria c) throws ArgumentoException {
        if (c == null) {
            throw new ArgumentoException("La cita no puede ser null");
        }
        historial.add(c);
    }

    /**
     * Busca un veterinario por su código, sin distinguir mayúsculas.
     *
     * @param codigo código del veterinario
     * @return el veterinario, o null si no existe
     * @throws ArgumentoException si el código es null
     */
    public Veterinario buscarVeterinario(String codigo) throws ArgumentoException {
        if (codigo == null) {
            throw new ArgumentoException("El código no puede ser null");
        }
        for (Veterinario v : veterinarios) {
            if (v.getCodigo().equalsIgnoreCase(codigo)) {
                return v;
            }
        }
        return null;
    }

    /**
     * Busca una mascota por su identificador, sin distinguir mayúsculas.
     *
     * @param id identificador de la mascota
     * @return la mascota, o null si no existe
     * @throws ArgumentoException si el identificador es null
     */
    public Mascota buscarMascota(String id) throws ArgumentoException {
        if (id == null) {
            throw new ArgumentoException("El identificador no puede ser null");
        }
        for (Mascota m : mascotas) {
            if (m.getId().equalsIgnoreCase(id)) {
                return m;
            }
        }
        return null;
    }

    /** @return una copia de la lista de veterinarios */
    public ArrayList<Veterinario> getVeterinarios() {
        return new ArrayList<>(veterinarios);
    }

    /** @return una copia de la lista de mascotas, en orden de alta */
    public ArrayList<Mascota> getMascotas() {
        return new ArrayList<>(mascotas);
    }

    /** @return una copia del historial de citas terminadas */
    public ArrayList<CitaVeterinaria> getHistorial() {
        return new ArrayList<>(historial);
    }

    /**
     * Programa una cita: comprueba que el veterinario y la mascota son de la
     * clínica, que se cumplen las normas y la reserva en la agenda del veterinario.
     * Si algo falla, la clínica no cambia.
     *
     * @param cita  cita que se quiere programar
     * @param ahora fecha y hora actuales
     * @throws ArgumentoException si la cita o ahora son null, o la cita ya está terminada
     * @throws ClinicaException   con el motivo si no se puede programar
     */
    public void programar(CitaVeterinaria cita, LocalDateTime ahora) throws ArgumentoException, ClinicaException {
        if (cita == null || ahora == null) {
            throw new ArgumentoException("La cita y la fecha actual no pueden ser null");
        }
        if (cita.getResultado() != null) {
            throw new ArgumentoException("La cita ya está terminada");
        }
        // contains compara con equals, que en nuestras clases es "el mismo objeto"
        if (!veterinarios.contains(cita.getVeterinario())) {
            throw new ClinicaException("El veterinario " + cita.getVeterinario().getCodigo() + " no es de esta clínica");
        }
        if (!mascotas.contains(cita.getMascota())) {
            throw new ClinicaException("La mascota " + cita.getMascota().getId() + " no es de esta clínica");
        }
        cita.comprobarNormas(ahora);
        try {
            cita.getVeterinario().getAgenda().reservar(cita);
        } catch (ArgumentoException e) {
            // la agenda no la acepta (hueco ocupado o la mascota ya tiene cita ese día)
            throw new ClinicaException(e.getMessage());
        }
    }

    /**
     * Cancela una cita pendiente que todavía no ha empezado y la pasa al historial.
     *
     * @param codigoVet código del veterinario
     * @param idMascota identificador de la mascota
     * @param fecha     día de la cita
     * @param ahora     fecha y hora actuales
     * @return la cita cancelada
     * @throws ArgumentoException si algún argumento es null
     * @throws ClinicaException   si no existe esa cita o ya ha empezado
     */
    public CitaVeterinaria cancelar(String codigoVet, String idMascota, LocalDate fecha, LocalDateTime ahora)
            throws ArgumentoException, ClinicaException {
        return terminarCita(codigoVet, idMascota, fecha, ahora, Resultado.CANCELADA, "");
    }

    /**
     * Marca como atendida una cita pendiente que ya ha empezado y la pasa al historial.
     *
     * @param codigoVet código del veterinario
     * @param idMascota identificador de la mascota
     * @param fecha     día de la cita
     * @param notas     notas del veterinario (pueden estar vacías)
     * @param ahora     fecha y hora actuales
     * @return la cita atendida
     * @throws ArgumentoException si algún argumento es null
     * @throws ClinicaException   si no existe esa cita o todavía no ha empezado
     */
    public CitaVeterinaria atender(String codigoVet, String idMascota, LocalDate fecha, String notas,
                                   LocalDateTime ahora) throws ArgumentoException, ClinicaException {
        if (notas == null) {
            throw new ArgumentoException("Las notas no pueden ser null");
        }
        return terminarCita(codigoVet, idMascota, fecha, ahora, Resultado.ATENDIDA, notas);
    }

    /**
     * Marca como no presentada una cita pendiente que ya ha empezado y la pasa al historial.
     *
     * @param codigoVet código del veterinario
     * @param idMascota identificador de la mascota
     * @param fecha     día de la cita
     * @param ahora     fecha y hora actuales
     * @return la cita no presentada
     * @throws ArgumentoException si algún argumento es null
     * @throws ClinicaException   si no existe esa cita o todavía no ha empezado
     */
    public CitaVeterinaria noPresentado(String codigoVet, String idMascota, LocalDate fecha, LocalDateTime ahora)
            throws ArgumentoException, ClinicaException {
        return terminarCita(codigoVet, idMascota, fecha, ahora, Resultado.NO_PRESENTADO, "");
    }

    /**
     * Busca el veterinario que puede atender una especialidad y tiene el hueco
     * más temprano ese día. Si hay empate, el primero dado de alta.
     *
     * @param e        especialidad que exige la cita
     * @param fecha    día
     * @param duracion minutos que hacen falta
     * @return el veterinario, o null si ninguno tiene hueco o es domingo
     * @throws ArgumentoException si e o fecha son null o la duración no es mayor que 0
     */
    public Veterinario veterinarioConPrimerHueco(Especialidad e, LocalDate fecha, int duracion)
            throws ArgumentoException {
        if (e == null || fecha == null) {
            throw new ArgumentoException("La especialidad y la fecha no pueden ser null");
        }
        if (duracion <= 0) {
            throw new ArgumentoException("La duración debe ser mayor que 0");
        }
        if (!abre(fecha)) {
            return null;
        }
        Veterinario mejor = null;
        LocalTime mejorHora = null;
        for (Veterinario v : veterinarios) {
            if (v.puedeAtender(e) && v.getAgenda().hayHueco(fecha, duracion)) {
                LocalTime hora = v.getAgenda().primerHueco(fecha, duracion);
                // con isBefore, si empatan se queda el primero de la lista
                if (mejor == null || hora.isBefore(mejorHora)) {
                    mejor = v;
                    mejorHora = hora;
                }
            }
        }
        return mejor;
    }

    /**
     * Citas pendientes de todos los veterinarios entre dos fechas, ambas incluidas.
     *
     * @param desde primer día
     * @param hasta último día
     * @return lista nueva con las citas, veterinario a veterinario
     * @throws ArgumentoException si alguna fecha es null o desde es posterior a hasta
     */
    public ArrayList<CitaVeterinaria> citasEntre(LocalDate desde, LocalDate hasta) throws ArgumentoException {
        comprobarPeriodo(desde, hasta);
        ArrayList<CitaVeterinaria> lista = new ArrayList<>();
        for (Veterinario v : veterinarios) {
            for (Cita c : v.getAgenda().getCitasEntre(desde, hasta)) {
                // en las agendas de la clínica solo hay citas veterinarias, pero lo comprobamos
                if (c instanceof CitaVeterinaria) {
                    lista.add((CitaVeterinaria) c);
                }
            }
        }
        return lista;
    }

    /**
     * Citas pendientes de una mascota con todos los veterinarios.
     *
     * @param idMascota identificador de la mascota (sin distinguir mayúsculas)
     * @return lista nueva con sus citas pendientes
     * @throws ArgumentoException si el identificador es null
     */
    public ArrayList<CitaVeterinaria> citasDe(String idMascota) throws ArgumentoException {
        if (idMascota == null) {
            throw new ArgumentoException("El identificador no puede ser null");
        }
        ArrayList<CitaVeterinaria> lista = new ArrayList<>();
        for (Veterinario v : veterinarios) {
            Agenda agenda = v.getAgenda();
            for (int i = 0; i < agenda.getNumCitas(); i++) {
                Cita c = agenda.getCitaEn(i);
                if (c instanceof CitaVeterinaria && c.getCliente().equalsIgnoreCase(idMascota)) {
                    lista.add((CitaVeterinaria) c);
                }
            }
        }
        return lista;
    }

    /**
     * Citas del historial con fecha entre dos días, ambos incluidos.
     *
     * @param desde primer día
     * @param hasta último día
     * @return lista nueva con esas citas, en el orden del historial
     * @throws ArgumentoException si alguna fecha es null o desde es posterior a hasta
     */
    public ArrayList<CitaVeterinaria> historialEntre(LocalDate desde, LocalDate hasta) throws ArgumentoException {
        comprobarPeriodo(desde, hasta);
        ArrayList<CitaVeterinaria> lista = new ArrayList<>();
        for (CitaVeterinaria c : historial) {
            if (!c.getFecha().isBefore(desde) && !c.getFecha().isAfter(hasta)) {
                lista.add(c);
            }
        }
        return lista;
    }

    /**
     * Da formato de euros a un importe en céntimos: 1250 da "12,50 €".
     *
     * @param centimos importe en céntimos (puede ser negativo)
     * @return el importe con dos decimales y el símbolo del euro
     */
    public static String euros(int centimos) {
        String signo = "";
        long c = centimos;   // long para que el valor absoluto del int más pequeño no se desborde
        if (c < 0) {
            signo = "-";
            c = -c;
        }
        return signo + c / 100 + "," + String.format("%02d", c % 100) + " €";
    }

    // ---------- métodos auxiliares ----------

    // Código común de cancelar, atender y noPresentado
    private CitaVeterinaria terminarCita(String codigoVet, String idMascota, LocalDate fecha, LocalDateTime ahora,
                                         Resultado resultado, String notas)
            throws ArgumentoException, ClinicaException {
        if (codigoVet == null || idMascota == null || fecha == null || ahora == null) {
            throw new ArgumentoException("El veterinario, la mascota, la fecha y la fecha actual no pueden ser null");
        }
        Veterinario v = buscarVeterinario(codigoVet);
        if (v == null) {
            throw new ClinicaException("No existe el veterinario " + codigoVet);
        }
        if (!v.getAgenda().tieneCita(idMascota, fecha)) {
            throw new ClinicaException("No hay ninguna cita de " + idMascota + " con " + v.getNombre() + " ese día");
        }
        Cita c = v.getAgenda().getCitaDe(idMascota, fecha);
        if (!(c instanceof CitaVeterinaria)) {
            throw new ClinicaException("Esa cita no es una cita de la clínica");
        }
        CitaVeterinaria cita = (CitaVeterinaria) c;

        // la cita ha empezado si ahora es igual o posterior a su inicio
        boolean empezada = !ahora.isBefore(LocalDateTime.of(fecha, cita.getInicio()));
        if (resultado == Resultado.CANCELADA && empezada) {
            throw new ClinicaException("No se puede cancelar una cita que ya ha empezado");
        }
        if (resultado != Resultado.CANCELADA && !empezada) {
            throw new ClinicaException("La cita todavía no ha empezado");
        }
        cita.terminar(resultado, notas);
        v.getAgenda().cancelar(idMascota, fecha);
        historial.add(cita);
        return cita;
    }

    private void comprobarPeriodo(LocalDate desde, LocalDate hasta) throws ArgumentoException {
        if (desde == null || hasta == null) {
            throw new ArgumentoException("Las fechas no pueden ser null");
        }
        if (desde.isAfter(hasta)) {
            throw new ArgumentoException("La fecha inicial no puede ser posterior a la final");
        }
    }
}
