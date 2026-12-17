/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package menu;
import dao.LibroDAO;
import java.util.List;
import java.util.Scanner;
import model.Libro;
import util.Validador;
/**
 *
 * @author rojas
 */
public class MenuLibro {

    private final LibroDAO libroDAO;
    private final Scanner sc;

    public MenuLibro(LibroDAO libroDAO, Scanner sc) {
        this.libroDAO = libroDAO;
        this.sc = sc;
    }

    public void mostrarMenu() {
        int opc = -1;

        while (opc != 0) {
            System.out.println("\n=== GESTOR DE LIBROS ===");
            System.out.println("1. Listar libros");
            System.out.println("2. Registrar libro");
            System.out.println("3. Buscar libro por ISBN");
            System.out.println("4. Modificar libro");
            System.out.println("5. Eliminar libro");
            System.out.println("0. Volver / Salir");
            System.out.print("Elija una opcion: ");

            opc = Validador.leerEnteroEntre(sc, 0, 5);

            switch (opc) {
                case 1 -> listar();
                case 2 -> registrar();
                case 3 -> buscar();
                case 4 -> modificar();
                case 5 -> eliminar();
                case 0 -> System.out.println("Saliendo del menu de libros...");
                default -> System.out.println("Opcion invalida!");
            }
        }
    }

    private void listar() {
        List<Libro> libros = libroDAO.listarLibros();
        if (libros == null) {
            System.out.println("No se pudieron obtener los libros debido a un error.");
            return;
        }
        if (libros.isEmpty()) {
            System.out.println("No hay libros registrados!");
            return;
        }

        System.out.println("\n=== Lista de libros ===");
        System.out.printf("%-15s %-30s %-25s%n", "ISBN", "TITULO", "AUTOR");
        System.out.println("------------------------------------------------------------------------");

        for (Libro l : libros) {
            System.out.printf("%-15s %-30s %-25s%n", l.getIsbn(), l.getTitulo(), l.getAutor());
        }
    }

    private void registrar() {
        System.out.print("ISBN: ");
        String isbn = sc.nextLine().trim();

        if (libroDAO.buscarLibro(isbn) != null) {
            System.out.println("Ya existe un libro con ese ISBN!");
            return;
        }

        System.out.print("Titulo: ");
        String titulo = sc.nextLine().trim();

        System.out.print("Autor: ");
        String autor = sc.nextLine().trim();

        System.out.print("Editorial: ");
        String editorialIn = sc.nextLine().trim();
        String editorial = editorialIn.isEmpty() ? null : editorialIn;

        System.out.print("Año de publicacion: ");
        String anioIn = sc.nextLine().trim();
        Integer anio = null;
        if (!anioIn.isEmpty()) {
            try {
                anio = Integer.valueOf(anioIn);
            } catch (NumberFormatException e) {
                System.out.println("Año invalido, Se registrara sin año de publicacion.");
            }
        }

        Libro nuevo = new Libro(isbn, titulo, autor, editorial, anio);
        if (libroDAO.registrarLibro(nuevo)) {
            System.out.println("Libro registrado con exito!");
        }
    }

    private void buscar() {
        System.out.print("Ingrese el ISBN a buscar: ");
        String isbn = sc.nextLine().trim();

        Libro encontrado = libroDAO.buscarLibro(isbn);

        if (encontrado != null) {
            System.out.println("\n--- Libro encontrado ---");
            System.out.println(encontrado);
        } else {
            System.out.println("No se encontro un libro con el ISBN: " + isbn);
        }
    }

    private void modificar() {
        System.out.print("ISBN del libro a modificar: ");
        String isbn = sc.nextLine().trim();

        if (libroDAO.buscarLibro(isbn) == null) {
            System.out.println("No existe un libro con ISBN " + isbn);
            return;
        }

        int opc = -1;

        while (opc != 0) {
            System.out.println("\nQue desea modificar?");
            System.out.println("1. Titulo");
            System.out.println("2. Autor");
            System.out.println("3. Editorial");
            System.out.println("4. Año de publicacion");
            System.out.println("0. Cancelar");
            System.out.print("Elija una opcion: ");
            opc = Validador.leerEnteroEntre(sc, 0, 4);

            switch (opc) {
                case 1 -> {
                    System.out.print("Nuevo titulo: ");
                    String nuevoTitulo = sc.nextLine().trim();
                    if (libroDAO.modificarLibro(isbn, nuevoTitulo, "", "", null)) {
                        System.out.println("Titulo actualizado correctamente!");
                    }
                }
                case 2 -> {
                    System.out.print("Nuevo autor: ");
                    String nuevoAutor = sc.nextLine().trim();
                    if (libroDAO.modificarLibro(isbn, "", nuevoAutor, "", null)) {
                        System.out.println("Autor actualizado correctamente!");
                    }
                }
                case 3 -> {
                    System.out.print("Nueva editorial: ");
                    String nuevaEditorial = sc.nextLine().trim();
                    if (libroDAO.modificarLibro(isbn, "", "", nuevaEditorial, null)) {
                        System.out.println("Editorial actualizada correctamente!");
                    }
                }
                case 4 -> {
                    System.out.print("Nuevo año de publicacion: ");
                    try {
                        Integer nuevoAnioPub = Integer.valueOf(sc.nextLine().trim());
                        if (libroDAO.modificarLibro(isbn, "", "", "", nuevoAnioPub)) {
                            System.out.println("Año de publicacion actualizado Correctamente");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Año invalido. Debe ingresar un numero entero.");
                    }
                }
                case 0 -> System.out.println("Cancelando operacion...");
                default -> System.out.println("Opcion invalida!");
            }
        }
    }

    private void eliminar() {
        System.out.print("Ingrese el ISBN del libro a eliminar: ");
        String isbn = sc.nextLine().trim();

        Libro encontrado = libroDAO.buscarLibro(isbn);

        if (encontrado == null) {
            System.out.println("No existe el libro con ISBN " + isbn);
            return;
        }

        String opc = "";

        while (!opc.equalsIgnoreCase("S") && !opc.equalsIgnoreCase("N")) {
            System.out.println("Esta seguro que desea eliminar el libro [" + encontrado.getTitulo() + "] (S/N)");
            opc = sc.nextLine().trim();

            if (!opc.equalsIgnoreCase("S") && !opc.equalsIgnoreCase("N")) {
                System.out.println("Opcion invalida!");
            }
        }

        if (opc.equalsIgnoreCase("S")) {
            if (libroDAO.eliminarLibro(isbn)) {
                System.out.println("Libro con ISBN " + isbn + " eliminado correctamente!");
            }
        } else {
            System.out.println("Cancelando operacion...");
        }
    }
}