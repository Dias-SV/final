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

        //se le regresan sus lotes a cada factura
        for (Lote l : ControlLotes.lotes.values()) {
            Factura f = facturas.get(String.valueOf(l.getNumeroFactura()));
            if (f != null) {
                f.getLotes().add(l);
            }
        }
    }

    public static void agregarFactura(Factura factura) {
        facturas.put(String.valueOf(factura.getNumero()), factura);
        guardarCambios();
    }

    public static Factura buscarFactura(int numero) {
        return facturas.get(String.valueOf(numero));
    }

    public static void verFacturas() {
        if (facturas.isEmpty()) {
            System.out.println("No hay facturas registradas.");
            return;
        }
        for (Factura f : facturas.values()) {
            System.out.printf("%d | %s | $%.2f | %s | lotes: %d%n", f.getNumero(), f.getProveedor(),
                f.getMontoTotal(), f.getFecha(), f.getLotes().size());
        }
    }

    public static double calcularCostosPeriodo(int dias) {
        LocalDate limite = LocalDate.now().minusDays(dias - 1); //hoy cuenta como dia 1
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