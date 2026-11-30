package Finanzas;

import java.time.LocalDate;

public class RegistroVenta {
    private int id;
    private LocalDate fecha;
    private String cliente;
    private double total;

    public RegistroVenta(int id, LocalDate fecha, String cliente, double total) {
        this.id = id;
        this.fecha = fecha;
        this.cliente = cliente;
        this.total = total;
    }

    public int getId() { return id; }
    public LocalDate getFecha() { return fecha; }
    public String getCliente() { return cliente; }
    public double getTotal() { return total; }
}