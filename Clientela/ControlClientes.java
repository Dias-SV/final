package Clientela;  

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.util.HashMap;

public class ControlClientes{
    public static final EscrituraCSVClientes csv = new EscrituraCSVClientes();
    public static HashMap<String, Cliente> clientes = new HashMap<>();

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
    }
    

    public static void agregarCliente(Cliente cliente) {
        clientes.put(cliente.getNombreCompleto(), cliente);
        guardarCambios();
    }

    public static Cliente buscarCliente(String nombre) {
        return clientes.get(nombre);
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

}