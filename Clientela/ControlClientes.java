package Clientela;  

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.time.format.DateTimeParseException;
import java.util.HashMap;

public class ControlClientes{
    public static final EscrituraCSVClientes csv = new EscrituraCSVClientes();
    public static HashMap<String, Cliente> clientes = new HashMap<>();
    public static final EscrituraCSVHistorial csvHistorial = new EscrituraCSVHistorial();

    static{
        try {
            clientes = csv.cargar("clientes.csv");
            System.out.println("Se cargaron los clientes correctamente");
        } catch (NoSuchFileException e) {
            System.out.println("El archivo no existe todavía, se empieza sin clientes.");
        } catch (NumberFormatException e) {
            System.out.println("El CSV tiene un número mal escrito: " + e.getMessage());
        } catch (ArrayIndexOutOfBoundsException e) {
            System.out.println("Hay una fila con columnas faltantes.");
        } catch (IOException e) {
            System.out.println("Hubo un problema con el archivo");
        }

        try {
            HashMap<String, Compra> compras = csvHistorial.cargar("historial.csv");
            for (Compra compra : compras.values()) {
                Cliente cliente = clientes.get(compra.getNombreCliente());
                if (cliente != null) {
                    cliente.getHistorial().agregarCompra(compra);
                }
            }
            System.out.println("Se cargo el historial de los clientes correctamente");
        } catch (NoSuchFileException e) {
            System.out.println("El archivo de historial no existe todavía, se empieza sin historial.");
        } catch (NumberFormatException | DateTimeParseException e) {
            System.out.println("El CSV de historial tiene un dato mal escrito: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Hubo un problema con el archivo de historial");
        }
    }
    

    public static boolean agregarCliente(Cliente cliente) {
        if (buscarCliente(cliente.getNombreCompleto()) != null) {
            System.out.println("Ya existe un cliente llamado " + cliente.getNombreCompleto());
            return false;
        }
        clientes.put(cliente.getNombreCompleto(), cliente);
        guardarCambios();
        return true;
    }

    public static Cliente buscarCliente(String nombre) {
        String buscado = nombre.trim().replaceAll("\\s+", " ");
        for (Cliente cliente : clientes.values()) {
            if (cliente.getNombreCompleto().equalsIgnoreCase(buscado)) {
                return cliente;
            }
        }
        return null;
    }

    public static void mostrarHistorial(String nombre) {
        Cliente cliente = buscarCliente(nombre);
        if (cliente == null) {
            System.out.println("No existe el cliente " + nombre);
            return;
        }
        System.out.println("Historial de " + cliente.getNombreCompleto());
        cliente.getHistorial().mostrarHistorial();
    }

    public static void guardarCambios() {
        try {
            csv.guardar(clientes, "clientes.csv");
        } catch (IOException e) {
            System.out.println("No se pudieron guardar clientes: " + e.getMessage());
        }
    }

    public static void guardarHistorial() {
        HashMap<String, Compra> todas = new HashMap<>();
        for (Cliente cliente : clientes.values()) {
            for (Compra compra : cliente.getHistorial().getCompras()) {
                todas.put(csvHistorial.clave(compra), compra);
            }
        }
        try {
            csvHistorial.guardar(todas, "historial.csv");
        } catch (IOException e) {
            System.out.println("No se pudo guardar el historial: " + e.getMessage());
        }
    }

}