// Práctica 2 - Hito 3: aplicación de consola de la clínica veterinaria.
// Es el único sitio del programa donde se mira la fecha y hora del ordenador
// (LocalDate.now() y LocalDateTime.now()); al resto de clases se les pasa como argumento.

final String NOMBRE = "Clínica Veterinaria";
final Path DATOS = Path.of("datos");
// STRICT hace que una fecha imposible como 31/02/2026 dé error en vez de cambiarse por 28/02
final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("d/M/uuuu").withResolverStyle(ResolverStyle.STRICT);

Clinica clinica;

void main() {
    try {
        clinica = cargarClinica();
    } catch (ArgumentoException | ClinicaException e) {
        // solo pasaría si los datos de la clínica de ejemplo estuvieran mal escritos
        IO.println("No se ha podido crear la clínica: " + e.getMessage());
        return;
    }
    boolean seguir = true;
    while (seguir) {
        mostrarMenu();
        int opcion = leerEntero("Opción: ");
        // Los errores de las normas o de los datos se muestran y se vuelve al menú
        try {
            seguir = ejecutar(opcion);
        } catch (ClinicaException | ArgumentoException e) {
            IO.println("No se ha podido hacer: " + e.getMessage());
        } catch (IOException e) {
            // escribimos e entero porque algunas IOException no traen mensaje y saldría "null"
            IO.println("Error con el fichero: " + e);
        }
    }
    IO.println("¡Hasta pronto!");
}

void mostrarMenu() {
    IO.println();
    IO.println("===== " + NOMBRE + " =====");
    IO.println(" 1. Ver veterinarios");
    IO.println(" 2. Ver mascotas");
    IO.println(" 3. Dar de alta una mascota");
    IO.println(" 0. Guardar y salir");
}

// Ejecuta una opción del menú. Devuelve false cuando hay que terminar.
boolean ejecutar(int opcion) throws ClinicaException, ArgumentoException, IOException {
    switch (opcion) {
        case 1 -> verVeterinarios();
        case 2 -> verMascotas();
        case 3 -> altaMascota();
        case 0 -> {
            GestorFicheros.guardar(clinica, DATOS);
            IO.println("Datos guardados en " + DATOS.resolve(GestorFicheros.FICHERO));
            return false;
        }
        default -> IO.println("Opción no válida");
    }
    return true;
}

// ---------- arranque ----------

// Si hay datos guardados los carga; si no hay o no se pueden leer, crea la clínica de ejemplo
Clinica cargarClinica() throws ArgumentoException, ClinicaException {
    if (Files.exists(DATOS.resolve(GestorFicheros.FICHERO))) {
        try {
            Clinica c = GestorFicheros.cargar(NOMBRE, DATOS);
            IO.println("Datos cargados de " + DATOS.resolve(GestorFicheros.FICHERO));
            return c;
        } catch (IOException | ClinicaException | ArgumentoException e) {
            IO.println("No se han podido cargar los datos: " + e);
        }
    } else {
        IO.println("No hay datos guardados.");
    }
    IO.println("Se crea la clínica de ejemplo.");
    return clinicaDeEjemplo();
}

Clinica clinicaDeEjemplo() throws ArgumentoException, ClinicaException {
    Clinica c = new Clinica(NOMBRE);
    c.addVeterinario(new Veterinario("V1", "Laura Martín", Especialidad.GENERAL));
    c.addVeterinario(new Veterinario("V2", "Pablo Ortega", Especialidad.CIRUGIA));
    c.addVeterinario(new Veterinario("V3", "Elena Sanz", Especialidad.EXOTICOS));
    c.addMascota(new Mascota("M001", "Toby", "Ana García", Especie.PERRO, LocalDate.of(2020, 3, 15), 28000));
    c.addMascota(new Mascota("M002", "Misi", "Bruno López", Especie.GATO, LocalDate.of(2022, 6, 1), 4000));
    c.addMascota(new Mascota("M003", "Kiwi", "Carla Ruiz", Especie.EXOTICO, LocalDate.of(2024, 1, 10), 1800));
    c.addMascota(new Mascota("M004", "Luna", "Diego Martín", Especie.PERRO, LocalDate.of(2025, 2, 20), 8000));
    return c;
}

// ---------- opciones 1 a 3 ----------

void verVeterinarios() {
    for (Veterinario v : clinica.getVeterinarios()) {
        IO.println("  " + v);
    }
}

void verMascotas() throws ArgumentoException {
    LocalDate hoy = LocalDate.now();
    for (Mascota m : clinica.getMascotas()) {
        int edad = m.getEdad(hoy);
        String anios = " años, ";
        if (edad == 1) {
            anios = " año, ";
        }
        IO.println("  " + m + ", " + edad + anios + kilos(m.getPeso()));
    }
}

void altaMascota() throws ArgumentoException, ClinicaException {
    Especie especie = elegirEspecie();
    String id = leerTextoObligatorio("Identificador (por ejemplo M005): ");
    if (clinica.buscarMascota(id) != null) {
        IO.println("Ya existe una mascota con el identificador " + id);
        return;
    }
    String nombre = leerTextoObligatorio("Nombre: ");
    String propietario = leerTextoObligatorio("Propietario: ");
    LocalDate nacimiento = leerFecha("Fecha de nacimiento (dd/mm/aaaa): ");
    if (nacimiento.isAfter(LocalDate.now())) {
        IO.println("La fecha de nacimiento no puede ser posterior a hoy");
        return;
    }
    int peso = leerEntero("Peso en gramos: ");
    clinica.addMascota(new Mascota(id, nombre, propietario, especie, nacimiento, peso));
    IO.println("Mascota dada de alta");
}

// ---------- pedir datos al usuario ----------

// Lee una línea. Si se cierra la entrada (Ctrl+D), guarda y termina para no quedarse en un bucle
String leerTexto(String mensaje) {
    String linea = IO.readln(mensaje);
    if (linea == null) {
        IO.println("\nSe ha cerrado la entrada: se guardan los datos y se sale.");
        try {
            GestorFicheros.guardar(clinica, DATOS);
        } catch (ArgumentoException | IOException e) {
            IO.println("No se han podido guardar los datos: " + e);
        }
        System.exit(0);
    }
    return linea.trim();
}

String leerTextoObligatorio(String mensaje) {
    String texto = leerTexto(mensaje);
    while (texto.isEmpty()) {
        IO.println("No puede quedar vacío");
        texto = leerTexto(mensaje);
    }
    return texto;
}

// Si no es un número entero, lo vuelve a pedir
int leerEntero(String mensaje) {
    while (true) {
        try {
            return Integer.parseInt(leerTexto(mensaje));
        } catch (NumberFormatException e) {
            IO.println("Escribe un número entero");
        }
    }
}

// Pide un número entre min y max, ambos incluidos
int leerOpcion(String mensaje, int min, int max) {
    int n = leerEntero(mensaje);
    while (n < min || n > max) {
        IO.println("Escribe un número entre " + min + " y " + max);
        n = leerEntero(mensaje);
    }
    return n;
}

LocalDate leerFecha(String mensaje) {
    while (true) {
        try {
            LocalDate fecha = LocalDate.parse(leerTexto(mensaje), FORMATO_FECHA);
            // el formato acepta cualquier año, pero años como 0001 o 9999 no tienen sentido aquí
            if (fecha.getYear() >= 1900 && fecha.getYear() <= 2100) {
                return fecha;
            }
            IO.println("El año tiene que estar entre 1900 y 2100");
        } catch (DateTimeParseException e) {
            IO.println("Fecha no válida. Escríbela como dd/mm/aaaa, por ejemplo 19/10/2026");
        }
    }
}

// Muestra los valores del enumerado y pide uno por su número
Especie elegirEspecie() {
    Especie[] especies = Especie.values();
    for (int i = 0; i < especies.length; i++) {
        IO.println("  " + (i + 1) + ". " + especies[i].getNombre());
    }
    return especies[leerOpcion("Especie: ", 1, especies.length) - 1];
}

// ---------- formato ----------

// 1800 gramos como "1,8 kg"
String kilos(int gramos) {
    return gramos / 1000 + "," + gramos % 1000 / 100 + " kg";
}
