// Práctica 2 - Hito 3: pruebas de la clínica, los ficheros y el informe
// Cada prueba imprime OK o FALLO y al final se muestra el total.
// La fecha actual es fija (viernes 16/10/2026 a las 10:00, como en el apartado 7)
// para que las pruebas no dependan del día en que se ejecutan.

final LocalDateTime AHORA = LocalDateTime.of(2026, 10, 16, 10, 0);
final LocalDate LUNES19 = LocalDate.of(2026, 10, 19);
final LocalDate MARTES20 = LocalDate.of(2026, 10, 20);
final LocalDate MIERCOLES21 = LocalDate.of(2026, 10, 21);
final LocalDate JUEVES22 = LocalDate.of(2026, 10, 22);
final LocalDate VIERNES23 = LocalDate.of(2026, 10, 23);
final LocalDate SABADO24 = LocalDate.of(2026, 10, 24);
final LocalDate DOMINGO25 = LocalDate.of(2026, 10, 25);

int pruebas = 0;
int fallos = 0;

void main() {
    try {
        pruebasDatos();
        pruebasConsultasDeCitas();
        pruebasProgramar();
        pruebasDesenlace();
        pruebasPrimerHueco();
        pruebasFicheros();
        pruebasInformeResumen();
        pruebasInformeCompleto();
    } catch (Exception e) {
        fallos++;
        IO.println("Error inesperado: " + e);
    }
    IO.println("\nPruebas: " + pruebas + "   Fallos: " + fallos);
}

void comprobar(String descripcion, boolean correcto) {
    pruebas++;
    if (correcto) {
        IO.println("OK     " + descripcion);
    } else {
        fallos++;
        IO.println("FALLO  " + descripcion);
    }
}

// Clínica del apartado 2: tres veterinarios y cuatro mascotas
Clinica clinicaDeEjemplo() throws ArgumentoException, ClinicaException {
    Clinica c = new Clinica("Clínica Veterinaria");
    c.addVeterinario(new Veterinario("V1", "Laura Martín", Especialidad.GENERAL));
    c.addVeterinario(new Veterinario("V2", "Pablo Ortega", Especialidad.CIRUGIA));
    c.addVeterinario(new Veterinario("V3", "Elena Sanz", Especialidad.EXOTICOS));
    c.addMascota(new Mascota("M001", "Toby", "Ana García", Especie.PERRO, LocalDate.of(2020, 3, 15), 28000));
    c.addMascota(new Mascota("M002", "Misi", "Bruno López", Especie.GATO, LocalDate.of(2022, 6, 1), 4000));
    c.addMascota(new Mascota("M003", "Kiwi", "Carla Ruiz", Especie.EXOTICO, LocalDate.of(2024, 1, 10), 1800));
    c.addMascota(new Mascota("M004", "Luna", "Diego Martín", Especie.PERRO, LocalDate.of(2025, 2, 20), 8000));
    return c;
}

// Para crear citas más rápido con los datos de la clínica
Consulta consulta(Clinica c, String idMascota, String codigoVet, LocalDate fecha, int hora, int minuto,
                  String motivo) throws ArgumentoException {
    return new Consulta(c.buscarMascota(idMascota), c.buscarVeterinario(codigoVet), fecha,
            LocalTime.of(hora, minuto), motivo);
}

Cirugia cirugia(Clinica c, String idMascota, String codigoVet, LocalDate fecha, int hora, int minuto,
                int duracion, String intervencion) throws ArgumentoException {
    return new Cirugia(c.buscarMascota(idMascota), c.buscarVeterinario(codigoVet), fecha,
            LocalTime.of(hora, minuto), duracion, intervencion);
}

// Todo lo que puede cambiar al programar o terminar citas, en un String:
// si es igual antes y después, la clínica no ha cambiado
String estado(Clinica c) {
    String s = "";
    for (Veterinario v : c.getVeterinarios()) {
        s = s + v.getCodigo() + ": " + v.getAgenda() + "\n";
    }
    return s + "historial: " + c.getHistorial().size() + ", mascotas: " + c.getMascotas().size();
}

// La cita se tiene que poder programar
void debeProgramarse(String descripcion, Clinica c, CitaVeterinaria cita) {
    try {
        c.programar(cita, AHORA);
        comprobar(descripcion, c.citasDe(cita.getMascota().getId()).contains(cita));
    } catch (Exception e) {
        comprobar(descripcion + " (" + e.getMessage() + ")", false);
    }
}

// La cita no se tiene que poder programar: ClinicaException y la clínica no cambia
void noDebeProgramarse(String descripcion, Clinica c, CitaVeterinaria cita) {
    String antes = estado(c);
    try {
        c.programar(cita, AHORA);
        comprobar(descripcion, false);
    } catch (ClinicaException e) {
        comprobar(descripcion + " (" + e.getMessage() + ")", estado(c).equals(antes));
    } catch (Exception e) {
        comprobar(descripcion + " lanza " + e + " en vez de ClinicaException", false);
    }
}

// Escenario del apartado 7: se programan las 5 citas, se cancela la 5 y se terminan las demás
Clinica escenario() throws ArgumentoException, ClinicaException {
    Clinica c = clinicaDeEjemplo();
    c.programar(consulta(c, "M001", "V1", LUNES19, 9, 0, "cojera"), AHORA);
    c.programar(consulta(c, "M003", "V3", LUNES19, 10, 0, "revisión anual"), AHORA);
    c.programar(cirugia(c, "M001", "V2", MARTES20, 9, 0, 120, "extirpación de un quiste"), AHORA);
    c.programar(consulta(c, "M004", "V1", MIERCOLES21, 11, 0, "vómitos"), AHORA);
    c.programar(consulta(c, "M002", "V1", JUEVES22, 12, 0, "pérdida de apetito"), AHORA);
    c.cancelar("V1", "M002", JUEVES22, LocalDateTime.of(2026, 10, 21, 9, 0));
    LocalDateTime viernes = LocalDateTime.of(2026, 10, 23, 9, 0);
    c.atender("V1", "M001", LUNES19, "Esguince leve, reposo", viernes);
    c.atender("V3", "M003", LUNES19, "Sano", viernes);
    c.atender("V2", "M001", MARTES20, "Sin complicaciones", viernes);
    c.noPresentado("V1", "M004", MIERCOLES21, viernes);
    return c;
}

// Escribe el informe en una carpeta temporal y devuelve sus líneas
List<String> informe(Clinica c, LocalDate desde, LocalDate hasta) throws ArgumentoException, IOException {
    Path fichero = Files.createTempDirectory("informe").resolve("informe.txt");
    GestorFicheros.escribirInforme(c, desde, hasta, fichero);
    return Files.readAllLines(fichero);
}

// Comprueba que el informe tiene, a partir de la línea desde, las líneas esperadas
void comprobarLineas(String descripcion, List<String> lineas, int desde, String[] esperadas) {
    boolean iguales = lineas.size() >= desde + esperadas.length;
    for (int i = 0; iguales && i < esperadas.length; i++) {
        if (!lineas.get(desde + i).equals(esperadas[i])) {
            iguales = false;
            IO.println("       esperada: [" + esperadas[i] + "]");
            IO.println("       escrita:  [" + lineas.get(desde + i) + "]");
        }
    }
    comprobar(descripcion, iguales);
}

void pruebasDatos() throws Exception {
    IO.println("--- Veterinarios y mascotas ---");
    Clinica c = clinicaDeEjemplo();
    comprobar("Nombre, 3 veterinarios, 4 mascotas e historial vacío",
            c.getNombre().equals("Clínica Veterinaria") && c.getVeterinarios().size() == 3
                    && c.getMascotas().size() == 4 && c.getHistorial().isEmpty());
    comprobar("Las mascotas salen en orden de alta",
            c.getMascotas().get(0).getId().equals("M001") && c.getMascotas().get(3).getId().equals("M004"));
    comprobar("buscarVeterinario y buscarMascota no distinguen mayúsculas",
            c.buscarVeterinario("v2").getNombre().equals("Pablo Ortega")
                    && c.buscarMascota("m003").getNombre().equals("Kiwi"));
    comprobar("Si no existe, buscar devuelve null",
            c.buscarVeterinario("V9") == null && c.buscarMascota("M999") == null);
    c.getVeterinarios().clear();
    c.getMascotas().clear();
    c.getHistorial().add(null);
    comprobar("Los get devuelven copias: cambiarlas no cambia la clínica",
            c.getVeterinarios().size() == 3 && c.getMascotas().size() == 4 && c.getHistorial().isEmpty());
    try {
        c.addVeterinario(new Veterinario("v1", "Otro", Especialidad.GENERAL));
        comprobar("addVeterinario con un código repetido", false);
    } catch (ClinicaException e) {
        comprobar("addVeterinario con un código repetido (" + e.getMessage() + ")", c.getVeterinarios().size() == 3);
    }
    try {
        c.addMascota(new Mascota("m001", "Otro", "Eva Gil", Especie.GATO, LocalDate.of(2021, 1, 1), 3000));
        comprobar("addMascota con un identificador repetido", false);
    } catch (ClinicaException e) {
        comprobar("addMascota con un identificador repetido (" + e.getMessage() + ")", c.getMascotas().size() == 4);
    }
    CitaVeterinaria terminada = new Consulta(c.buscarMascota("M001"), c.buscarVeterinario("V1"), LUNES19,
            LocalTime.of(9, 0), "cojera");
    terminada.terminar(Resultado.ATENDIDA, "");
    c.addHistorial(terminada);
    comprobar("addHistorial añade la cita al historial", c.getHistorial().size() == 1);

    // argumentos null o imposibles
    try {
        new Clinica("  ");
        comprobar("Clinica con nombre vacío", false);
    } catch (ArgumentoException e) {
        comprobar("Clinica con nombre vacío (" + e.getMessage() + ")", true);
    }
    try {
        new Clinica(null);
        comprobar("Clinica con nombre null", false);
    } catch (ArgumentoException e) {
        comprobar("Clinica con nombre null (" + e.getMessage() + ")", true);
    }
    try {
        c.addVeterinario(null);
        comprobar("addVeterinario(null)", false);
    } catch (ArgumentoException e) {
        comprobar("addVeterinario(null) (" + e.getMessage() + ")", true);
    }
    try {
        c.addMascota(null);
        comprobar("addMascota(null)", false);
    } catch (ArgumentoException e) {
        comprobar("addMascota(null) (" + e.getMessage() + ")", true);
    }
    try {
        c.addHistorial(null);
        comprobar("addHistorial(null)", false);
    } catch (ArgumentoException e) {
        comprobar("addHistorial(null) (" + e.getMessage() + ")", c.getHistorial().size() == 1);
    }
    try {
        c.buscarVeterinario(null);
        comprobar("buscarVeterinario(null)", false);
    } catch (ArgumentoException e) {
        comprobar("buscarVeterinario(null) (" + e.getMessage() + ")", true);
    }
    try {
        c.buscarMascota(null);
        comprobar("buscarMascota(null)", false);
    } catch (ArgumentoException e) {
        comprobar("buscarMascota(null) (" + e.getMessage() + ")", true);
    }
}

void pruebasConsultasDeCitas() throws Exception {
    IO.println("\n--- citasEntre, citasDe e historialEntre ---");
    Clinica c = clinicaDeEjemplo();
    // reservamos directamente en las agendas (las normas se prueban con programar)
    c.buscarVeterinario("V1").getAgenda().reservar(consulta(c, "M001", "V1", LUNES19, 9, 0, "cojera"));
    c.buscarVeterinario("V3").getAgenda().reservar(consulta(c, "M003", "V3", LUNES19, 10, 0, "revisión anual"));
    c.buscarVeterinario("V2").getAgenda().reservar(cirugia(c, "M001", "V2", MARTES20, 9, 0, 120, "quiste"));
    c.buscarVeterinario("V1").getAgenda().reservar(consulta(c, "M004", "V1", JUEVES22, 11, 0, "vómitos"));
    comprobar("citasEntre(lunes 19, martes 20): 3 citas de varios veterinarios",
            c.citasEntre(LUNES19, MARTES20).size() == 3);
    comprobar("citasEntre de un solo día y de un periodo sin citas",
            c.citasEntre(JUEVES22, JUEVES22).size() == 1 && c.citasEntre(VIERNES23, DOMINGO25).isEmpty());
    comprobar("citasDe(\"m001\"): las 2 citas pendientes de Toby",
            c.citasDe("m001").size() == 2 && c.citasDe("M002").isEmpty());
    c.citasEntre(LUNES19, JUEVES22).clear();
    comprobar("citasEntre devuelve una lista nueva", c.citasEntre(LUNES19, JUEVES22).size() == 4);

    CitaVeterinaria vieja = consulta(c, "M002", "V1", LocalDate.of(2026, 10, 5), 9, 0, "revisión");
    vieja.terminar(Resultado.ATENDIDA, "");
    CitaVeterinaria lunes = consulta(c, "M002", "V1", LUNES19, 12, 0, "vacuna");
    lunes.terminar(Resultado.CANCELADA, "");
    CitaVeterinaria domingo = consulta(c, "M004", "V1", DOMINGO25, 10, 0, "revisión");
    domingo.terminar(Resultado.NO_PRESENTADO, "");
    c.addHistorial(vieja);
    c.addHistorial(lunes);
    c.addHistorial(domingo);
    comprobar("historialEntre(19, 25): ambas fechas incluidas",
            c.historialEntre(LUNES19, DOMINGO25).size() == 2 && c.historialEntre(LUNES19, LUNES19).size() == 1);
    comprobar("historialEntre de un periodo sin citas", c.historialEntre(MARTES20, SABADO24).isEmpty());

    try {
        c.citasEntre(MARTES20, LUNES19);
        comprobar("citasEntre con desde posterior a hasta", false);
    } catch (ArgumentoException e) {
        comprobar("citasEntre con desde posterior a hasta (" + e.getMessage() + ")", true);
    }
    try {
        c.citasEntre(null, LUNES19);
        comprobar("citasEntre con una fecha null", false);
    } catch (ArgumentoException e) {
        comprobar("citasEntre con una fecha null (" + e.getMessage() + ")", true);
    }
    try {
        c.citasDe(null);
        comprobar("citasDe(null)", false);
    } catch (ArgumentoException e) {
        comprobar("citasDe(null) (" + e.getMessage() + ")", true);
    }
    try {
        c.historialEntre(LUNES19, null);
        comprobar("historialEntre con una fecha null", false);
    } catch (ArgumentoException e) {
        comprobar("historialEntre con una fecha null (" + e.getMessage() + ")", true);
    }
    try {
        c.historialEntre(DOMINGO25, LUNES19);
        comprobar("historialEntre con desde posterior a hasta", false);
    } catch (ArgumentoException e) {
        comprobar("historialEntre con desde posterior a hasta (" + e.getMessage() + ")", true);
    }
    try {
        new Clinica("Otra").citasEntre(LUNES19, null);
        comprobar("citasEntre con fecha null en una clínica sin veterinarios", false);
    } catch (ArgumentoException e) {
        comprobar("citasEntre con fecha null en una clínica sin veterinarios (" + e.getMessage() + ")", true);
    }
}

void pruebasProgramar() throws Exception {
    IO.println("\n--- programar: una prueba que se cumple y otra que falla por norma ---");
    Clinica c = clinicaDeEjemplo();
    // domingo
    debeProgramarse("Consulta el sábado 24", c, consulta(c, "M001", "V1", SABADO24, 10, 0, "cojera"));
    noDebeProgramarse("Consulta el domingo 25", c, consulta(c, "M002", "V1", DOMINGO25, 10, 0, "revisión"));
    // horario
    debeProgramarse("Consulta a las 9:00, justo al abrir", c, consulta(c, "M001", "V1", LUNES19, 9, 0, "cojera"));
    noDebeProgramarse("Consulta a las 8:30, antes de abrir", c, consulta(c, "M002", "V1", LUNES19, 8, 30, "revisión"));
    debeProgramarse("Consulta de 19:30 a 20:00, termina justo al cierre", c,
            consulta(c, "M004", "V1", LUNES19, 19, 30, "vómitos"));
    noDebeProgramarse("Consulta de 19:45 a 20:15, termina después del cierre", c,
            consulta(c, "M002", "V1", LUNES19, 19, 45, "revisión"));
    // pasado
    debeProgramarse("Consulta hoy a las 10:00, justo ahora", c,
            consulta(c, "M002", "V1", AHORA.toLocalDate(), 10, 0, "revisión"));
    noDebeProgramarse("Consulta hoy a las 9:30, que ya ha pasado", c,
            consulta(c, "M004", "V1", AHORA.toLocalDate(), 9, 30, "vómitos"));
    // especialidad
    debeProgramarse("Consulta de Kiwi (exótico) con Elena", c,
            consulta(c, "M003", "V3", LUNES19, 10, 0, "revisión anual"));
    noDebeProgramarse("Consulta de Kiwi (exótico) con Laura", c,
            consulta(c, "M003", "V1", MARTES20, 10, 0, "revisión anual"));
    noDebeProgramarse("Cirugía con Laura, que no es cirujana", c,
            cirugia(c, "M001", "V1", MARTES20, 9, 0, 60, "quiste"));
    // cirugía: el día anterior
    debeProgramarse("Cirugía mañana, sábado 17 (un día antes)", c,
            cirugia(c, "M004", "V2", AHORA.toLocalDate().plusDays(1), 9, 0, 60, "sutura"));
    noDebeProgramarse("Cirugía hoy a las 12:00 (no es el día anterior)", c,
            cirugia(c, "M001", "V2", AHORA.toLocalDate(), 12, 0, 60, "sutura"));
    // cirugía: termina como muy tarde a las 14:00
    debeProgramarse("Cirugía de 12:00 a 14:00, termina justo a las 14:00", c,
            cirugia(c, "M001", "V2", MARTES20, 12, 0, 120, "quiste"));
    noDebeProgramarse("Cirugía de 12:30 a 14:30", c, cirugia(c, "M002", "V2", MIERCOLES21, 12, 30, 120, "quiste"));
    // cirugía: de 30 a 240 minutos en tramos de 30
    debeProgramarse("Cirugía de 240 minutos (la máxima)", c,
            cirugia(c, "M002", "V2", JUEVES22, 9, 0, 240, "fractura"));
    noDebeProgramarse("Cirugía de 270 minutos", c, cirugia(c, "M004", "V2", VIERNES23, 9, 0, 270, "fractura"));
    noDebeProgramarse("Cirugía de 45 minutos (no es un tramo de 30)", c,
            cirugia(c, "M004", "V2", VIERNES23, 9, 0, 45, "sutura"));
    // estado de las agendas
    noDebeProgramarse("Consulta que pisa otra cita del mismo veterinario", c,
            consulta(c, "M002", "V1", LUNES19, 9, 15, "revisión"));
    noDebeProgramarse("Segunda cita de Toby con Laura el mismo día", c,
            consulta(c, "M001", "V1", LUNES19, 12, 0, "revisión"));
    // el veterinario y la mascota tienen que ser de la clínica
    Veterinario hugo = new Veterinario("V9", "Hugo Pérez", Especialidad.GENERAL);
    noDebeProgramarse("Veterinario que no es de la clínica", c,
            new Consulta(c.buscarMascota("M001"), hugo, MARTES20, LocalTime.of(10, 0), "cojera"));
    Mascota rex = new Mascota("M009", "Rex", "Eva Gil", Especie.PERRO, LocalDate.of(2021, 5, 5), 20000);
    noDebeProgramarse("Mascota que no es de la clínica", c,
            new Consulta(rex, c.buscarVeterinario("V1"), MARTES20, LocalTime.of(10, 0), "cojera"));

    String antes = estado(c);
    try {
        c.programar(null, AHORA);
        comprobar("programar(null, ahora)", false);
    } catch (ArgumentoException e) {
        comprobar("programar(null, ahora) (" + e.getMessage() + ")", estado(c).equals(antes));
    }
    try {
        c.programar(consulta(c, "M001", "V1", MARTES20, 10, 0, "cojera"), null);
        comprobar("programar(cita, null)", false);
    } catch (ArgumentoException e) {
        comprobar("programar(cita, null) (" + e.getMessage() + ")", estado(c).equals(antes));
    }
    CitaVeterinaria terminada = consulta(c, "M001", "V1", MARTES20, 10, 0, "cojera");
    terminada.terminar(Resultado.CANCELADA, "");
    try {
        c.programar(terminada, AHORA);
        comprobar("programar una cita ya terminada", false);
    } catch (ArgumentoException e) {
        comprobar("programar una cita ya terminada (" + e.getMessage() + ")", estado(c).equals(antes));
    }
}

void pruebasDesenlace() throws Exception {
    IO.println("\n--- Atender, no presentado y cancelar ---");
    Clinica c = clinicaDeEjemplo();
    c.programar(consulta(c, "M001", "V1", LUNES19, 9, 0, "cojera"), AHORA);
    c.programar(cirugia(c, "M001", "V2", MARTES20, 9, 0, 120, "quiste"), AHORA);
    c.programar(consulta(c, "M004", "V1", MIERCOLES21, 11, 0, "vómitos"), AHORA);
    c.programar(consulta(c, "M002", "V1", JUEVES22, 12, 0, "pérdida de apetito"), AHORA);

    CitaVeterinaria atendida = c.atender("v1", "m001", LUNES19, "Esguince leve, reposo",
            LocalDateTime.of(2026, 10, 19, 9, 0));
    comprobar("Atender justo a la hora de inicio: ATENDIDA, con notas y 35,00 €",
            atendida.getResultado() == Resultado.ATENDIDA && atendida.getNotas().equals("Esguince leve, reposo")
                    && atendida.ingreso() == 3500);
    comprobar("La cita atendida sale de la agenda y entra en el historial",
            !c.buscarVeterinario("V1").getAgenda().tieneCita("M001", LUNES19)
                    && c.getHistorial().contains(atendida));
    CitaVeterinaria operada = c.atender("V2", "M001", MARTES20, "", LocalDateTime.of(2026, 10, 23, 9, 0));
    comprobar("Atender la cirugía con notas vacías: 222,00 €", operada.ingreso() == 22200);
    CitaVeterinaria noVino = c.noPresentado("V1", "M004", MIERCOLES21, LocalDateTime.of(2026, 10, 21, 11, 5));
    comprobar("No presentado: NO_PRESENTADO, 0 € y pasa al historial",
            noVino.getResultado() == Resultado.NO_PRESENTADO && noVino.ingreso() == 0
                    && c.getHistorial().size() == 3);
    CitaVeterinaria cancelada = c.cancelar("V1", "M002", JUEVES22, LocalDateTime.of(2026, 10, 22, 11, 59));
    comprobar("Cancelar un minuto antes de empezar: CANCELADA, 0 € y pasa al historial",
            cancelada.getResultado() == Resultado.CANCELADA && cancelada.ingreso() == 0
                    && c.getHistorial().size() == 4 && c.citasDe("M002").isEmpty());

    Clinica e = escenario();
    int total = 0;
    for (CitaVeterinaria cita : e.getHistorial()) {
        total = total + cita.ingreso();
    }
    comprobar("Escenario del apartado 7: 5 citas en el historial, agendas vacías y 292,00 €",
            e.getHistorial().size() == 5 && e.citasEntre(LUNES19, DOMINGO25).isEmpty() && total == 29200);

    // lo que no se puede hacer
    Clinica d = clinicaDeEjemplo();
    d.programar(consulta(d, "M001", "V1", LUNES19, 9, 0, "cojera"), AHORA);
    String antes = estado(d);
    try {
        d.atender("V1", "M001", LUNES19, "", LocalDateTime.of(2026, 10, 19, 8, 59));
        comprobar("Atender una cita que aún no ha empezado", false);
    } catch (ClinicaException ex) {
        comprobar("Atender una cita que aún no ha empezado (" + ex.getMessage() + ")", estado(d).equals(antes));
    }
    try {
        d.noPresentado("V1", "M001", LUNES19, AHORA);
        comprobar("Marcar como no presentada una cita que aún no ha empezado", false);
    } catch (ClinicaException ex) {
        comprobar("Marcar como no presentada una cita que aún no ha empezado (" + ex.getMessage() + ")",
                estado(d).equals(antes));
    }
    try {
        d.cancelar("V1", "M001", LUNES19, LocalDateTime.of(2026, 10, 19, 9, 0));
        comprobar("Cancelar una cita que ya ha empezado", false);
    } catch (ClinicaException ex) {
        comprobar("Cancelar una cita que ya ha empezado (" + ex.getMessage() + ")", estado(d).equals(antes));
    }
    try {
        d.atender("V1", "M002", LUNES19, "", LocalDateTime.of(2026, 10, 19, 12, 0));
        comprobar("Atender una cita que no existe", false);
    } catch (ClinicaException ex) {
        comprobar("Atender una cita que no existe (" + ex.getMessage() + ")", estado(d).equals(antes));
    }
    try {
        d.cancelar("V9", "M001", LUNES19, AHORA);
        comprobar("Cancelar con un veterinario que no existe", false);
    } catch (ClinicaException ex) {
        comprobar("Cancelar con un veterinario que no existe (" + ex.getMessage() + ")", estado(d).equals(antes));
    }
    try {
        d.atender("V1", "M001", LUNES19, null, LocalDateTime.of(2026, 10, 19, 9, 0));
        comprobar("Atender con notas null", false);
    } catch (ArgumentoException ex) {
        comprobar("Atender con notas null (" + ex.getMessage() + ")", estado(d).equals(antes));
    }
    try {
        d.cancelar(null, "M001", LUNES19, AHORA);
        comprobar("Cancelar con veterinario null", false);
    } catch (ArgumentoException ex) {
        comprobar("Cancelar con veterinario null (" + ex.getMessage() + ")", estado(d).equals(antes));
    }
    try {
        d.noPresentado("V1", null, LUNES19, AHORA);
        comprobar("No presentado con mascota null", false);
    } catch (ArgumentoException ex) {
        comprobar("No presentado con mascota null (" + ex.getMessage() + ")", estado(d).equals(antes));
    }
    try {
        d.atender("V1", "M001", null, "", AHORA);
        comprobar("Atender con fecha null", false);
    } catch (ArgumentoException ex) {
        comprobar("Atender con fecha null (" + ex.getMessage() + ")", estado(d).equals(antes));
    }
    try {
        d.cancelar("V1", "M001", LUNES19, null);
        comprobar("Cancelar con ahora null", false);
    } catch (ArgumentoException ex) {
        comprobar("Cancelar con ahora null (" + ex.getMessage() + ")", estado(d).equals(antes));
    }
}

void pruebasPrimerHueco() throws Exception {
    IO.println("\n--- Primer hueco entre varios veterinarios ---");
    Clinica c = clinicaDeEjemplo();
    c.programar(consulta(c, "M001", "V1", LUNES19, 9, 0, "cojera"), AHORA);
    comprobar("General, 30 min: Laura está ocupada a las 9:00, así que Pablo (empata con Elena y va antes)",
            c.veterinarioConPrimerHueco(Especialidad.GENERAL, LUNES19, 30).getCodigo().equals("V2"));
    c.programar(consulta(c, "M002", "V2", LUNES19, 9, 0, "revisión"), AHORA);
    c.programar(consulta(c, "M004", "V3", LUNES19, 9, 0, "vómitos"), AHORA);
    Veterinario v = c.veterinarioConPrimerHueco(Especialidad.GENERAL, LUNES19, 30);
    comprobar("Si los tres empiezan ocupados, gana el primero que queda libre (Laura a las 9:30)",
            v.getCodigo().equals("V1") && v.getAgenda().primerHueco(LUNES19, 30).equals(LocalTime.of(9, 30)));
    comprobar("Cirugía: solo puede Pablo",
            c.veterinarioConPrimerHueco(Especialidad.CIRUGIA, LUNES19, 60).getCodigo().equals("V2"));
    comprobar("Exóticos: solo puede Elena",
            c.veterinarioConPrimerHueco(Especialidad.EXOTICOS, LUNES19, 45).getCodigo().equals("V3"));
    comprobar("El domingo devuelve null", c.veterinarioConPrimerHueco(Especialidad.GENERAL, DOMINGO25, 30) == null);
    comprobar("Si nadie tiene hueco devuelve null (los tres tienen ya una cita y no caben 11 h)",
            c.veterinarioConPrimerHueco(Especialidad.GENERAL, LUNES19, 660) == null);
    comprobar("Un día sin citas: Laura a las 9:00",
            c.veterinarioConPrimerHueco(Especialidad.GENERAL, MARTES20, 660).getCodigo().equals("V1"));
    try {
        c.veterinarioConPrimerHueco(null, LUNES19, 30);
        comprobar("veterinarioConPrimerHueco con especialidad null", false);
    } catch (ArgumentoException e) {
        comprobar("veterinarioConPrimerHueco con especialidad null (" + e.getMessage() + ")", true);
    }
    try {
        c.veterinarioConPrimerHueco(Especialidad.GENERAL, null, 30);
        comprobar("veterinarioConPrimerHueco con fecha null", false);
    } catch (ArgumentoException e) {
        comprobar("veterinarioConPrimerHueco con fecha null (" + e.getMessage() + ")", true);
    }
    try {
        c.veterinarioConPrimerHueco(Especialidad.GENERAL, LUNES19, 0);
        comprobar("veterinarioConPrimerHueco con duración 0", false);
    } catch (ArgumentoException e) {
        comprobar("veterinarioConPrimerHueco con duración 0 (" + e.getMessage() + ")", true);
    }
}

void pruebasFicheros() throws Exception {
    IO.println("\n--- Guardar y cargar ---");
    // carpeta temporal del sistema, para no dejar ficheros en el proyecto
    Path carpeta = Files.createTempDirectory("clinica");
    Clinica c = escenario();
    // añadimos una cita pendiente para que también haya citas en las agendas
    c.programar(consulta(c, "M001", "V1", LocalDate.of(2026, 10, 26), 10, 0, "revisión"), AHORA);
    GestorFicheros.guardar(c, carpeta);
    Clinica leida = GestorFicheros.cargar("Clínica Veterinaria", carpeta);
    comprobar("Se crea clinica.dat", Files.exists(carpeta.resolve(GestorFicheros.FICHERO)));
    comprobar("La clínica leída tiene los mismos datos", estado(leida).equals(estado(c))
            && leida.getNombre().equals("Clínica Veterinaria"));

    Mascota toby = leida.buscarMascota("M001");
    CitaVeterinaria pendiente = leida.citasDe("M001").get(0);
    boolean mismas = pendiente.getMascota() == toby
            && pendiente.getVeterinario() == leida.buscarVeterinario("V1");
    for (CitaVeterinaria cita : leida.getHistorial()) {
        mismas = mismas && cita.getMascota() == leida.buscarMascota(cita.getMascota().getId())
                && cita.getVeterinario() == leida.buscarVeterinario(cita.getVeterinario().getCodigo());
    }
    comprobar("Tras cargar, cada cita apunta al mismo objeto Mascota (y Veterinario) que las listas", mismas);
    comprobar("Las citas leídas conservan su tipo",
            pendiente instanceof Consulta && leida.getHistorial().get(3) instanceof Cirugia);

    try {
        GestorFicheros.cargar("Clínica Veterinaria", carpeta.resolve("no_existe"));
        comprobar("cargar sin fichero", false);
    } catch (IOException e) {
        comprobar("cargar sin fichero lanza IOException (" + e.getClass().getSimpleName() + ")", true);
    }
    // un fichero de objetos que no es una clínica
    Path otra = Files.createTempDirectory("otra");
    try (ObjectOutputStream salida = new ObjectOutputStream(
            new FileOutputStream(otra.resolve(GestorFicheros.FICHERO).toFile()))) {
        salida.writeObject("esto no es una clínica");
    }
    try {
        GestorFicheros.cargar("Clínica Veterinaria", otra);
        comprobar("cargar un fichero que no contiene una clínica", false);
    } catch (ClinicaException e) {
        comprobar("cargar un fichero que no contiene una clínica (" + e.getMessage() + ")", true);
    }
    // listas del tipo correcto pero con objetos que no son los esperados
    ArrayList<String> textos = new ArrayList<>();
    textos.add("V1");
    try (ObjectOutputStream salida = new ObjectOutputStream(
            new FileOutputStream(otra.resolve(GestorFicheros.FICHERO).toFile()))) {
        salida.writeObject(textos);
    }
    try {
        GestorFicheros.cargar("Clínica Veterinaria", otra);
        comprobar("cargar una lista de textos en vez de veterinarios", false);
    } catch (ClinicaException e) {
        comprobar("cargar una lista de textos en vez de veterinarios (" + e.getMessage() + ")", true);
    }
    // fichero cortado por la mitad (como si se hubiera copiado mal)
    byte[] bytes = Files.readAllBytes(carpeta.resolve(GestorFicheros.FICHERO));
    Files.write(otra.resolve(GestorFicheros.FICHERO), Arrays.copyOf(bytes, bytes.length / 2));
    try {
        GestorFicheros.cargar("Clínica Veterinaria", otra);
        comprobar("cargar un fichero cortado", false);
    } catch (IOException | ClinicaException e) {
        comprobar("cargar un fichero cortado (" + e.getClass().getSimpleName() + ")", true);
    }
    // fichero dañado: cambiamos cada byte, uno cada vez, y cargamos. Puede cargar bien
    // (si el byte era una letra de un nombre) o dar IOException o ClinicaException,
    // pero nunca otra excepción que cierre el programa
    boolean controlado = true;
    for (int i = 0; i < bytes.length && controlado; i++) {
        byte[] danado = bytes.clone();
        danado[i] = (byte) (danado[i] ^ 0xFF);
        Files.write(otra.resolve(GestorFicheros.FICHERO), danado);
        try {
            GestorFicheros.cargar("Clínica Veterinaria", otra);
        } catch (IOException | ClinicaException e) {
            // es lo que esperamos
        } catch (Exception e) {
            controlado = false;
            IO.println("       byte " + i + ": " + e);
        }
    }
    comprobar("Cambiando cualquier byte del fichero, cargar solo lanza IOException o ClinicaException",
            controlado);
    try {
        GestorFicheros.guardar(null, carpeta);
        comprobar("guardar(null, carpeta)", false);
    } catch (ArgumentoException e) {
        comprobar("guardar(null, carpeta) (" + e.getMessage() + ")", true);
    }
    try {
        GestorFicheros.guardar(c, null);
        comprobar("guardar(clinica, null)", false);
    } catch (ArgumentoException e) {
        comprobar("guardar(clinica, null) (" + e.getMessage() + ")", true);
    }
    try {
        GestorFicheros.cargar(null, carpeta);
        comprobar("cargar con nombre null", false);
    } catch (ArgumentoException e) {
        comprobar("cargar con nombre null (" + e.getMessage() + ")", true);
    }
    try {
        GestorFicheros.cargar("Clínica Veterinaria", null);
        comprobar("cargar con directorio null", false);
    } catch (ArgumentoException e) {
        comprobar("cargar con directorio null (" + e.getMessage() + ")", true);
    }
}

void pruebasInformeResumen() throws Exception {
    IO.println("\n--- euros ---");
    comprobar("euros(1250) = \"12,50 €\"", Clinica.euros(1250).equals("12,50 €"));
    comprobar("euros(0), euros(5) y euros(29200)",
            Clinica.euros(0).equals("0,00 €") && Clinica.euros(5).equals("0,05 €")
                    && Clinica.euros(29200).equals("292,00 €"));
    comprobar("euros con un importe negativo", Clinica.euros(-1250).equals("-12,50 €"));

    IO.println("\n--- Informe: cabecera y resumen ---");
    List<String> lineas = informe(escenario(), LUNES19, DOMINGO25);
    String[] cabecera = {
            "======================================================================",
            "INFORME DE ACTIVIDAD - Clínica Veterinaria",
            "Periodo: 19/10/2026 a 25/10/2026",
            "======================================================================",
            ""};
    comprobarLineas("Cabecera del informe del apartado 5", lineas, 0, cabecera);
    String[] resumen = {
            "RESUMEN",
            "  Citas atendidas                             3",
            "  No presentados                              1",
            "  Canceladas                                  1",
            "  Tasa de no presentados                 25,0 %",
            "  Tiempo atendido                    3 h 15 min",
            "  INGRESOS                             292,00 €"};
    comprobarLineas("Resumen con las cifras del apartado 5", lineas, 5, resumen);

    List<String> vacio = informe(escenario(), LocalDate.of(2026, 11, 2), LocalDate.of(2026, 11, 8));
    String[] resumenVacio = {
            "RESUMEN",
            "  Citas atendidas                             0",
            "  No presentados                              0",
            "  Canceladas                                  0",
            "  Tasa de no presentados                  0,0 %",
            "  Tiempo atendido                    0 h 00 min",
            "  INGRESOS                               0,00 €"};
    comprobarLineas("Periodo sin actividad: todo a cero y sin dividir entre cero", vacio, 5, resumenVacio);

    try {
        informe(escenario(), DOMINGO25, LUNES19);
        comprobar("escribirInforme con desde posterior a hasta", false);
    } catch (ArgumentoException e) {
        comprobar("escribirInforme con desde posterior a hasta (" + e.getMessage() + ")", true);
    }
    try {
        informe(null, LUNES19, DOMINGO25);
        comprobar("escribirInforme con clínica null", false);
    } catch (ArgumentoException e) {
        comprobar("escribirInforme con clínica null (" + e.getMessage() + ")", true);
    }
    try {
        informe(escenario(), null, DOMINGO25);
        comprobar("escribirInforme con fecha null", false);
    } catch (ArgumentoException e) {
        comprobar("escribirInforme con fecha null (" + e.getMessage() + ")", true);
    }
    try {
        GestorFicheros.escribirInforme(escenario(), LUNES19, DOMINGO25, null);
        comprobar("escribirInforme con fichero null", false);
    } catch (ArgumentoException e) {
        comprobar("escribirInforme con fichero null (" + e.getMessage() + ")", true);
    }
}

void pruebasInformeCompleto() throws Exception {
    IO.println("\n--- Informe: el resto de secciones ---");
    List<String> lineas = informe(escenario(), LUNES19, DOMINGO25);
    String[] resto = {
            "",
            "ACTIVIDAD POR VETERINARIO",
            "  Cód.  Nombre           Atendidas        Tiempo  Ocupación    Ingresos",
            "  V1    Laura Martín             1    0 h 30 min      0,8 %     35,00 €",
            "  V2    Pablo Ortega             1    2 h 00 min      3,0 %    222,00 €",
            "  V3    Elena Sanz               1    0 h 45 min      1,1 %     35,00 €",
            "",
            "CITAS ATENDIDAS POR TIPO",
            "  Consulta         2      70,00 €",
            "  Cirugía          1     222,00 €",
            "",
            "CITAS ATENDIDAS POR ESPECIE",
            "  Perro            2",
            "  Gato             0",
            "  Exótico          1",
            "",
            "MASCOTA CON MÁS CITAS ATENDIDAS",
            "  M001 Toby (Perro) - Ana García: 2 citas"};
    comprobarLineas("Informe completo con las cifras del apartado 5", lineas, 12, resto);
    comprobar("El informe no tiene más líneas", lineas.size() == 12 + resto.length);

    List<String> vacio = informe(escenario(), LocalDate.of(2026, 11, 2), LocalDate.of(2026, 11, 8));
    String[] restoVacio = {
            "",
            "ACTIVIDAD POR VETERINARIO",
            "  Cód.  Nombre           Atendidas        Tiempo  Ocupación    Ingresos",
            "  V1    Laura Martín             0    0 h 00 min      0,0 %      0,00 €",
            "  V2    Pablo Ortega             0    0 h 00 min      0,0 %      0,00 €",
            "  V3    Elena Sanz               0    0 h 00 min      0,0 %      0,00 €",
            "",
            "CITAS ATENDIDAS POR TIPO",
            "  Consulta         0       0,00 €",
            "  Cirugía          0       0,00 €",
            "",
            "CITAS ATENDIDAS POR ESPECIE",
            "  Perro            0",
            "  Gato             0",
            "  Exótico          0",
            "",
            "MASCOTA CON MÁS CITAS ATENDIDAS",
            "  Ninguna"};
    comprobarLineas("Periodo sin actividad: «Ninguna» y todo a cero", vacio, 12, restoVacio);

    // un periodo que es solo un domingo: 0 días de apertura, la ocupación no divide entre cero
    List<String> domingo = informe(escenario(), DOMINGO25, DOMINGO25);
    comprobar("Un periodo de solo un domingo no divide entre cero",
            domingo.get(15).equals("  V1    Laura Martín             0    0 h 00 min      0,0 %      0,00 €"));

    // del lunes 19 al miércoles 28 son 10 días con un domingo: 9 días de apertura.
    // V2: 120 min de 9 * 660 = 5940 -> 2,0 %
    List<String> diezDias = informe(escenario(), LUNES19, LocalDate.of(2026, 10, 28));
    comprobar("Lunes 19 a miércoles 28: cuenta 9 días de apertura",
            diezDias.get(16).equals("  V2    Pablo Ortega             1    2 h 00 min      2,0 %    222,00 €"));

    // el periodo más grande posible: no se queda colgado ni falla al pasar de LocalDate.MAX
    List<String> todo = informe(escenario(), LocalDate.MIN, LocalDate.MAX);
    comprobar("Informe de LocalDate.MIN a LocalDate.MAX: mismas líneas y ocupación casi cero",
            todo.size() == 12 + resto.length
                    && todo.get(15).equals("  V1    Laura Martín             1    0 h 30 min      0,0 %     35,00 €"));

    // empate: Kiwi tiene 1 cita y Misi también; gana la primera dada de alta (Misi, M002)
    Clinica c = clinicaDeEjemplo();
    CitaVeterinaria kiwi = consulta(c, "M003", "V3", LUNES19, 10, 0, "revisión anual");
    kiwi.terminar(Resultado.ATENDIDA, "");
    CitaVeterinaria misi = consulta(c, "M002", "V1", MARTES20, 10, 0, "revisión");
    misi.terminar(Resultado.ATENDIDA, "");
    c.addHistorial(kiwi);
    c.addHistorial(misi);
    List<String> empate = informe(c, LUNES19, DOMINGO25);
    comprobar("Empate: gana la primera mascota dada de alta",
            empate.get(empate.size() - 1).equals("  M002 Misi (Gato) - Bruno López: 1 cita"));
}
