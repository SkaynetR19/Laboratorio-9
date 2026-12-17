/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package menu;
import dao.SocioDAO;
import java.util.List;
import java.util.Scanner;
import model.Socio;
import util.Validador;
/**
 *
 * @author rojas
 */

public class MenuSocio {

    private final SocioDAO socioDAO;
    private final Scanner sc;

    public MenuSocio(SocioDAO socioDAO, Scanner sc) {
        this.socioDAO = socioDAO;
        this.sc = sc;
    }

    public void mostrarMenu() {
        int opcion = -1;

        while (opcion != 0) {
            System.out.println("\n=== GESTION DE SOCIOS ===");
            System.out.println("1. Listar socios");
            System.out.println("2. Registrar socio");
            System.out.println("3. Buscar socio por DNI");
            System.out.println("4. Modificar socio");
            System.out.println("5. Dar de baja lógica a socio");
            System.out.println("6. Eliminar socio");
            System.out.println("0. Volver / Salir");
            System.out.print("Elija una opcion: ");

            opcion = Validador.leerEnteroEntre(sc, 0, 6);

            switch (opcion) {
                case 1 -> listar();
                case 2 -> registrar();
                case 3 -> buscar();
                case 4 -> modificar();
                case 5 -> darBajaLogica();
                case 6 -> eliminar();
                case 0 -> System.out.println("Saliendo del menu de socios...");
                default -> System.out.println("Opcion invalida!");
            }
        }
    }

    private void listar() {
        List<Socio> socios = socioDAO.listarSocios();
        if (socios == null) {
            System.out.println("No se pudieron obtener los socios debido a un error.");
            return;
        }
        if (socios.isEmpty()) {
            System.out.println("No hay socios registrados!");
            return;
        }

        System.out.println("\n=== Lista de socios ===");
        System.out.printf("%-4s %-22s %-12s %-15s %-8s%n", "ID", "NOMBRE", "DNI", "TELÉFONO", "ACTIVO");
        System.out.println("-----------------------------------------------------------------");

        for (Socio s : socios) {
            String tel = (s.getTelefono() == null || s.getTelefono().isBlank()) ? "No registrado" : s.getTelefono();
            System.out.printf("%-4d %-22s %-12s %-15s %-8s%n",
                    s.getId(), s.getNombre(), s.getDni(), tel, s.getActivo() ? "Sí" : "No");
        }
    }

    private void registrar() {
        System.out.print("Nombre completo: ");
        String nombre = sc.nextLine().trim();

        System.out.print("DNI: ");
        String dni = sc.nextLine().trim();

        System.out.print("Telefono: ");
        String telefonoIn = sc.nextLine().trim();
        String telefono = telefonoIn.isEmpty() ? null : telefonoIn;

        java.time.LocalDate fechaAlta = java.time.LocalDate.now();

        Socio nuevo = new Socio(nombre, dni, telefono, fechaAlta);
        if (socioDAO.registrarSocio(nuevo)) {
            System.out.println("Socio registrado con exito!");
        }
    }

    private void buscar() {
        System.out.print("Ingrese el DNI a buscar: ");
        String dni = sc.nextLine().trim();

        Socio encontrado = socioDAO.buscarSocio(dni);
        if (encontrado != null) {
            System.out.println("\n--- Socio encontrado ---");
            System.out.println(encontrado);
        } else {
            System.out.println("No se encontro un socio con el DNI: " + dni);
        }
    }

    private void modificar() {
        System.out.print("DNI del socio a modificar: ");
        String dni = sc.nextLine().trim();
        int opcion = -1;

        while (opcion != 0) {
            System.out.println("\nQue desea modificar?");
            System.out.println("1. Nombre");
            System.out.println("2. Telefono");
            System.out.println("0. Cancelar");
            System.out.print("Elija una opcion: ");
            opcion = Validador.leerEnteroEntre(sc, 0, 2);

            switch (opcion) {
                case 1 -> {
                    System.out.print("Nuevo nombre: ");
                    String nuevoNombre = sc.nextLine().trim();
                    if (socioDAO.modificarSocio(dni, nuevoNombre, "")) {
                        System.out.println("Nombre actualizado correctamente!");
                    }
                }
                case 2 -> {
                    System.out.print("Nuevo telefono: ");
                    String nuevoTelefono = sc.nextLine().trim();
                    if (socioDAO.modificarSocio(dni, "", nuevoTelefono)) {
                        System.out.println("Telefono actualizado correctamente!");
                    }
                }
                case 0 -> System.out.println("Cancelando operacion...");
                default -> System.out.println("Opcion invalida!");
            }
        }
    }

    private void darBajaLogica() {
        System.out.print("Ingrese el ID del socio a dar de baja: ");
        try {
            int idSocio = Integer.parseInt(sc.nextLine().trim());
            if (socioDAO.darBajaSocio(idSocio)) {
                System.out.println("Socio dado de baja logicamente!");
            }
        } catch (NumberFormatException e) {
            System.out.println("El id debe ser un numero entero");
        }
    }

    private void eliminar() {
        System.out.print("Ingrese el ID del socio a eliminar: ");
        try {
            int idSocio = Integer.parseInt(sc.nextLine().trim());
            if (socioDAO.eliminarSocio(idSocio)) {
                System.out.println("Socio eliminado correctamente!");
            }
        } catch (NumberFormatException e) {
            System.out.println("El id debe ser un numero entero");
        }
    }
}