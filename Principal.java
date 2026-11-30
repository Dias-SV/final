import java.util.Scanner;
import Clientela.*;
import Stock.*;
import Medicina.*;
import Finanzas.*;
import java.util.InputMismatchException;

public class Principal {
    static Scanner entrada = new Scanner(System.in);
    public static void main(String[] args) {
        int opcion;

        
        do {
            System.out.println();
            System.out.println("-----Farmacia-----\n");
            System.out.println("1. Consulta medicamento");
            System.out.println("2. Consulta de clientes");
            System.out.println("3. Inventario");
            System.out.println("4. Rsumen y control financiero");
            System.out.println("0. Salir");
            opcion = entrada.nextInt(); //Meterle una excepcion
            entrada.nextLine();

            switch (opcion) {
                case 1:
                    menuMedicamento();
                    break;

                case 2:
                    menuClientes();
                    break;

                case 3:
                    menuInventario();
                    break;

                case 4:
                    menuFinanzas();
                    break;

                case 0 :
                    System.out.println("Cerrando programa...");
                    break;

                default:
                    break;
            }
            
        } while (opcion != 0); 
    }
    
    public static void menuMedicamento() {
        int opcion;

        do {
            System.out.println("---Busqueda y venta de medicamentos---");
            System.out.println("1. Buscar medicamento");
            System.out.println("2. Vender medicamento");
            System.out.println("0. Salir del submenu");
            opcion = entrada.nextInt();
            entrada.nextLine();

            switch (opcion) {
                case 1:
                    
                    break;

                case 2:

                    break;

                case 0:
                    System.out.println("Cerrando submenu...");
                    break;
            
                default:
                    System.out.println();
                    break;
            }
        } while (opcion != 0);
    }

    public static void menuClientes() {
        int opcion;

        do {
            System.out.println("---Control de clientes---");
            System.out.println("1. Buscar cliente");
            System.out.println("2. Registrar cliente");
            System.out.println("3. Consultar historial");
            System.out.println("0. Salir del submenu");
            opcion = entrada.nextInt();
            entrada.nextLine();

            switch (opcion) {
                case 1:
                    //Pedir datos y crear objeto

                    break;

                case 2:
                    System.out.print("Ingrese el nombre del cliente: ");
                    String nombre = entrada.nextLine();
                    ControlClientes.buscarCliente(nombre);
                    break;

                case 3:
                    
                    break;
            
                case 0:
                    System.out.println("Cerrando submenu...");
                    break;

                default:
                    break;
            }
        } while (opcion != 0);
    }

    public static void menuInventario() {
        int opcion;

        do {
            System.out.println("---Control del inventario---");
            System.out.println("1. Registro de factura");
            System.out.println("2. Actualizacion de inventario");
            System.out.println("3. Gestion de lotes");
            System.out.println("0. Salir del submenu");
            opcion = entrada.nextInt();
            entrada.nextLine();

            switch (opcion) {
                case 1:
                    
                    break;

                case 2:
                    
                    break;

                case 3:
                    
                    break;
            
                case 0:
                    System.out.println("Cerrando submenu...");
                    break;

                default:
                    break;
            }
        } while (opcion != 0);
    }

    public static void menuFinanzas() {
        int opcion = -1;
        ControlFinanzas finanzas = ControlFinanzas.getInstance();

        do {
            System.out.println("\n--- Control Financiero y Resumen Semanal ---");
            System.out.println("1. Consultar ingresos de la semana (7 días)");
            System.out.println("2. Ver margen de utilidad (Ingresos vs Proveedores)");
            System.out.println("3. Realizar cuadre de caja");
            System.out.println("4. Realizar cuadre de inventario físico");
            System.out.println("0. Salir del submenú");
            System.out.print("Elige una opción: ");

            try {
                opcion = entrada.nextInt();
                entrada.nextLine();
            } catch (InputMismatchException e) {
                entrada.nextLine();
                System.out.println("Error: Ingresa un número válido.");
                continue;
            }

            switch (opcion) {
                case 1:
                    double ingresos = finanzas.calcularIngresos(7);
                    System.out.printf("Ingresos registrados en los últimos 7 días: $%.2f%n", ingresos);
                    break;
                case 2:
                    finanzas.generarReporte(7);
                    break;
                case 3:
                    try {
                        System.out.print("Ingresa el efectivo físico contado en caja: $");
                        double contado = entrada.nextDouble();
                        entrada.nextLine();
                        finanzas.cuadrarCaja(contado, 7);
                    } catch (InputMismatchException e) {
                        entrada.nextLine();
                        System.out.println("Error: Ingresa una cantidad numérica válida.");
                    }
                    break;
                case 4:
                    try {
                        System.out.print("Nombre exacto del medicamento a auditar: ");
                        String nombreMed = entrada.nextLine();
                        System.out.print("Cantidad física contada en estantería: ");
                        int fisico = entrada.nextInt();
                        entrada.nextLine();
                        finanzas.cuadrarInventario(nombreMed, fisico);
                    } catch (InputMismatchException e) {
                        entrada.nextLine();
                        System.out.println("Error: La cantidad física debe ser un número entero.");
                    }
                    break;
                case 0:
                    System.out.println("Cerrando submenú financiero...");
                    break;
                default:
                    System.out.println("Opción no válida.");
            }
        } while (opcion != 0);
    }
}
