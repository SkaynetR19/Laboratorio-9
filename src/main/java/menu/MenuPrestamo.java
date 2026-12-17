/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package menu;
import dao.PrestamoDAO;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;
import model.Prestamo;
import util.Validador;
/**
 *
 * @author rojas
 */
public class MenuPrestamo {

    private final PrestamoDAO prestamoDAO;
    private final Scanner sc;
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public MenuPrestamo(PrestamoDAO prestamoDAO, Scanner sc) {
        this.prestamoDAO = prestamoDAO;
        this.sc = sc;
    }

    public void mostrarMenu() {
        int opc = -1;

        while (opc != 0) {
            System.out.println("\n=== GESTOR DE PRESTAMOS ===");
            System.out.println("1. Listar prestamos");
            System.out.println("2. Registrar prestamo");
            System.out.println("3. Registrar devolucion");
            System.out.println("0. Volver / Salir");
            System.out.print("Elija una opcion: ");

            opc = Validador.leerEnteroEntre(sc, 0, 3);

            switch (opc) {
                case 1 -> listar();
                case 2 -> registrarPrestamo();
                case 3 -> registrarDevolucion();
                case 0 -> System.out.println("Saliendo del menu de prestamos...");
                default -> System.out.println("Opcion invalida!");
            }
        }
    }

    public void listar() {
        prestamoDAO.listarPrestamos();
    }

    public void registrarPrestamo() {
        int idSocio = leerEnteroPositivo("ID del socio: ");
        if (idSocio <= 0) {
            return;
        }

        System.out.print("ISBN: ");
        String isbn = sc.nextLine().trim();
        if (isbn.isEmpty()) {
            System.out.println("El ISBN no puede estar vacío.");
            return;
        }

        int nroEjemplar = leerEnteroPositivo("Número de ejemplar: ");
        if (nroEjemplar <= 0) {
            return;
        }

        LocalDate fechaPrestamo = leerFechaOpcional("Fecha de préstamo (dd/MM/yyyy, Enter para hoy): ", LocalDate.now());

        int dias = leerEnteroPositivo("Cantidad de días del préstamo: ");
        if (dias <= 0) {
            return;
        }
        LocalDate fechaDevPrevista = fechaPrestamo.plusDays(dias);

        Prestamo nuevo = new Prestamo(idSocio, isbn, nroEjemplar, fechaPrestamo, fechaDevPrevista);

        if (prestamoDAO.registrarPrestamo(nuevo)) {
            System.out.println("¡Préstamo registrado con éxito!");
        } else {
            System.out.println("No se pudo registrar el préstamo.");
        }
    }

    public void registrarDevolucion() {
        int idPrestamo = leerEnteroPositivo("Id prestamo: ");
        if (idPrestamo <= 0) {
            return;
        }

        Prestamo encontrado = prestamoDAO.buscarPrestamo(idPrestamo);

        if (encontrado == null) {
            System.out.println("Prestamo no encontrado para este id " + idPrestamo);
            return;
        }

        if (encontrado.getFechaDevolucionReal() != null) {
            System.out.println("El prestamo ya fue devuelto");
            return;
        }

        LocalDate fechaDevReal = leerFechaDevolucionReal(encontrado.getFechaPrestamo());

        if (prestamoDAO.registrarDevolucion(idPrestamo, fechaDevReal)) {
            System.out.println("Devolucion del libro registrada!");
        } else {
            System.out.println("No se registro la devolucion");
        }
    }

    private int leerEnteroPositivo(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = sc.nextLine().trim();
            try {
                int valor = Integer.parseInt(entrada);
                if (valor <= 0) {
                    System.out.println("Debe ingresar un número mayor que 0.");
                    continue;
                }
                return valor;
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un número entero válido.");
            }
        }
    }

    private LocalDate leerFechaOpcional(String mensaje, LocalDate valorPorDefecto) {
        while (true) {
            System.out.print(mensaje);
            String entrada = sc.nextLine().trim();
            if (entrada.isEmpty()) {
                return valorPorDefecto;
            }
            try {
                return LocalDate.parse(entrada, FORMATO_FECHA);
            } catch (DateTimeParseException e) {
                System.out.println("Formato inválido. Use dd/MM/yyyy (ej: 16/12/2026).");
            }
        }
    }

    private LocalDate leerFechaDevolucionReal(LocalDate fechaPrestamo) {
        while (true) {
            System.out.print("Fecha de devolución real (dd/MM/yyyy, Enter para la fecha de hoy): ");
            String entrada = sc.nextLine().trim();
            if (entrada.isEmpty()) {
                LocalDate hoy = LocalDate.now();
                if (fechaPrestamo != null && hoy.isBefore(fechaPrestamo)) {
                    System.out.println("La fecha de hoy no puede ser anterior a la fecha del préstamo ("
                            + fechaPrestamo.format(FORMATO_FECHA) + ").");
                    continue;
                }
                return hoy;
            }
            try {
                LocalDate fechaIngresada = LocalDate.parse(entrada, FORMATO_FECHA);
                if (fechaIngresada.isBefore(fechaPrestamo)) {
                    System.out.println("La fecha de devolución real no puede ser anterior a la fecha del préstamo (" + fechaPrestamo.format(FORMATO_FECHA) + ").");
                    continue;
                }
                return fechaIngresada;
            } catch (DateTimeParseException e) {
                System.out.println("Formato inválido. Use dd/MM/yyyy (ej: 16/12/2026).");
            }
        }
    }
}