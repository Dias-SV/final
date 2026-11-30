package Stock;

import java.time.LocalDate;
import Archivos.EscrituraCSV;

public class EscrituraCSVFacturas extends EscrituraCSV<Factura>{
    
    @Override
    protected String[] encabezado() {
        return new String[]{"proveedor","numero", "monto", "fecha"};
    }

    @Override
    protected String[] guardarCampos(Factura factura) {
        return new String[]{factura.getProveedor(),
            String.valueOf(factura.getNumero()),
            String.valueOf(factura.getMontoTotal()),
            factura.getFecha().toString()};
    }

    @Override
    protected Factura cargarCampos(String[] campo) {
        return new Factura(campo[0], Integer.parseInt(campo[1]), Double.parseDouble(campo[2]), LocalDate.parse(campo[3]));
    }

    @Override
    protected String clave(Factura factura) {
        return String.valueOf(factura.getNumero());
    }

}