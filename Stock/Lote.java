package Stock;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Lote {
    private int numeroLote;
    private String nombreMedicamento;
    private int numeroFactura;
    private int cantidad;
    private LocalDate fechaCaducidad;

    public Lote(int numeroLote, String nombreMedicamento, int numeroFactura, int cantidad, LocalDate fechaCaducidad) {
        this.numeroLote = numeroLote;
        this.nombreMedicamento = nombreMedicamento;
        this.numeroFactura = numeroFactura;
        this.cantidad = cantidad;
        this.fechaCaducidad = fechaCaducidad;
    }

    public int getNumeroLote() {
        return numeroLote;
    }
    public void setNumeroLote(int numeroLote) {
        this.numeroLote = numeroLote;
    }

    public String getNombreMedicamento() {
        return nombreMedicamento;
    }
    public void setNombreMedicamento(String nombreMedicamento) {
        this.nombreMedicamento = nombreMedicamento;
    }

    public int getNumeroFactura() {
        return numeroFactura;
    }
    public void setNumeroFactura(int numeroFactura) {
        this.numeroFactura = numeroFactura;
    }

    public int getCantidad() {
        return cantidad;
    }
    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public LocalDate getFechaCaducidad() {
        return fechaCaducidad;
    }
    public void setFechaCaducidad(LocalDate fechaCaducidad) {
        this.fechaCaducidad = fechaCaducidad;
    }

    public boolean estaCaducado() {
        return fechaCaducidad.isBefore(LocalDate.now());
    }

    public long diasParaCaducar() {
        return ChronoUnit.DAYS.between(LocalDate.now(), fechaCaducidad);
    }

    public void mostrarLote() {
        System.out.println("Lote: " + numeroLote
            + " | " + nombreMedicamento
            + " | cantidad: " + cantidad
            + " | caduca: " + fechaCaducidad
            + " | factura: " + numeroFactura);
    }
}
