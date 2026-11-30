package Stock;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import Medicina.Medicamento;

public class ControlLotes{
    public static final EscrituraCSVLotes csv = new EscrituraCSVLotes();
    public static HashMap<String, Lote> lotes = new HashMap<>();

    static{
        try {
            lotes = csv.cargar("lotes.csv");
            System.out.println("Se cargaron los lotes correctamente");
        } catch (NoSuchFileException e) {
            System.out.println("El archivo de lotes no existe todavía, se empieza sin lotes.");
        } catch (NumberFormatException e) {
            System.out.println("El CSV de lotes tiene un número mal escrito: " + e.getMessage());
        } catch (DateTimeParseException e) {
            System.out.println("El CSV de lotes tiene una fecha mal escrita: " + e.getParsedString());
        } catch (ArrayIndexOutOfBoundsException e) {
            System.out.println("Hay una fila con columnas faltantes.");
        } catch (IOException e) {
            System.out.println("Hubo un problema con el archivo");
        }
    }


    public static void agregarLote(Lote lote) {
        lotes.put(csv.clave(lote), lote);
    }

    public static boolean existeLote(String nombreMedicamento, String numeroLote) {
        return lotes.containsKey(nombreMedicamento + "-" + numeroLote);
    }

    //cajas que siguen en stock pero ya caducaron (no se deben vender)
    public static int cantidadCaducada(String nombreMedicamento) {
        int total = 0;
        for (Lote l : lotesDeMedicamento(nombreMedicamento)) {
            if (l.estaCaducado()) {
                total += l.getCantidad();
            }
        }
        return total;
    }

    public static ArrayList<Lote> lotesDeMedicamento(String nombreMedicamento) {
        ArrayList<Lote> resultado = new ArrayList<>();
        for (Lote lote : lotes.values()) {
            if (lote.getNombreMedicamento().equals(nombreMedicamento)) {
                resultado.add(lote);
            }
        }
        //primero el que caduca antes
        resultado.sort((a, b) -> a.getFechaCaducidad().compareTo(b.getFechaCaducidad()));
        return resultado;
    }

    public static void verLotes(String nombreMedicamento) {
        ArrayList<Lote> lista = lotesDeMedicamento(nombreMedicamento);
        if (lista.isEmpty()) {
            System.out.println("No hay lotes registrados de " + nombreMedicamento);
            return;
        }
        for (Lote l : lista) {
            l.mostrarLote();
        }
    }

    public static void verPorCaducar(int dias) {
        boolean hay = false;
        for (Lote l : lotes.values()) {
            if (l.getCantidad() > 0 && !l.estaCaducado() && l.diasParaCaducar() <= dias) {
                System.out.print("Caduca en " + l.diasParaCaducar() + " dias -> ");
                l.mostrarLote();
                hay = true;
            }
        }
        if (!hay) {
            System.out.println("No hay lotes que caduquen en los proximos " + dias + " dias");
        }
    }

    public static void verCaducados() {
        boolean hay = false;
        for (Lote l : lotes.values()) {
            if (l.getCantidad() > 0 && l.estaCaducado()) {
                l.mostrarLote();
                hay = true;
            }
        }
        if (!hay) {
            System.out.println("No hay lotes caducados con producto");
        }
    }

    public static void retirarCaducados() {
        int retirados = 0;
        for (Lote l : lotes.values()) {
            if (l.getCantidad() > 0 && l.estaCaducado()) {
                Medicamento med = ControlInventario.buscarMedicamento(l.getNombreMedicamento());
                if (med != null) {
                    med.setStock(Math.max(0, med.getStock() - l.getCantidad()));
                }
                System.out.println("Se retiraron " + l.getCantidad() + " de " + l.getNombreMedicamento()
                    + " (lote " + l.getNumeroLote() + ")");
                retirados += l.getCantidad();
                l.setCantidad(0);
            }
        }
        if (retirados == 0) {
            System.out.println("No habia producto caducado");
        } else {
            guardarCambios();
            ControlInventario.guardarCambios();
        }
    }

    //descuenta una venta de los lotes, empezando por el que caduca antes
    public static void descontar(String nombreMedicamento, int cantidad) {
        for (Lote lote : lotesDeMedicamento(nombreMedicamento)) {
            if (cantidad == 0) break;
            if (lote.getCantidad() == 0 || lote.estaCaducado()) continue;

            int tomar = Math.min(cantidad, lote.getCantidad());
            lote.setCantidad(lote.getCantidad() - tomar);
            cantidad -= tomar;
        }
        guardarCambios();
    }

    public static void guardarCambios() {
        try {
            csv.guardar(lotes, "lotes.csv");
        } catch (IOException e) {
            System.out.println("No se pudieron guardar los lotes: " + e.getMessage());
        }
    }
}
