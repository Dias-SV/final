package Clientela;

import Archivos.EscrituraCSV;

public class EscrituraCSVClientes extends EscrituraCSV<Cliente>{

    @Override
    protected String[] encabezado() {
        return new String[]{"nombre", "apellido", "correo", "telefono", "calle",
            "numero", "colonia", "alcaldia", "estado", "c.p."};
    }

    @Override
    protected String[] guardarCampos(Cliente cliente) {
        Direccion direccion = cliente.getDireccion();
        if (direccion != null) {
            return new String[]{cliente.getNombre(),
                    cliente.getApellido(),
                    cliente.getCorreo(),
                    String.valueOf(cliente.getTelefono()),
                    direccion.getCalle(),
                    String.valueOf(direccion.getNumero()), 
                    direccion.getColonia(),
                    direccion.getAlcaldia(),
                    direccion.getEstado(),
                    String.valueOf(direccion.getCodigoPostal())};
        } else {
            return new String[] {cliente.getNombre(),
                    cliente.getApellido(),
                    cliente.getCorreo(),
                    String.valueOf(cliente.getTelefono()),
                    "", "", "", "", "", ""};
        }   
    }

    @Override
    protected Cliente cargarCampos(String[] campo) {
        if (!campo[4].isBlank()) {
            Direccion direccion = new Direccion(campo[4], Short.parseShort(campo[5]), campo[6], campo[7], campo[8], Integer.parseInt(campo[9]));
            return new Cliente(campo[0], campo[1], campo[2], Long.parseLong(campo[3]), direccion);
        } else {
            return new Cliente(campo[0], campo[1], campo[2], Long.parseLong(campo[3]));
        }
    }

    @Override
    protected String clave(Cliente cliente) {
        return cliente.getNombreCompleto();
    }

}