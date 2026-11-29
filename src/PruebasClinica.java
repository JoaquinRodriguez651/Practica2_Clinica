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


