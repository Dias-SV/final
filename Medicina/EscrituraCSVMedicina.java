package Medicina;

import Archivos.EscrituraCSV;

public class EscrituraCSVMedicina extends EscrituraCSV<Medicamento>{
    
    @Override
    protected String[] encabezado() {
        return new String[]{"nombre","precio", "stock", "denominacion", "marcaLab",
        "presentacion", "concentracion"};
    }

    @Override
    protected String[] guardarCampos(Medicamento medicina) {
        Ficha ficha = medicina.getFicha();
        return new String[]{medicina.getNombre(),
            String.valueOf(medicina.getPrecio()),
            String.valueOf(medicina.getStock()),
            ficha.getDenominacion(),
            ficha.getMarcaLab(),
            ficha.getPresentacion(),
            String.valueOf(ficha.getConcentracion()) };
    }

    @Override
    protected Medicamento cargarCampos(String[] campo) {
        Ficha ficha = new Ficha(campo[3], campo[4], campo[5], Double.parseDouble(campo[6]));
        Medicamento med = new Medicamento(campo[0], ficha, Double.parseDouble(campo[1]));
        med.setStock(Integer.parseInt(campo[2]));
        return med;
    }

    @Override
    protected String clave(Medicamento medicina) {
        return medicina.getNombre();
    }

}