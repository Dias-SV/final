package Clientela;

import java.time.LocalDate;

public class Registro {
    private final int id;
    private final LocalDate fecha;
    private final String paciente;       // clave normalizada del paciente
    private final String medicamento;
    private final double concentracion;
    private final int cajas;
    private final double precioUnitario;
    private final String folioReceta;    // "" si no aplica

    public Registro(int id, LocalDate fecha, String paciente, String medicamento,double concentracion, int cajas, double precioUnitario, String folioReceta) {
        this.id = id;
        this.fecha = fecha;
        this.paciente = paciente;
        this.medicamento = medicamento;
        this.concentracion = concentracion;
        this.cajas = cajas;
        this.precioUnitario = precioUnitario;
        this.folioReceta = folioReceta;
    }

    public int getId() {
        return id;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public String getPaciente() {
        return paciente;
    }

    public String getMedicamento() {
        return medicamento;
    }

    public double getConcentracion() {
        return concentracion;
    }

    public int getCajas() {
        return cajas;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }

    public String getFolioReceta() {
        return folioReceta;
    }

    public void mostrar() {
        System.out.println("Fecha: " + fecha);
        System.out.println("Medicamento: " + medicamento);
        System.out.println("Concentracion: " + concentracion);
        System.out.println("Cantidad de cajas: " + cajas);
        if (!folioReceta.isEmpty()) {
            System.out.println("Receta: " + folioReceta);
        }
    }
}