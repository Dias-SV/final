import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.InputMismatchException;
import Clientela.*;
import Exceptions.*;
import Stock.*;
import Medicina.*;
import Finanzas.*;
import Ventas.*;

public class Principal {
    static Scanner entrada = new Scanner(System.in);
   
    public static void main(String[] args) {
        int opcion = -1;

        do {
            System.out.println();
            System.out.println("\n====Farmacia====");
            System.out.println("1. Consulta y venta de medicamentos");
            System.out.println("2. Consulta y registro de clientes");
            System.out.println("3. Inventario, facturas y lotes");
            System.out.println("4. Resumen y control financiero");
            System.out.println("0. Salir");
            System.out.print("Elige una opción: ");
            try {
                opcion = entrada.nextInt();
                entrada.nextLine();
            } catch (InputMismatchException e) {
                entrada.nextLine();
                System.out.println("Error: Debes ingresar un número válido.");
                continue;
            }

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
                    System.out.println("Opción no válida.");
                    break;
            }
            
        } while (opcion != 0); 
        entrada.close();
    }
    
    public static void menuMedicamento() {
        int opcion = -1;

        do {
            System.out.println("\n---Busqueda y venta de medicamentos---");
            System.out.println("1. Buscar medicamento");
            System.out.println("2. Vender medicamento");
            System.out.println("0. Salir del submenu");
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
                    System.out.print("Ingresa nombre, sustancia activa o laboratorio a buscar: ");
                    String texto = entrada.nextLine();
                    ArrayList<Medicamento> encontrados = Mostrador.buscar(texto);
                    if (encontrados.isEmpty()) {
                        System.out.println("No se encontraron medicamentos con '" + texto + "'.");
                    } else {
                        System.out.println("\nResultados encontrados (" + encontrados.size() + "):");
                        for (Medicamento m : encontrados) {
                            Mostrador.mostrarFicha(m);
                            System.out.println("-----------------------------");
                        }
                    }
                    break;

                case 2:
                    iniciarVentaMostrador();
                    break;

                case 0:
                    System.out.println("Cerrando submenú...");
                    break;

                default:
                    System.out.println("Opción no válida.");
                    break;
            }
        } while (opcion != 0);
    }

    private static void iniciarVentaMostrador() {
        System.out.print("¿Venta para cliente registrado? (s/n): ");
        String respCliente = entrada.nextLine().trim();
        Cliente clienteVenta = null;

        if (respCliente.equalsIgnoreCase("s")) {
            System.out.print("Nombre completo del cliente: ");
            String nombreCliente = entrada.nextLine().trim();
            clienteVenta = ControlClientes.buscarCliente(nombreCliente);
            if (clienteVenta == null) {
                System.out.println("Cliente no encontrado. Se continuará como Público General (no podrá llevar regulados).");
            } else {
                System.out.println("Cliente vinculado: " + clienteVenta.getNombreCompleto());
            }
        }

        Mostrador venta = new Mostrador(clienteVenta);

        System.out.print("Si la venta incluye antibióticos/controlados, ingresa el folio de receta (o Enter para omitir): ");
        String folio = entrada.nextLine();
        if (!folio.isBlank()) {
            venta.setFolioReceta(folio);
        }

        int accion = -1;
        do {
            System.out.println("\n--- Carrito de Venta ---");
            System.out.println("1. Agregar medicamento al ticket");
            System.out.println("2. Quitar medicamento del ticket");
            System.out.println("3. Ver ticket actual");
            System.out.println("4. Cobrar y confirmar venta");
            System.out.println("0. Cancelar venta");
            System.out.print("Elige una opción: ");

            try {
                accion = entrada.nextInt();
                entrada.nextLine();
            } catch (InputMismatchException e) {
                entrada.nextLine();
                System.out.println("Error: Ingresa un número válido.");
                continue;
            }

            switch (accion) {
                case 1:
                    System.out.print("Nombre del medicamento: ");
                    String nomMed = entrada.nextLine().trim();
                    Medicamento med = ControlInventario.buscarMedicamento(nomMed);
                    if (med == null) {
                        System.out.println("No existe ese medicamento en el inventario.");
                        break;
                    }
                    try {
                        System.out.print("Cantidad de cajas: ");
                        int cant = entrada.nextInt();
                        entrada.nextLine();
                        venta.agregar(med, cant);
                        System.out.println("Producto agregado al carrito.");
                    } catch (StockInsuficienteException | VentaRestringidaException | IllegalArgumentException e) {
                        System.out.println("No se pudo agregar: " + e.getMessage());
                    } catch (InputMismatchException e) {
                        entrada.nextLine();
                        System.out.println("Error: La cantidad debe ser un número entero.");
                    }
                    break;

                case 2:
                    System.out.print("Nombre del medicamento a quitar: ");
                    String quitarMed = entrada.nextLine().trim();
                    if (venta.quitar(quitarMed)) {
                        System.out.println("Medicamento retirado del carrito.");
                    } else {
                        System.out.println("Ese medicamento no estaba en el carrito.");
                    }
                    break;

                case 3:
                    if (venta.estaVacia()) {
                        System.out.println("El carrito está vacío.");
                    } else {
                        venta.mostrarTicket();
                    }
                    break;

                case 4:
                    if (venta.estaVacia()) {
                        System.out.println("No puedes confirmar una venta vacía.");
                        break;
                    }
                    try {
                        venta.mostrarTicket();
                        double totalCobrado = venta.confirmar();
                        System.out.printf("Venta confirmada con éxito. Total cobrado: $%.2f%n", totalCobrado);
                        accion = 0;
                    } catch (StockInsuficienteException e) {
                        System.out.println("Error al confirmar venta: " + e.getMessage());
                    }
                    break;

                case 0:
                    System.out.println("Venta cancelada.");
                    break;

                default:
                    System.out.println("Opción no válida.");
                    break;
            }
        } while (accion != 0);
    }

    public static void menuClientes() {
        int opcion = -1;

        do {
            System.out.println("\n---Control de clientes---");
            System.out.println("1. Buscar cliente");
            System.out.println("2. Registrar cliente");
            System.out.println("3. Consultar historial");
            System.out.println("0. Salir del submenu");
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
                    System.out.print("Ingresa el nombre completo del cliente: ");
                    String nombreBuscar = entrada.nextLine().trim();
                    Cliente encontrado = ControlClientes.buscarCliente(nombreBuscar);
                    if (encontrado == null) {
                        System.out.println("No se encontró ningún cliente con ese nombre.");
                    } else {
                        encontrado.mostrarDatos();
                    }
                    break;

                case 2:
                    try {
                        System.out.print("Nombre(s): ");
                        String nombre = entrada.nextLine().trim();
                        System.out.print("Apellido(s): ");
                        String apellido = entrada.nextLine().trim();
                        System.out.print("Correo electrónico: ");
                        String correo = entrada.nextLine().trim();
                        System.out.print("Teléfono: ");
                        long telefono = entrada.nextLong();
                        entrada.nextLine();

                        System.out.print("¿Deseas registrar dirección? (s/n): ");
                        String respDir = entrada.nextLine().trim();
                        Cliente nuevoCliente;

                        if (respDir.equalsIgnoreCase("s")) {
                            System.out.print("Calle: ");
                            String calle = entrada.nextLine();
                            System.out.print("Número exterior: ");
                            short numero = entrada.nextShort();
                            entrada.nextLine();
                            System.out.print("Colonia: ");
                            String colonia = entrada.nextLine();
                            System.out.print("Alcaldía / Municipio: ");
                            String alcaldia = entrada.nextLine();
                            System.out.print("Estado: ");
                            String estado = entrada.nextLine();
                            System.out.print("Código Postal: ");
                            int cp = entrada.nextInt();
                            entrada.nextLine();

                            Direccion dir = new Direccion(calle, numero, colonia, alcaldia, estado, cp);
                            nuevoCliente = new Cliente(nombre, apellido, correo, telefono, dir);
                        } else {
                            nuevoCliente = new Cliente(nombre, apellido, correo, telefono);
                        }

                        if (ControlClientes.agregarCliente(nuevoCliente)) {
                            System.out.println("Cliente registrado correctamente: " + nuevoCliente.getNombreCompleto());
                        }
                    } catch (InputMismatchException e) {
                        entrada.nextLine();
                        System.out.println("Error: Verifica que teléfono, número y C.P. sean datos numéricos.");
                    }
                    break;

                case 3:
                    System.out.print("Ingresa el nombre completo del paciente: ");
                    String nombreHist = entrada.nextLine().trim();
                    ControlClientes.mostrarHistorial(nombreHist);
                    break;
            
                case 0:
                    System.out.println("Cerrando submenu...");
                    break;

                default:
                    System.out.println("Opción no válida.");
                    break;
            }
        } while (opcion != 0);
    }

    public static void menuInventario() {
        int opcion = -1;

        do {
            System.out.println("\n---Control del inventario, proveedores y lotes---");
            System.out.println("1. Registro de factura de compra y entrada de lotes");
            System.out.println("2. Dar de alta medicamento nuevo");
            System.out.println("3. Ver inventario");
            System.out.println("4. Marcar medicamento como regulado (COFEPRIS)");
            System.out.println("5. Gestión de lotes y caducidades");
            System.out.println("6. Ver facturas registradas");
            System.out.println("0. Salir del submenu");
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
                    try {
                        System.out.print("Nombre del proveedor: ");
                        String proveedor = entrada.nextLine();
                        System.out.print("Número de factura: ");
                        int numFactura = entrada.nextInt();
                        System.out.print("Monto total de la factura ($): ");
                        double montoTotal = entrada.nextDouble();
                        entrada.nextLine();
                        if (ControlFacturas.facturas.containsKey(String.valueOf(numFactura))) {
                            System.out.println("Ya existe una factura con ese número.");
                            break;
                        }

                        Factura factura = new Factura(proveedor, numFactura, montoTotal, LocalDate.now());

                        System.out.print("¿Cuántos lotes distintos incluye esta factura?: ");
                        int numLotes = entrada.nextInt();
                        entrada.nextLine();

                        ArrayList<Lote> nuevos = new ArrayList<>();
                        for (int i = 1; i <= numLotes; i++) {
                            System.out.println("\n--- Lote " + i + " de " + numLotes + " ---");
                            System.out.print("Nombre exacto del medicamento (debe existir en inventario): ");
                            String nomMed = entrada.nextLine().trim();
                            if (ControlInventario.buscarMedicamento(nomMed) == null) {
                                System.out.println("Ese medicamento no está registrado, se omite el lote.");
                                continue;
                            }
                            System.out.print("Número de lote: ");
                            String numLote = entrada.nextLine().trim();
                            System.out.print("Cantidad de cajas recibidas: ");
                            int cant = entrada.nextInt();
                            entrada.nextLine();
                            boolean repetido = ControlLotes.existeLote(nomMed, numLote);
                            for (Lote l : nuevos) {
                                if (l.getNombreMedicamento().equals(nomMed) && l.getNumeroLote().equalsIgnoreCase(numLote)) {
                                    repetido = true;
                                }
                            }
                            if (numLote.isBlank() || cant <= 0 || repetido) {
                                System.out.println("Lote vacío, cantidad inválida o número de lote ya registrado. Repite este lote.");
                                i--;
                                continue;
                            }
                            System.out.print("Fecha de caducidad (AAAA-MM-DD): ");
                            LocalDate caducidad = LocalDate.parse(entrada.nextLine().trim());
                            if (!caducidad.isAfter(LocalDate.now())) {
                                System.out.println("No se puede recibir producto ya caducado. Repite este lote.");
                                i--;
                                continue;
                            }
                            nuevos.add(new Lote(numLote, nomMed, numFactura, cant, caducidad));
                        }
                        if (nuevos.isEmpty()) {
                            System.out.println("La factura no tiene ningún lote válido, no se registró.");
                            break;
                        }
                        for (Lote lote : nuevos) {
                            factura.agregarLote(lote);
                            ControlLotes.agregarLote(lote);
                            ControlInventario.buscarMedicamento(lote.getNombreMedicamento()).reabastecer(lote.getCantidad());
                        }

                        ControlFacturas.agregarFactura(factura);
                        ControlLotes.guardarCambios();
                        ControlInventario.guardarCambios();
                        System.out.println("Factura y lotes registrados. Stock actualizado.");
                    } catch (InputMismatchException e) {
                        entrada.nextLine();
                        System.out.println("Error: Ingresa números válidos.");
                    } catch (DateTimeParseException e) {
                        System.out.println("Error: Formato de fecha inválido. Usa AAAA-MM-DD (ej. 2027-05-15).");
                    }
                    break;

                case 2:
                    try {
                        System.out.print("Nombre comercial del medicamento: ");
                        String nombreMed = entrada.nextLine().trim();
                        System.out.print("Denominación genérica / sustancia activa: ");
                        String denominacion = entrada.nextLine().trim();
                        System.out.print("Marca / Laboratorio: ");
                        String marcaLab = entrada.nextLine().trim();
                        System.out.print("Presentación (ej. Tabletas, Jarabe): ");
                        String presentacion = entrada.nextLine().trim();
                        System.out.print("Concentración numérica (ej. 500): ");
                        double concentracion = entrada.nextDouble();
                        System.out.print("Precio al público ($): ");
                        double precio = entrada.nextDouble();
                        entrada.nextLine();

                        Ficha ficha = new Ficha(denominacion, marcaLab, presentacion, concentracion);
                        Medicamento nuevoMed = new Medicamento(nombreMed, ficha, precio);
                        ControlInventario.agregarMedicamento(nuevoMed);
                        System.out.println("El stock empieza en 0; se agrega registrando una factura con lote y caducidad (opción 1).");
                    } catch (InputMismatchException e) {
                        entrada.nextLine();
                        System.out.println("Error: Verifica que concentración y precio sean numéricos.");
                    }
                    break;

                case 3:
                    ControlInventario.verMedicinas();
                    break;

                case 4:
                    try {
                        System.out.print("Nombre del medicamento a regular: ");
                        String medReg = entrada.nextLine().trim();
                        if (ControlInventario.buscarMedicamento(medReg) == null) {
                            System.out.println("El medicamento no existe en el inventario.");
                            break;
                        }
                        System.out.print("Tipo (1 = Antibiótico, 2 = Medicamento controlado): ");
                        int tipoOp = entrada.nextInt();
                        Tipo tipo = (tipoOp == 2) ? Tipo.CONTROLADO : Tipo.ANTIBIOTICO;
                        if (tipoOp != 1 && tipoOp != 2) {
                            entrada.nextLine();
                            System.out.println("Tipo no válido.");
                            break;
                        }
                        System.out.print("Límite máximo de cajas por venta: ");
                        int limVenta = entrada.nextInt();
                        System.out.print("Límite máximo de cajas por paciente en 30 días: ");
                        int limMensual = entrada.nextInt();
                        entrada.nextLine();

                        ControlRegulados.marcarRegulado(medReg, tipo, limVenta, limMensual);
                        System.out.println("Regulación COFEPRIS guardada para " + medReg + ".");
                    } catch (InputMismatchException e) {
                        entrada.nextLine();
                        System.out.println("Error: Verifica que los límites sean numéricos.");
                    } catch (IllegalArgumentException e) {
                        System.out.println("Error en los datos de regulación: " + e.getMessage());
                    }
                    break;

                case 5:
                    gestionarLotes();
                    break;

                case 6:
                    ControlFacturas.verFacturas();
                    break;

                case 0:
                    System.out.println("Cerrando submenú...");
                    break;

                default:
                    System.out.println("Opción no válida.");
                    break;
            }
        } while (opcion != 0);
    }

    private static void gestionarLotes() {
        int opLote = -1;
        do {
            System.out.println("\n--- Gestión de Lotes y Caducidades ---");
            System.out.println("1. Ver lotes de un medicamento");
            System.out.println("2. Ver lotes próximos a caducar");
            System.out.println("3. Ver lotes ya caducados");
            System.out.println("4. Retirar producto caducado del inventario");
            System.out.println("0. Volver");
            System.out.print("Elige una opción: ");

            try {
                opLote = entrada.nextInt();
                entrada.nextLine();
            } catch (InputMismatchException e) {
                entrada.nextLine();
                System.out.println("Error: Ingresa un número válido.");
                continue;
            }

            switch (opLote) {
                case 1:
                    System.out.print("Nombre exacto del medicamento: ");
                    ControlLotes.verLotes(entrada.nextLine().trim());
                    break;
                case 2:
                    try {
                        System.out.print("Mostrar lotes que caduquen en los próximos cuántos días: ");
                        int dias = entrada.nextInt();
                        entrada.nextLine();
                        ControlLotes.verPorCaducar(dias);
                    } catch (InputMismatchException e) {
                        entrada.nextLine();
                        System.out.println("Error: Ingresa un número entero de días.");
                    }
                    break;
                case 3:
                    ControlLotes.verCaducados();
                    break;
                case 4:
                    ControlLotes.retirarCaducados();
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Opción no válida.");
                    break;
            }
        } while (opLote != 0);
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
                        if (finanzas.cuadrarInventario(nombreMed, fisico) != 0) {
                            System.out.print("¿Ajustar el stock del sistema al conteo físico? (s/n): ");
                            if (entrada.nextLine().trim().equalsIgnoreCase("s")) {
                                finanzas.ajustarStock(nombreMed, fisico);
                            }
                        }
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
