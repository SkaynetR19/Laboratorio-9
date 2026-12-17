/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package menu;

/**
 *
 * @author rojas
 */
import dao.EjemplarDAO;
import dao.LibroDAO;
import dao.PrestamoDAO;
import dao.SocioDAO;
import java.util.Scanner;
import util.HibernateUtil;
import util.Validador;

public class Menu {

    private final Scanner sc;
    private final MenuLibro menuLibro;
    private final MenuSocio menuSocio;
    private final MenuEjemplar menuEjemplar;
    private final MenuPrestamo menuPrestamo;

    public Menu(Scanner sc) {
        this.sc = sc;
        LibroDAO libroDAO = new LibroDAO();
        SocioDAO socioDAO = new SocioDAO();
        EjemplarDAO ejemplarDAO = new EjemplarDAO();
        PrestamoDAO prestamoDAO = new PrestamoDAO();
        this.menuLibro = new MenuLibro(libroDAO, sc);
        this.menuSocio = new MenuSocio(socioDAO, sc);
        this.menuEjemplar = new MenuEjemplar(ejemplarDAO, libroDAO, sc);
        this.menuPrestamo = new MenuPrestamo(prestamoDAO, sc);
    }

    public void iniciar() {
        int opcion = -1;

        try {
            while (opcion != 0) {
                System.out.println("\n=== SISTEMA DE BIBLIOTECA ===");
                System.out.println("1. Gestionar Libros");
                System.out.println("2. Gestionar Socios");
                System.out.println("3. Gestionar Ejemplares");
                System.out.println("4. Gestionar Préstamos");
                System.out.println("0. Salir");
                System.out.print("Elija una opcion: ");

                opcion = Validador.leerEnteroEntre(sc, 0, 4);

                switch (opcion) {
                    case 1 -> menuLibro.mostrarMenu();
                    case 2 -> menuSocio.mostrarMenu();
                    case 3 -> menuEjemplar.mostrarMenu();
                    case 4 -> menuPrestamo.mostrarMenu();
                    case 0 -> System.out.println("Saliendo del sistema...");
                    default -> System.out.println("Opcion invalida!");
                }
            }
        } finally {
            HibernateUtil.shutdown();
        }
    }
}