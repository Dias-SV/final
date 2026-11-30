package Finanzas;

import java.time.LocalDate;
import Archivos.EscrituraCSV;

public class EscrituraCSVVentas extends EscrituraCSV<RegistroVenta> {

    @Override
    protected String[] encabezado() {
        return new String[]{"id", "fecha", "cliente", "total"};
    }

    @Override
    protected String[] guardarCampos(RegistroVenta v) {
        return new String[]{
            String.valueOf(v.getId()),
            v.getFecha().toString(),
            v.getCliente(),
            String.valueOf(v.getTotal())
        };
    }

    @Override
    protected RegistroVenta cargarCampos(String[] c) {
        return new RegistroVenta(
            Integer.parseInt(c[0]),
            LocalDate.parse(c[1]),
            c[2],
            Double.parseDouble(c[3])
        );
    }

    @Override
    protected String clave(RegistroVenta v) {
        return String.valueOf(v.getId());
    }
}