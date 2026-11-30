package Clientela;

import java.time.LocalDate;
import java.util.ArrayList;

public class Historial {
    private ArrayList<Compra> compras;

    public Historial() {
        this.compras = new ArrayList<>();
    }

    public ArrayList<Compra> getCompras() {
        return compras;
    }

    public Compra buscarCompra(LocalDate fecha) {
        for (Compra compra : compras) {
            if (compra.getFecha().isEqual(fecha)) {
                return compra;
            }
        }
        System.out.println("No se encontro ninguna compra con esta fecha");
        return null;
    }

    public void agregarCompra(Compra compra) {
        compras.add(compra);
    }

    public int cajasRecientes(String nombreMedicamento, int dias) {
        LocalDate limite = LocalDate.now().minusDays(dias);
        int total = 0;
        for (Compra compra : compras) {
            if (compra.getMedicamento().getNombre().equalsIgnoreCase(nombreMedicamento.trim()) && !compra.getFecha().isBefore(limite)) {
                total += compra.getCantidadCajas();
            }
        }
        return total;
    }

    public void mostrarHistorial() {
        if (compras.isEmpty()) {
            System.out.println("El cliente no tiene compras registradas");
            return;
        }
        for (Compra compra : compras) {
            System.out.println("_");
            compra.mostrarCompra();
        }
    }
}