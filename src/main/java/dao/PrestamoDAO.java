/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import model.Ejemplar;
import model.EjemplarId;
import model.Estado;
import model.Libro;
import model.Prestamo;
import model.Socio;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateUtil;
/**
 *
 * @author rojas
 */
public class PrestamoDAO {

    public void listarPrestamos() {
        String hql = """
                SELECT p.idPrestamo,
                       s.nombre,
                       l.titulo,
                       p.nroEjemplar,
                       p.fechaPrestamo,
                       p.fechaDevolucionPrevista,
                       p.fechaDevolucionReal
                FROM Prestamo p, Socio s, Libro l, Ejemplar e
                WHERE p.idSocio = s.idSocio
                  AND p.ISBN = l.ISBN
                  AND e.ISBN = p.ISBN
                  AND e.nroEjemplar = p.nroEjemplar
                ORDER BY p.idPrestamo
                """;

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Object[]> filas = session.createQuery(hql, Object[].class).getResultList();

            System.out.println("\n=== Lista de Préstamos ===");
            System.out.printf("%-4s | %-20s | %-28s | %-11s | %-11s | %-12s%n",
                    "ID", "SOCIO", "LIBRO", "F. PRÉSTAMO", "F. PREVISTA", "DEVOLUCIÓN");
            System.out.println("----------------------------------------------------------------------------------------------------");

            if (filas.isEmpty()) {
                System.out.println("No hay préstamos registrados.");
                return;
            }

            for (Object[] fila : filas) {
                int id = (Integer) fila[0];
                String nombreSocio = (String) fila[1];
                String tituloLibro = (String) fila[2];
                LocalDate fPrestamoDate = (LocalDate) fila[4];
                LocalDate fPrevistaDate = (LocalDate) fila[5];
                LocalDate fRealDate = (LocalDate) fila[6];

                String fPrestamo = fPrestamoDate != null ? fPrestamoDate.format(fmt) : "-";
                String fPrevista = fPrevistaDate != null ? fPrevistaDate.format(fmt) : "-";
                String fReal = fRealDate != null ? fRealDate.format(fmt) : "Pendiente";

                System.out.printf("%-4d | %-20s | %-28s | %-11s | %-11s | %-12s%n",
                        id, nombreSocio, tituloLibro, fPrestamo, fPrevista, fReal);
            }
        } catch (Exception e) {
            System.out.println("ERROR: no se pudieron listar los préstamos. " + e.getMessage());
        }
    }

    public boolean registrarPrestamo(Prestamo p) {
        if (p == null) {
            System.out.println("Los datos del préstamo no pueden estar vacíos.");
            return false;
        }

        int idSocio = p.getIdSocio();
        String isbn = p.getIsbn() != null ? p.getIsbn().trim() : "";
        int nroEjemplar = p.getNroEjemplar();
        LocalDate fechaPrestamo = p.getFechaPrestamo();
        LocalDate fechaPrevista = p.getFechaDevolucionPrevista();

        if (idSocio <= 0 || isbn.isEmpty() || nroEjemplar <= 0 || fechaPrestamo == null || fechaPrevista == null) {
            System.out.println("ERROR: socio, ISBN, número de ejemplar, fecha de préstamo y fecha prevista son obligatorios.");
            return false;
        }

        if (fechaPrevista.isBefore(fechaPrestamo)) {
            System.out.println("ERROR: la fecha prevista de devolución no puede ser anterior a la fecha del préstamo.");
            return false;
        }

        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Socio socio = session.find(Socio.class, idSocio);
            if (socio == null) {
                System.out.println("No existe un socio con ID: " + idSocio);
                return false;
            }

            if (!Boolean.TRUE.equals(socio.getActivo())) {
                System.out.println("No se puede registrar el préstamo: el socio con ID " + idSocio + " está dado de baja.");
                return false;
            }
            
            Libro libro = session.find(Libro.class, isbn);
            if (libro == null) {
                System.out.println("No existe un libro con ISBN: " + isbn);
                return false;
            }

            Ejemplar ejemplar = session.find(Ejemplar.class, new EjemplarId(isbn, nroEjemplar));
            if (ejemplar == null) {
                System.out.println("No existe el ejemplar #" + nroEjemplar + " para el ISBN " + isbn);
                return false;
            }

            if (!ejemplar.getEstado().equalsIgnoreCase(Estado.DISPONIBLE.getDescripcion())) {
                System.out.println("El ejemplar " + nroEjemplar + " no está disponible");
                return false;
            }

            p.setIsbn(isbn);
            p.setFechaDevReal(null);

            tx = session.beginTransaction();
            session.persist(p);
            ejemplar.setEstado(Estado.PRESTADO.getDescripcion());
            tx.commit();

            System.out.println("Id generado para el prestamo: " + p.getIdPrestamo());
            return true;
        } catch (Exception e) {
            if (tx != null && tx.getStatus().canRollback()) {
                tx.rollback();
            }
            System.out.println("ERROR al registrar préstamo: " + e.getMessage());
            return false;
        }
    }

    public boolean registrarDevolucion(int idPrestamo, LocalDate fechaDevReal) {
        if (fechaDevReal == null) {
            System.out.println("La fecha de devolución real no puede estar vacía.");
            return false;
        }

        Transaction tx = null;
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            tx = s.beginTransaction();

            Prestamo encontrado = s.find(Prestamo.class, idPrestamo);
            if (encontrado == null) {
                System.out.println("No existe un prestamo para este id " + idPrestamo);
                tx.rollback();
                return false;
            }

            if (encontrado.getFechaDevolucionReal() != null) {
                System.out.println("El prestamo ya fue devuelto");
                tx.rollback();
                return false;
            }

            if (encontrado.getFechaPrestamo() != null && fechaDevReal.isBefore(encontrado.getFechaPrestamo())) {
                System.out.println("La fecha de devolucion no puede ser anterior a la fecha del prestamos");
                tx.rollback();
                return false;
            }

            Ejemplar ejemplar = s.find(Ejemplar.class, new EjemplarId(encontrado.getIsbn(), encontrado.getNroEjemplar()));
            if (ejemplar == null) {
                System.out.println("No se encontró el ejemplar asociado al préstamo.");
                tx.rollback();
                return false;
            }

            encontrado.setFechaDevReal(fechaDevReal);
            ejemplar.setEstado(Estado.DISPONIBLE.getDescripcion());

            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null && tx.getStatus().canRollback()) {
                tx.rollback();
            }
            System.out.println("ERROR al registrar devolucion " + e.getMessage());
            return false;
        }
    }

    public Prestamo buscarPrestamo(int idPrestamo) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.find(Prestamo.class, idPrestamo);
        } catch (Exception e) {
            System.out.println("ERROR al buscar prestamo " + e.getMessage());
            return null;
        }
    }
}