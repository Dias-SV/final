package Clientela;

public class Regla {
    private final String medicamento;
    private final Tipo tipo;
    private final int limitePorVenta;
    private final int limiteMensual;

    public Regla(String medicamento, Tipo tipo, int limitePorVenta, int limiteMensual) {
        this.medicamento = medicamento;
        this.tipo = tipo;
        this.limitePorVenta = limitePorVenta;
        this.limiteMensual = limiteMensual;
    }

    public String getMedicamento() {
        return medicamento;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public int getLimitePorVenta() {
        return limitePorVenta;
    }

    public int getLimiteMensual() {
        return limiteMensual;
    }
}