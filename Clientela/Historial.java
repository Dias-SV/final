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
        //si ya compro el mismo medicamento ese dia se suman las cajas,
        //asi la clave del CSV (cliente|fecha|medicamento) no se repite
        for (Compra c : compras) {
            if (c.getFecha().isEqual(compra.getFecha())
                    && c.getMedicamento().getNombre().equalsIgnoreCase(compra.getMedicamento().getNombre())) {
                c.setCantidadCajas((short) (c.getCantidadCajas() + compra.getCantidadCajas()));
                return;
            }
        }
        compras.add(compra);
        compras.sort((a, b) -> a.getFecha().compareTo(b.getFecha()));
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