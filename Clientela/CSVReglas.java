package Clientela;

import Archivos.EscrituraCSV;

class CSVReglas extends EscrituraCSV<Regla> {
    @Override
    protected String[] encabezado() {
        return new String[]{"medicamento", "tipo", "limitePorVenta", "limiteMensual"};
    }

    @Override
    protected String[] guardarCampos(Regla r) {
        return new String[]{
            r.getMedicamento(),
            r.getTipo().name(),
            String.valueOf(r.getLimitePorVenta()),
            String.valueOf(r.getLimiteMensual())
        };
    }

    @Override
    protected Regla cargarCampos(String[] c) {
        return new Regla(
            c[0],
            Tipo.valueOf(c[1]),
            Integer.parseInt(c[2]),
            Integer.parseInt(c[3])
        );
    }

    @Override
    protected String clave(Regla r) {
        return ControlRegulados.normalizar(r.getMedicamento());
    }
}