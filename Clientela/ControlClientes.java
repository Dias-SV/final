package Clientela;  

import java.io.File;
import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.util.HashMap;

public class ControlClientes{
    public static final EscrituraCSVClientes csv = new EscrituraCSVClientes();
    public static HashMap<String, Cliente> clientes = new HashMap<>();

    static{
        try {
            clientes = csv.cargar("archivo.csv");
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
    

    public static void agregarCliente(String nombre, Cliente cliente) {
        clientes.put(nombre, cliente);
    }

    public static Cliente buscarCliente(String nombre) {
        return clientes.get(nombre);
    }

    private static void guardarCambios() {
        try {
            csv.guardar(clientes, "clientes.csv");
        } catch (IOException e) {
            System.out.println("No se pudieron guardar clientes: " + e.getMessage());
        }
    }

}