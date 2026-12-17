/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package menu;
import dao.EjemplarDAO;
import dao.LibroDAO;
import java.util.List;
import java.util.Scanner;
import model.Ejemplar;
import model.Estado;
import model.Libro;
import util.Validador;
/**
 *
 * @author rojas
 */
public class MenuEjemplar {

    private final EjemplarDAO ejemplarDAO;
    private final LibroDAO libroDAO;
    private final Scanner sc;

    public MenuEjemplar(EjemplarDAO ejemplarDAO, LibroDAO libroDAO, Scanner sc) {
        this.ejemplarDAO = ejemplarDAO;
        this.libroDAO = libroDAO;
        this.sc = sc;
    }

    public void mostrarMenu() {
        int opc = -1;

        while (opc != 0) {
            System.out.println("\n=== GESTOR DE EJEMPLARES ===");
            System.out.println("1. Listar ejemplares de un Libro");
            System.out.println("2. Registrar ejemplar de un Libro");
            System.out.println("3. Modificar estado de un Ejemplar");
            System.out.println("4. Eliminar ejemplares de un Libro");
            System.out.println("0. Volver / Salir");
            System.out.print("Elija una opcion: ");

            opc = Validador.leerEnteroEntre(sc, 0, 4);

            switch (opc) {
                case 1 -> listar();
                case 2 -> registrar();
                case 3 -> modificar();
                case 4 -> eliminar();
                case 0 -> System.out.println("Saliendo del menu de ejemplares...");
                default -> System.out.println("Opcion invalida!");
            }
        }
    }

    private void listar() {
        System.out.print("Ingrese el ISBN del libro: ");
        String isbn = sc.nextLine().trim();

        if (isbn.isBlank()) {
            System.out.println("El isbn esta vacio");
            return;
        }

        Libro encontrado = libroDAO.buscarLibro(isbn);
        if (encontrado == null) {
            System.out.println("No existe el libro con el ISBN " + isbn);
            return;
        }

        List<Ejemplar> ejemplares = ejemplarDAO.listarEjemplares(isbn);
        if (ejemplares == null) {
            System.out.println("No se pudieron listar los ejemplares debido a un error.");
            return;
        }
        if (ejemplares.isEmpty()) {
            System.out.println("No existen ejemplares de este libro");
            return;
        }

        System.out.println("\nLibro: " + encontrado.getTitulo());
        System.out.println();
        System.out.printf("%-10s %-15s%n", "Ejemplar", "Estado");
        System.out.println("-------------------------");

        for (Ejemplar e : ejemplares) {
            System.out.printf("%-10d %-15s%n", e.getNroEjemplar(), e.getEstado());
        }
    }

    private void registrar() {
        System.out.print("ISBN del libro: ");
        String isbn = sc.nextLine().trim();

        if (isbn.isBlank()) {
            System.out.println("El ISBN no puede estar vacio.");
            return;
        }

        if (libroDAO.buscarLibro(isbn) == null) {
            System.out.println("No existe un libro registrado con ISBN " + isbn);
            return;
        }

        Integer nroEjemplar = null;
        while (nroEjemplar == null) {
            System.out.print("Numero de ejemplar: ");
            String entrada = sc.nextLine().trim();

            try {
                int num = Integer.parseInt(entrada);
                if (num <= 0) {
                    System.out.println("El numero de ejemplar debe ser mayor que 0");
                    continue;
                }
                if (ejemplarDAO.existeEjemplar(isbn, num)) {
                    System.out.println("Ya existe el ejemplar num " + num + " para el ISBN " + isbn);
                    continue;
                }
                nroEjemplar = num;
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un numero valido");
            }
        }

        Ejemplar nuevo = new Ejemplar(isbn, nroEjemplar);
        if (ejemplarDAO.registrarEjemplar(nuevo)) {
            System.out.println("Ejemplar registrado con exito");
        }
    }

    public void modificar() {
        System.out.print("ISBN del libro: ");
        String isbn = sc.nextLine().trim();

        if (isbn.isBlank()) {
            System.out.println("El ISBN no puede estar vacio.");
            return;
        }

        System.out.print("Nro de ejemplar: ");
        String entrada = sc.nextLine().trim();
        Integer nroEjemplar;
        try {
            int num = Integer.parseInt(entrada);
            if (num <= 0) {
                System.out.println("El numero de ejemplar debe ser mayor que 0");
                return;
            }
            nroEjemplar = num;
        } catch (NumberFormatException e) {
            System.out.println("Ingrese un numero valido");
            return;
        }

        if (!ejemplarDAO.existeEjemplar(isbn, nroEjemplar)) {
            System.out.println("No existe el ejemplar " + nroEjemplar + " para el ISBN " + isbn);
            return;
        }

        System.out.println("Nuevo estado del ejemplar: ");
        System.out.println("1. Disponible");
        System.out.println("2. Prestado");
        System.out.println("0. Cancelar");
        System.out.print("Elija una opcion: ");

        int opc = Validador.leerEnteroEntre(sc, 0, 2);

        switch (opc) {
            case 1 -> {
                if (ejemplarDAO.modificarEjemplar(isbn, nroEjemplar, Estado.DISPONIBLE.getDescripcion())) {
                    System.out.println("Estado actualizado a Disponible");
                }
            }
            case 2 -> {
                if (ejemplarDAO.modificarEjemplar(isbn, nroEjemplar, Estado.PRESTADO.getDescripcion())) {
                    System.out.println("Estado actualizado a Prestado");
                }
            }
            case 0 -> System.out.println("Cancelando...");
        }
    }

    public void eliminar() {
        System.out.print("ISBN del libro: ");
        String isbn = sc.nextLine().trim();

        if (ejemplarDAO.eliminarEjemplares(isbn, sc)) {
            System.out.println("Se eliminaron todos los ejemplares del libro");
        }
    }
}
