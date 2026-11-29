package Clientela;

import java.time.LocalDate;
import Archivos.EscrituraCSV;

class CSVExpediente extends EscrituraCSV<Registro> {
    @Override
    protected String[] encabezado() {
        return new String[]{"id", "fecha", "paciente", "medicamento", "concentracion","cajas", "precio", "receta"};
    }

    @Override
    protected String[] guardarCampos(Registro r) {
        return new String[]{
            String.valueOf(r.getId()),
            r.getFecha().toString(),
            r.getPaciente(),
            r.getMedicamento(),
            String.valueOf(r.getConcentracion()),
            String.valueOf(r.getCajas()),
            String.valueOf(r.getPrecioUnitario()),
            r.getFolioReceta()
        };
    }

    @Override
    protected Registro cargarCampos(String[] c) {
        return new Registro(
            Integer.parseInt(c[0]),
            LocalDate.parse(c[1]),
            c[2],
            c[3],
            Double.parseDouble(c[4]),
            Integer.parseInt(c[5]),
            Double.parseDouble(c[6]),
            c[7]
        );
    }

    @Override
    protected String clave(Registro r) {
        return String.valueOf(r.getId());
    }
}