package Finanzas;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.time.LocalDate;
import java.util.HashMap;
import Medicina.Medicamento;
import Stock.ControlFacturas;
import Stock.ControlInventario;

public class ControlFinanzas implements Reportable {

    // Patrón Singleton
    private static ControlFinanzas instancia;

    private final EscrituraCSVVentas csv = new EscrituraCSVVentas();
    private HashMap<String, RegistroVenta> ventas = new HashMap<>();
    private int siguienteId = 1;

    private ControlFinanzas() {
        try {
            ventas = csv.cargar("ventas.csv");
            for (RegistroVenta v : ventas.values()) {
                siguienteId = Math.max(siguienteId, v.getId() + 1);
            }
            System.out.println("Se cargaron las ventas correctamente");
        } catch (NoSuchFileException e) {
            System.out.println("No hay historial de ventas todavía, se empieza en $0.00.");
        } catch (Exception e) {
            System.out.println("Hubo un problema al cargar ventas.csv: " + e.getMessage());
        }
    }

    public static ControlFinanzas getInstance() {
        if (instancia == null) {
            instancia = new ControlFinanzas();
        }
        return instancia;
    }

    public void registrarVenta(LocalDate fecha, String cliente, double total) {
        RegistroVenta nueva = new RegistroVenta(siguienteId++, fecha, cliente, total);
        ventas.put(String.valueOf(nueva.getId()), nueva);
        guardarCambios();
    }

    // Punto 1 de la propuesta: Ingresos del periodo (ej. últimos 7 días)
    public double calcularIngresos(int dias) {
        LocalDate limite = LocalDate.now().minusDays(dias - 1); //hoy cuenta como dia 1
        double totalIngresos = 0;
        for (RegistroVenta v : ventas.values()) {
            if (!v.getFecha().isBefore(limite)) {
                totalIngresos += v.getTotal();
            }
        }
        return totalIngresos;
    }

    // Punto 2 de la propuesta: Margen de utilidad (Ingresos vs Costo a proveedores)
    @Override
    public void generarReporte(int dias) {
        double ingresos = calcularIngresos(dias);
        double costos = ControlFacturas.calcularCostosPeriodo(dias);
        double utilidad = ingresos - costos;
        double margenPorcentaje = (ingresos > 0) ? (utilidad / ingresos) * 100.0 : 0.0;

        System.out.println("\n=== RESUMEN FINANCIERO (ÚLTIMOS " + dias + " DÍAS) ===");
        System.out.printf("Ingresos por ventas (facturación): $%.2f%n", ingresos);
        System.out.printf("Costo de adquisición a proveedores: $%.2f%n", costos);
        System.out.println("----------------------------------------------");
        System.out.printf("Utilidad neta:                     $%.2f%n", utilidad);
        System.out.printf("Margen de utilidad:                %.2f%%%n", margenPorcentaje);
        System.out.println("==============================================");
    }

    // Punto 3A de la propuesta: Cuadre de caja
    public void cuadrarCaja(double efectivoContado, int dias) {
        double esperado = calcularIngresos(dias);
        double diferencia = efectivoContado - esperado;

        System.out.println("\n--- CUADRE DE CAJA ---");
        System.out.printf("Registrado en sistema: $%.2f%n", esperado);
        System.out.printf("Efectivo físico en caja: $%.2f%n", efectivoContado);
        if (Math.abs(diferencia) < 0.01) {
            System.out.println("Estado: CUADRE EXACTO (sin diferencias).");
        } else if (diferencia > 0) {
            System.out.printf("Estado: SOBRANTE de $%.2f%n", diferencia);
        } else {
            System.out.printf("Estado: FALTANTE de $%.2f%n", Math.abs(diferencia));
        }
    }

    //regresa la diferencia (fisico - sistema), 0 si cuadra
    public int cuadrarInventario(String nombreMedicamento, int conteoFisico) {
        Medicamento med = ControlInventario.buscarMedicamento(nombreMedicamento);
        if (med == null) {
            System.out.println("No se encontró el medicamento '" + nombreMedicamento + "' en el sistema.");
            return 0;
        }
        int stockSistema = med.getStock();
        int diferencia = conteoFisico - stockSistema;

        System.out.println("\n--- CUADRE DE INVENTARIO: " + med.getNombre() + " ---");
        System.out.println("Stock en pantalla (sistema): " + stockSistema);
        System.out.println("Conteo físico en estante:    " + conteoFisico);
        if (diferencia == 0) {
            System.out.println("Estado: INVENTARIO CUADRADO AL 100%.");
        } else {
            System.out.println("Diferencia detectada: " + (diferencia > 0 ? "+" + diferencia : diferencia) + " unidades.");
        }
        return diferencia;
    }

    public void ajustarStock(String nombreMedicamento, int conteoFisico) {
        Medicamento med = ControlInventario.buscarMedicamento(nombreMedicamento);
        if (med == null) {
            return;
        }
        med.setStock(conteoFisico);
        ControlInventario.guardarCambios();
        System.out.println("Stock actualizado en el sistema al conteo físico real.");
    }

    private void guardarCambios() {
        try {
            csv.guardar(ventas, "ventas.csv");
        } catch (IOException e) {
            System.out.println("No se pudieron guardar las ventas: " + e.getMessage());
        }
    }
}