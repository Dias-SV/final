package Medicina;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.time.LocalDate;
import java.util.HashMap;
import Clientela.Cliente;
import Clientela.Compra;
import Clientela.ControlClientes;
import Exceptions.VentaRestringidaException;
import Stock.ControlInventario;

public class ControlRegulados {

    private static final String RUTA_REGLAS = "regulados.csv";
    private static final int DIAS_VENTANA = 30;
    private static final CSVReglas csvReglas = new CSVReglas();
    private static HashMap<String, Regla> reglas = new HashMap<>();

    static {
        try {
            reglas = csvReglas.cargar(RUTA_REGLAS);
            System.out.println("Se cargaron los medicamentos regulados correctamente");
        } catch (NoSuchFileException e) {
            System.out.println("No hay medicamentos regulados guardados todavia.");
        } catch (Exception e) {
            System.out.println("Problema al cargar regulados.csv: " + e.getMessage());
        }
    }

    public static void marcarRegulado(String nombreMedicamento, Tipo tipo, int limitePorVenta, int limiteMensual) {
        Medicamento med = ControlInventario.buscarMedicamento(nombreMedicamento);
        if (med == null) {
            throw new IllegalArgumentException("El medicamento no existe en el inventario.");
        }
        if (limitePorVenta <= 0 || limiteMensual <= 0) {
            throw new IllegalArgumentException("Los limites deben ser mayores a cero.");
        }
        reglas.put(med.getNombre().toLowerCase(), new Regla(med, tipo, limitePorVenta, limiteMensual));
        guardarReglas();
    }

    public static Regla getRegla(String nombreMedicamento) {
        return reglas.get(nombreMedicamento.trim().toLowerCase());
    }

    public static void validarVenta(Cliente cliente, String medicamento, int cantidadTotal, String folioReceta, LocalDate fecha)
            throws VentaRestringidaException {
        Regla regla = getRegla(medicamento);
        if (regla == null) {
            return;
        }
        if (cliente == null) {
            throw new VentaRestringidaException(medicamento + " (" + regla.getTipo().getEtiqueta() + ") solo se vende a un cliente registrado.");
        }
        if (folioReceta == null || folioReceta.isBlank()) {
            throw new VentaRestringidaException(medicamento + " (" + regla.getTipo().getEtiqueta() + ") requiere folio de receta.");
        }
        if (cantidadTotal > regla.getLimitePorVenta()) {
            throw new VentaRestringidaException("Maximo " + regla.getLimitePorVenta() + " caja(s) de " + medicamento + " por venta.");
        }
        int previas = cliente.getHistorial().cajasRecientes(medicamento, DIAS_VENTANA);
        if (previas + cantidadTotal > regla.getLimiteMensual()) {
            throw new VentaRestringidaException("El paciente ya recibio " + previas + " caja(s) en los ultimos "
                    + DIAS_VENTANA + " dias; limite: " + regla.getLimiteMensual());
        }
    }

    public static void registrarDispensacion(Cliente cliente, Medicamento med, int cajas, double precioUnitario, LocalDate fecha, String folioReceta) {
        if (cliente != null) {
            cliente.getHistorial().agregarCompra(new Compra(cliente.getNombreCompleto(), fecha, med, (short) cajas));
        }
    }

    private static void guardarReglas() {
        try {
            csvReglas.guardar(reglas, RUTA_REGLAS);
        } catch (IOException e) {
            System.out.println("No se pudieron guardar los regulados: " + e.getMessage());
        }
    }
}