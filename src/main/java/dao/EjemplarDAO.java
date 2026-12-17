/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import model.Ejemplar;
import model.EjemplarId;
import model.Estado;
import model.Libro;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateUtil;
/**
 *
 * @author rojas
 */
public class EjemplarDAO {

    public List<Ejemplar> listarEjemplares(String isbn) {
        if (isbn == null || isbn.isBlank()) {
            System.out.println("El ISBN esta vacio");
            return null;
        }
        
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            Libro libro = s.find(Libro.class, isbn);
            if (libro == null) {
                System.out.println("No existe el libro con el ISBN " + isbn);
                return null;
            }
            return s.createQuery("FROM Ejemplar e WHERE e.ISBN = :isbn ORDER BY e.nroEjemplar", Ejemplar.class).setParameter("isbn", isbn).getResultList();
        } catch (Exception e) {
            System.out.println("ERROR no se pudo listar los ejemplares " + e.getMessage());
            return new ArrayList<>();
        }
    }   

    public boolean registrarEjemplar(Ejemplar e) {
        if (e == null) {
            System.out.println("Datos nulos");
            return false;
        }

        String isbn = e.getIsbn() != null ? e.getIsbn().trim() : "";
        Integer nroEjemplar = e.getNroEjemplar();
        String estado = e.getEstado() != null ? e.getEstado().trim() : "";

        if (isbn.isEmpty() || nroEjemplar == null || estado.isEmpty()) {
            System.out.println("ERROR: ISBN, nroEjemplar o estado no pueden estar vacios");
            return false;
        }

        Transaction tx = null;
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            Libro libro = s.find(Libro.class, isbn);
            if (libro == null) {
                System.out.println("No existe un libro registrado con ISBN " + isbn);
                return false;
            }

            Ejemplar encontrado = s.find(Ejemplar.class, new EjemplarId(isbn, nroEjemplar));
            if (encontrado != null) {
                System.out.println("Ya existe un ejemplar con el nro " + nroEjemplar);
                return false;
            }
            
            if (e.getEstado() == null || e.getEstado().isBlank()) {///////////////////////////////////
                e.setEstado(Estado.DISPONIBLE.getDescripcion());
            } else {
                e.setEstado(estado);
            }

            tx = s.beginTransaction();
            s.persist(e);
            tx.commit();
            return true;
        } catch (Exception ex) {
            if (tx != null && tx.getStatus().canRollback()) {
                tx.rollback();
            }
            System.out.println("ERROR al registrar el ejemplar " + ex.getMessage());
            return false;
        }
    }

    public boolean modificarEjemplar(String isbn, Integer nroEjemplar, String nuevoEstado) {
        if (isbn == null || isbn.isBlank() || nroEjemplar == null) {
            System.out.println("ISBN o numero de ejemplar invalido");
            return false;
        }
        if (nuevoEstado == null || nuevoEstado.isBlank()) {
            System.out.println("El nuevo estado no puede estar vacio");
            return false;
        }
        
        Transaction tx = null;
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            Libro libro = s.find(Libro.class, isbn);
            if (libro == null) {
                System.out.println("No existe el libro con el ISBN " + isbn);
                return false;
            }

            tx = s.beginTransaction();
            Ejemplar actual = s.find(Ejemplar.class, new EjemplarId(isbn, nroEjemplar));
            if (actual == null) {
                System.out.println("El nro de Ejemplar ingresado no existe en la lista para el ISBN " + isbn);
                tx.rollback();
                return false;
            }

            actual.setEstado(nuevoEstado.trim());
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null && tx.getStatus().canRollback()) {
                tx.rollback();
            }
            System.out.println("ERROR al actualizar el ejemplar " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarEjemplares(String isbn, Scanner sc) {
        if (isbn == null || isbn.isBlank()) {
            System.out.println("No existen Libros con el ISBN " + isbn);
            return false;
        }
        
        Transaction tx = null;
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            Libro libro = s.find(Libro.class, isbn);
            if (libro == null) {
                System.out.println("No existen Libros con el ISBN " + isbn);
                return false;
            }

            Long prestamosSinDevolver = s.createQuery("SELECT COUNT(p) FROM Prestamo p WHERE p.ISBN = :isbn AND p.fechaDevolucionReal IS NULL", Long.class).setParameter("isbn", isbn).getSingleResult();

            if (prestamosSinDevolver != null && prestamosSinDevolver > 0) {
                String opc = "";
                while (!opc.equalsIgnoreCase("S") && !opc.equalsIgnoreCase("N")) {
                    System.out.println("El ISBN ingresado posee ejemplares prestados!");
                    System.out.println("Desea eliminar los ejemplares de todas formas? (S / N)");
                    opc = sc.nextLine().trim();

                    if (!opc.equalsIgnoreCase("S") && !opc.equalsIgnoreCase("N")) {
                        System.out.println("Opcion invalida!");
                    }
                }

                if (opc.equalsIgnoreCase("N")) {
                    return false;
                }
            }

            tx = s.beginTransaction();
            int eliminados = s.createMutationQuery("DELETE FROM Ejemplar e WHERE e.ISBN = :isbn").setParameter("isbn", isbn).executeUpdate();
            tx.commit();
            
            return eliminados > 0;
        } catch (Exception e) {
            if (tx != null && tx.getStatus().canRollback()) {
                tx.rollback();
            }
            System.out.println("ERROR al eliminar ejemplares " + e.getMessage());
            return false;
        }
    }
    
    public boolean existeEjemplar(String isbn, int nroEjemplar) {
        if (isbn == null || isbn.isBlank()) {
            System.out.println("No existe un libro con ISBN " + isbn);
            return false;
        }
        
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            Libro libro = s.find(Libro.class, isbn);
            if (libro == null) {
                System.out.println("No existe un libro con ISBN " + isbn);
                return false;
            }

            Ejemplar encontrado = s.find(Ejemplar.class, new EjemplarId(isbn, nroEjemplar));
            return encontrado != null;
        } catch (Exception ex) {
            System.out.println("ERROR al verificar ejemplar: " + ex.getMessage());
            return false;
        }
    }
}
