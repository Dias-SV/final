package Medicina;

import Archivos.EscrituraCSV;
import Stock.ControlInventario;

class CSVReglas extends EscrituraCSV<Regla> {
    @Override
    protected String[] encabezado() {
        return new String[]{"medicamento", "tipo", "limitePorVenta", "limiteMensual"};
    }

    @Override
    protected String[] guardarCampos(Regla r) {
        return new String[]{
            r.getMedicamento().getNombre(),
            r.getTipo().name(),
            String.valueOf(r.getLimitePorVenta()),
            String.valueOf(r.getLimiteMensual())
        };
    }

    @Override
    protected Regla cargarCampos(String[] c) {
        Medicamento med = ControlInventario.buscarMedicamento(c[0]);
        if (med == null) {
            med = new Medicamento(c[0], new Ficha(c[0], "N/A", "N/A", 0), 0.0);
        }
        return new Regla(
            med,
            Tipo.valueOf(c[1]),
            Integer.parseInt(c[2]),
            Integer.parseInt(c[3])
        );
    }

    @Override
    protected String clave(Regla r) {
        return r.getMedicamento().getNombre().toLowerCase();
    }
}