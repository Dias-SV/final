package Clientela;

import Archivos.*;
import Stock.ControlInventario;
import Medicina.*;
import java.time.LocalDate;

public class EscrituraCSVHistorial extends EscrituraCSV<Compra> {

    @Override
    protected String[] encabezado() {
        return new String[]{"cliente", "fecha", "medicamento", "cajas"};
    }

    @Override
    protected String[] guardarCampos(Compra compra) {
        return new String[]{
            compra.getNombreCliente(),
            compra.getFecha().toString(),
            compra.getMedicamento().getNombre(),
            String.valueOf(compra.getCantidadCajas())
        };
    }

    @Override
    protected Compra cargarCampos(String[] c) {
        Medicamento med = ControlInventario.buscarMedicamento(c[2]);
        if (med == null) {
        med = new Medicamento(c[2], new Ficha(c[2], "N/A", "N/A", 0), 0.0);
    }
        return new Compra(c[0], LocalDate.parse(c[1]), med, Short.parseShort(c[3]));
    }

    @Override
    protected String clave(Compra c) {
        return c.getNombreCliente() + "|" + c.getFecha() + "|" + c.getMedicamento().getNombre();
    }
}