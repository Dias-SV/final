package Stock;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.util.HashMap;
import Medicina.EscrituraCSVMedicina;
import Medicina.Medicamento;

public class ControlInventario{
    public static final EscrituraCSVMedicina csv = new EscrituraCSVMedicina();
    public static HashMap<String, Medicamento> medicinas = new HashMap<>();

    static{
        try {
            medicinas = csv.cargar("archivo.csv");
            System.out.println("Se cargaron las medicinas correctamente");
        } catch (NoSuchFileException e) {
            System.out.println("El archivo no existe todavía, se empieza con inventario vacío.");
        } catch (NumberFormatException e) {
            System.out.println("El CSV tiene un número mal escrito: " + e.getMessage());
        } catch (ArrayIndexOutOfBoundsException e) {
            System.out.println("Hay una fila con columnas faltantes.");
        } catch (IOException e) {
            System.out.println("Hubo un problema con el archivo");
        }
    }
    

    public static void verMedicinas(){
        if (medicinas.isEmpty()) {
            System.out.println("No hay medicinas en el inventario.");
            return;
        }

        for (Medicamento m : medicinas.values()) {
            System.out.println(m.getNombre()
                + " | $" + m.getPrecio()
                + " | stock: " + m.getStock()
                + " | " + m.getFicha().getMarcaLab()
                + " | " + m.getFicha().getPresentacion()
                + " " + m.getFicha().getConcentracion());
        }
    }
}