package Stock;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;

public class ControlFacturas {
    public static final EscrituraCSVFacturas csv = new EscrituraCSVFacturas();
    public static HashMap<String, Factura> facturas = new HashMap<>();

    static {
        try {
            facturas = csv.cargar("facturas.csv");
            System.out.println("Se cargaron las facturas correctamente");
        } catch (NoSuchFileException e) {
            System.out.println("El archivo de facturas no existe todavía, se empieza sin facturas.");
        } catch (NumberFormatException | DateTimeParseException e) {
            System.out.println("El CSV de facturas tiene un dato mal escrito: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Hubo un problema con el archivo de facturas.");
        }
    }

    public static void agregarFactura(Factura factura) {
        facturas.put(String.valueOf(factura.getNumero()), factura);
        guardarCambios();
    }

    public static double calcularCostosPeriodo(int dias) {
        LocalDate limite = LocalDate.now().minusDays(dias);
        double totalCostos = 0;
        for (Factura f : facturas.values()) {
            if (!f.getFecha().isBefore(limite)) {
                totalCostos += f.getMontoTotal();
            }
        }
        return totalCostos;
    }

    public static void guardarCambios() {
        try {
            csv.guardar(facturas, "facturas.csv");
        } catch (IOException e) {
            System.out.println("No se pudieron guardar las facturas: " + e.getMessage());
        }
    }
}