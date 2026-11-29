package Stock;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.util.HashMap;
import Medicina.EscrituraCSVMedicina;
import Medicina.Ficha;
import Medicina.Medicamento;

public class ControlInventario{
    public static final EscrituraCSVMedicina csv = new EscrituraCSVMedicina();
    public static HashMap<String, Medicamento> medicinas = new HashMap<>();

    static{
        try {
            medicinas = csv.cargar("medicinas.csv");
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

    public static void agregarMedicamento(Medicamento medicamento) {
        if (medicinas.containsKey(medicamento.getNombre())) {
            System.out.println("Ya existe un medicamento con ese nombre");
            return;
        }
        medicinas.put(medicamento.getNombre(), medicamento);
        guardarCambios();
        System.out.println("Se registro " + medicamento.getNombre());
    }

    public static Medicamento buscarMedicamento(String nombre) {
        return medicinas.get(nombre);
    }

    public static void mostrarMedicamento(Medicamento m) {
        Ficha ficha = m.getFicha();
        System.out.println("Nombre: " + m.getNombre());
        System.out.println("Denominacion: " + ficha.getDenominacion());
        System.out.println("Marca/Laboratorio: " + ficha.getMarcaLab());
        System.out.println("Presentacion: " + ficha.getPresentacion());
        System.out.println("Concentracion: " + ficha.getConcentracion());
        System.out.println("Precio: $" + m.getPrecio());
        System.out.println("Disponibles: " + m.getStock());
    }

    public static void guardarCambios() {
        try {
            csv.guardar(medicinas, "medicinas.csv");
        } catch (IOException e) {
            System.out.println("No se pudieron guardar las medicinas: " + e.getMessage());
        }
    }
}