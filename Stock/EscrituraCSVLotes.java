package Stock;

import java.time.LocalDate;
import Archivos.EscrituraCSV;

public class EscrituraCSVLotes extends EscrituraCSV<Lote>{
    
    @Override
    protected String[] encabezado() {
        return new String[]{"numero","medicamento", "factura", "cantidad", "caducidad"};
    }

    @Override
    protected String[] guardarCampos(Lote lote) {
        return new String[]{lote.getNumeroLote(),
            lote.getNombreMedicamento(),
            String.valueOf(lote.getNumeroFactura()),
            String.valueOf(lote.getCantidad()),
            lote.getFechaCaducidad().toString()};
    }

    @Override
    protected Lote cargarCampos(String[] campo) {
        return new Lote(campo[0], campo[1], Integer.parseInt(campo[2]),
            Integer.parseInt(campo[3]), LocalDate.parse(campo[4]));
    }

    @Override
    protected String clave(Lote lote) {
        return lote.getNombreMedicamento() + "-" + lote.getNumeroLote(); //por si se repite el numero
    }

}