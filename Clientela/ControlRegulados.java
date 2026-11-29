package Clientela;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import Archivos.EscrituraCSV;
import Exceptions.VentaRestringidaException;
import Medicina.Medicamento;

/**
 * Modulo de medicamentos regulados (COFEPRIS) y expediente de pacientes.
 * - Regulados: guarda que medicamentos son antibioticos/controlados y sus limites
 *   (por venta y por paciente en 30 dias). Se identifican por nombre, asi que no
 *   hace falta modificar la clase Medicamento.
 * - Expediente: registra cada dispensacion (fecha, medicamento, concentracion,
 *   cajas, receta) ligada a un paciente, para auditoria.
 * Persistencia: regulados.csv y expediente.csv (reutiliza Archivos.EscrituraCSV).
 */
public class ControlRegulados {

    private static final String RUTA_REGLAS = "regulados.csv";
    private static final String RUTA_EXPEDIENTE = "expediente.csv";
    private static final int DIAS_VENTANA = 30;

    private static final CSVReglas csvReglas = new CSVReglas();
    private static final CSVExpediente csvExpediente = new CSVExpediente();
    private static HashMap<String, Regla> reglas = new HashMap<>();
    private static ArrayList<Registro> expediente = new ArrayList<>();
    private static int siguienteId = 1;

    static {
        try {
            reglas = csvReglas.cargar(RUTA_REGLAS);
            System.out.println("Se cargaron los medicamentos regulados correctamente");
        } catch (NoSuchFileException e) {
            System.out.println("No hay medicamentos regulados guardados todavia.");
        } catch (IllegalArgumentException e) {
            System.out.println("El CSV de regulados tiene un dato mal escrito: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Hubo un problema con el archivo de regulados");
        }

        try {
            HashMap<String, Registro> cargados = csvExpediente.cargar(RUTA_EXPEDIENTE);
            expediente = new ArrayList<>(cargados.values());
            expediente.sort((a, b) -> Integer.compare(a.getId(), b.getId()));
            for (Registro r : expediente) {
                siguienteId = Math.max(siguienteId, r.getId() + 1);
            }
            System.out.println("Se cargo el expediente de pacientes correctamente");
        } catch (NoSuchFileException e) {
            System.out.println("No hay expediente guardado todavia.");
        } catch (NumberFormatException | DateTimeParseException e) {
            System.out.println("El CSV del expediente tiene un dato mal escrito: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Hubo un problema con el archivo del expediente");
        }
    }

    // ------------------------------------------------------- utilidades

    static String normalizar(String texto) {
        return texto.trim().replaceAll("\\s+", " ").toLowerCase();
    }

    private static String clavePaciente(Cliente cliente) {
        return normalizar(cliente.getNombre() + " " + cliente.getApellido());
    }

    // ------------------------------------------------- medicamentos regulados

    public static void marcarRegulado(String medicamento, Tipo tipo, int limitePorVenta, int limiteMensual) {
        if (limitePorVenta <= 0 || limiteMensual <= 0) {
            throw new IllegalArgumentException("Los limites deben ser mayores a cero");
        }
        reglas.put(normalizar(medicamento), new Regla(medicamento.trim(), tipo, limitePorVenta, limiteMensual));
        guardarReglas();
    }

    public static void quitarRegulacion(String medicamento) {
        reglas.remove(normalizar(medicamento));
        guardarReglas();
    }

    public static boolean esRegulado(String medicamento) {
        return reglas.containsKey(normalizar(medicamento));
    }

    /** Regla del medicamento, o null si es de venta libre. */
    public static Regla getRegla(String medicamento) {
        return reglas.get(normalizar(medicamento));
    }

    /**
     * Valida que se pueda vender un medicamento. Si no esta regulado no hace nada.
     * Si lo esta, exige cliente registrado, folio de receta y respeta los limites.
     *
     * @param cantidadTotal cajas de este medicamento que llevara la venta en total
     */
    public static void validarVenta(Cliente cliente, String medicamento, int cantidadTotal,String folioReceta, LocalDate fecha) throws VentaRestringidaException {
        Regla regla = getRegla(medicamento);
        if (regla == null) {
            return;
        }
        if (cliente == null) {
            throw new VentaRestringidaException(medicamento + " (" + regla.getTipo().getEtiqueta()+ ") solo se vende a un cliente registrado");
        }
        if (folioReceta == null || folioReceta.isBlank()) {
            throw new VentaRestringidaException(medicamento + " (" + regla.getTipo().getEtiqueta()+ ") requiere folio de receta");
        }
        if (cantidadTotal > regla.getLimitePorVenta()) {
            throw new VentaRestringidaException("Maximo " + regla.getLimitePorVenta()+ " caja(s) de " + medicamento + " por venta");
        }
        int previas = cajasRecientes(cliente, medicamento, fecha);
        if (previas + cantidadTotal > regla.getLimiteMensual()) {
            throw new VentaRestringidaException("El paciente ya recibio " + previas + " caja(s) de "+ medicamento + " en los ultimos " + DIAS_VENTANA + " dias; limite: "+ regla.getLimiteMensual());
        }
    }

    // ------------------------------------------------ expediente de pacientes

    /** Cajas de un medicamento que el paciente recibio en los ultimos 30 dias. */
    public static int cajasRecientes(Cliente cliente, String medicamento, LocalDate hoy) {
        String paciente = clavePaciente(cliente);
        String med = normalizar(medicamento);
        LocalDate desde = hoy.minusDays(DIAS_VENTANA);
        int total = 0;
        for (Registro r : expediente) {
            if (r.getPaciente().equals(paciente) && normalizar(r.getMedicamento()).equals(med)&& !r.getFecha().isBefore(desde)) {
                total += r.getCajas();
            }
        }
        return total;
    }

    /** Anota una dispensacion en el expediente del paciente y la guarda en disco. */
    public static void registrarDispensacion(Cliente cliente, Medicamento med, int cajas, double precioUnitario, LocalDate fecha, String folioReceta) {
        if (cajas <= 0) {
            throw new IllegalArgumentException("Las cajas deben ser mayores a cero");
        }
        expediente.add(new Registro(siguienteId++, fecha, clavePaciente(cliente), med.getNombre(),med.getFicha().getConcentracion(), cajas, precioUnitario,folioReceta == null ? "" : folioReceta.trim()));
        guardarExpediente();
    }

    public static ArrayList<Registro> getHistorial(Cliente cliente) {
        ArrayList<Registro> resultado = new ArrayList<>();
        if (cliente == null) {
            return resultado;
        }
        String paciente = clavePaciente(cliente);
        for (Registro r : expediente) {
            if (r.getPaciente().equals(paciente)) {
                resultado.add(r);
            }
        }
        return resultado;
    }

    public static void mostrarHistorial(Cliente cliente) {
        if (cliente == null) {
            System.out.println("No se encontro al cliente.");
            return;
        }
        ArrayList<Registro> historial = getHistorial(cliente);
        System.out.println("Expediente de " + cliente.getNombre() + " " + cliente.getApellido() + ":");
        if (historial.isEmpty()) {
            System.out.println("El paciente no tiene compras registradas.");
            return;
        }
        for (Registro r : historial) {
            r.mostrar();
            System.out.println("-----");
        }
    }

    // --------------------------------------------------------- persistencia

    private static void guardarReglas() {
        try {
            csvReglas.guardar(reglas, RUTA_REGLAS);
        } catch (IOException e) {
            System.out.println("No se pudieron guardar los regulados: " + e.getMessage());
        }
    }

    private static void guardarExpediente() {
        try {
            LinkedHashMap<String, Registro> tabla = new LinkedHashMap<>();
            for (Registro r : expediente) {
                tabla.put(String.valueOf(r.getId()), r);
            }
            csvExpediente.guardar(tabla, RUTA_EXPEDIENTE);
        } catch (IOException e) {
            System.out.println("No se pudo guardar el expediente: " + e.getMessage());
        }
    }
}