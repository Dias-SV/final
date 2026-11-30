package Ventas;

import Medicina.*;

public class LineaVenta {
        private final Medicamento medicamento;
        private int cantidad;
        private final double precioUnitario;

        public LineaVenta(Medicamento medicamento, int cantidad, double precioUnitario) {
            this.medicamento = medicamento;
            this.cantidad = cantidad;
            this.precioUnitario = precioUnitario;
        }

        public Medicamento getMedicamento() {
            return medicamento;
        }

        public int getCantidad() {
            return cantidad;
        }
        public void setCantidad(int cantidad) {
            this.cantidad=cantidad;
        }

        public double getPrecioUnitario() {
            return precioUnitario;
        }

        public double getSubtotal() {
            return cantidad * precioUnitario;
        }
    }