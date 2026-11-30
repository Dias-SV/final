package Ventas;

import java.time.LocalDate;
import java.util.ArrayList;
import Exceptions.*;
import Finanzas.ControlFinanzas;
import Clientela.*;
import Medicina.*;
import Stock.ControlInventario;
import Stock.ControlLotes;

/**
 Modulo de atencion en mostrador y punto de venta.
 Cada objeto Mostrador es una venta en curso (carrito): se agregan medicamentos,
 Los medicamentos regulados se validan con ControlRegulados.
*/
public class Mostrador {

    // ------------------------------------------------ busqueda y ficha (estatico)

    /** Medicamentos cuyo nombre, denominacion o marca/laboratorio contienen el texto. */
    public static ArrayList<Medicamento> buscar(String texto) {
        ArrayList<Medicamento> resultado = new ArrayList<>();
        String buscado = texto.trim().toLowerCase();
        if (buscado.isEmpty()) {
            return resultado;
        }
        for (Medicamento m : ControlInventario.medicinas.values()) {
            if (m.getNombre().toLowerCase().contains(buscado)|| m.getFicha().getDenominacion().toLowerCase().contains(buscado)|| m.getFicha().getMarcaLab().toLowerCase().contains(buscado)) {
                resultado.add(m);
            }
        }
        resultado.sort((a, b) -> a.getNombre().compareToIgnoreCase(b.getNombre()));
        return resultado;
    }

    /** Ficha para el mostrador: datos del medicamento, precio de venta y disponibilidad. */
    public static void mostrarFicha(Medicamento m) {
        System.out.println("Medicamento: " + m.getNombre());
        System.out.println("  Denominacion: " + m.getFicha().getDenominacion());
        System.out.println("  Marca/Laboratorio: " + m.getFicha().getMarcaLab());
        System.out.println("  Presentacion: " + m.getFicha().getPresentacion());
        System.out.println("  Concentracion: " + m.getFicha().getConcentracion());
        System.out.printf("  Precio al publico: $%.2f%n", m.getPrecio());
        int vendible = stockVendible(m);
        System.out.println("  Stock disponible: " + vendible + (vendible == 0 ? " (AGOTADO)" : ""));
        if (vendible < m.getStock()) {
            System.out.println("  ** " + (m.getStock() - vendible) + " caja(s) caducadas pendientes de retirar **");
        }

        Regla regla = ControlRegulados.getRegla(m.getNombre());
        if (regla != null) {
            System.out.println("  ** " + regla.getTipo().getEtiqueta() + ": requiere receta **");
            System.out.println("  Limite por venta: " + regla.getLimitePorVenta()+ " | Limite mensual por paciente: " + regla.getLimiteMensual());
        }
    }
    /** Stock que se puede vender: no cuenta las cajas de lotes caducados. */
    public static int stockVendible(Medicamento m) {
        return Math.max(0, m.getStock() - ControlLotes.cantidadCaducada(m.getNombre()));
    }

    private final Cliente cliente;            // null = publico general
    private final LocalDate fecha = LocalDate.now();
    private final ArrayList<LineaVenta> lineas = new ArrayList<>();
    private String folioReceta;
    private boolean confirmada = false;

    public Mostrador(Cliente cliente) {
        this.cliente = cliente;
    }

    public Mostrador() {
        this(null);
    }

    public Cliente getCliente() {
        return cliente;
    }

    public String getFolioReceta() {
        return folioReceta;
    }

    public void setFolioReceta(String folioReceta) {
        this.folioReceta = (folioReceta == null) ? null : folioReceta.trim();
    }

    public boolean tieneReceta() {
        return folioReceta != null && !folioReceta.isBlank();
    }

    public ArrayList<LineaVenta> getLineas() {
        return new ArrayList<>(lineas);
    }

    public boolean estaVacia() {
        return lineas.isEmpty();
    }

    public double getTotal() {
        double total = 0;
        for (LineaVenta l : lineas) {
            total += l.getSubtotal();
        }
        return total;
    }

    /**
     * Agrega cajas de un medicamento a la venta. Valida stock y, si el medicamento
     * es regulado, cliente registrado, folio de receta y limites.
     */
    public void agregar(Medicamento med, int cantidad) throws StockInsuficienteException, VentaRestringidaException {
        if (confirmada) {
            throw new IllegalStateException("La venta ya fue confirmada");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        }

        LineaVenta existente = buscarLinea(med.getNombre());
        int total = cantidad + (existente != null ? existente.getCantidad() : 0);

        if (total > stockVendible(med)) {
            throw new StockInsuficienteException(med.getNombre(), stockVendible(med), total);
        }
        ControlRegulados.validarVenta(cliente, med.getNombre(), total, folioReceta, fecha);

        if (existente != null) {
            existente.setCantidad(total);
        } else {
            lineas.add(new LineaVenta(med, cantidad, med.getPrecio()));
        }
    }

    /** Quita un medicamento de la venta. Devuelve false si no estaba. */
    public boolean quitar(String nombreMedicamento) {
        LineaVenta l = buscarLinea(nombreMedicamento);
        return l != null && lineas.remove(l);
    }

    private LineaVenta buscarLinea(String nombreMedicamento) {
        for (LineaVenta l : lineas) {
            if (l.getMedicamento().getNombre().equalsIgnoreCase(nombreMedicamento)) {
                return l;
            }
        }
        return null;
    }

    public void mostrarTicket() {
        System.out.println("========== TICKET ==========");
        System.out.println("Fecha: " + fecha);
        System.out.println("Cliente: " + (cliente == null ? "Publico general": cliente.getNombre() + " " + cliente.getApellido()));
        if (tieneReceta()) {
            System.out.println("Receta: " + folioReceta);
        }
        System.out.println("----------------------------");
        for (LineaVenta l : lineas) {
            System.out.printf("%-22s %2d x $%8.2f = $%9.2f%n", l.getMedicamento().getNombre(),l.getCantidad(), l.getPrecioUnitario(), l.getSubtotal());
        }
        System.out.println("----------------------------");
        System.out.printf("TOTAL: $%.2f%n", getTotal());
        System.out.println("============================");
    }

    /**
     * Cierra la venta: descuenta el stock, guarda el inventario y registra cada
     * linea en el expediente del cliente. Devuelve el total cobrado.
     */
    public double confirmar() throws StockInsuficienteException {
        if (confirmada) {
            throw new IllegalStateException("La venta ya fue confirmada");
        }
        if (lineas.isEmpty()) {
            throw new IllegalStateException("La venta no tiene productos");
        }

        //Verificar sin tocar
        for (LineaVenta l : lineas) {
            if (l.getCantidad() > stockVendible(l.getMedicamento())) {
                throw new StockInsuficienteException(l.getMedicamento().getNombre(),
                stockVendible(l.getMedicamento()), l.getCantidad());
            }
        }

        for (LineaVenta l : lineas) {
            Medicamento med = l.getMedicamento();
            ControlLotes.descontar(med.getNombre(), l.getCantidad());
            med.setStock(med.getStock() - l.getCantidad());
            ControlRegulados.registrarDispensacion(cliente, med, l.getCantidad(),
                l.getPrecioUnitario(), fecha, folioReceta);   // ya ignora cliente null
        }
        confirmada = true;

        ControlInventario.guardarCambios();
        if (cliente != null) {
            ControlClientes.guardarHistorial();
        }

        String nomCliente = (cliente == null) ? "Publico general" : cliente.getNombreCompleto();
        ControlFinanzas.getInstance().registrarVenta(fecha, nomCliente, getTotal());
        return getTotal();

    }
}