package Stock;

import java.time.LocalDate;
import java.util.ArrayList;

public class Factura{
    private String proveedor;
    private int numero;
    private double montoTotal;
    private LocalDate fecha;
    private ArrayList<Lote> lotes;

    public Factura(String proveedor, int numero, double montoTotal) {
        this.proveedor = proveedor;
        this.numero = numero;
        this.montoTotal = montoTotal;
        this.fecha = LocalDate.now();
        this.lotes = new ArrayList<>();
    }

    public Factura(String proveedor, int numero, double montoTotal, LocalDate fecha) {
        this.proveedor = proveedor;
        this.numero = numero;
        this.montoTotal = montoTotal;
        this.fecha = fecha;
        this.lotes = new ArrayList<>();
    }

    public String getProveedor() {
        return proveedor;
    }
    public void setProveedor(String proveedor) {
        this.proveedor = proveedor;
    }

    public int getNumero() {
        return numero;
    }
    public void setNumero(int numero) {
        this.numero = numero;
    }

    public double getMontoTotal() {
        return montoTotal;
    }
    public void setMontoTotal(double montoTotal) {
        this.montoTotal = montoTotal;
    }

    public LocalDate getFecha() {
        return fecha;
    }
    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public ArrayList<Lote> getLotes() {
        return lotes;
    }
    public void setLotes(ArrayList<Lote> lotes) {
        this.lotes = lotes;
    }

    public void agregarLote(Lote lote) {
        lote.setNumeroFactura(numero);
        lotes.add(lote);
    }

    public void mostrarFactura() {
        System.out.println("Factura: " + numero);
        System.out.println("Proveedor: " + proveedor);
        System.out.println("Fecha: " + fecha);
        System.out.println("Monto total: $" + montoTotal);
        if (lotes.isEmpty()) {
            System.out.println("Sin lotes registrados");
        } else {
            System.out.println("Lotes:");
            for (Lote lote : lotes) {
                lote.mostrarLote();
            }
        }
    }
}