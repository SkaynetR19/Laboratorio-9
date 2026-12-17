/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import java.util.ArrayList;
import java.util.List;
import model.Libro;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateUtil;

/**
 *
 * @author rojas
 */
public class LibroDAO {
    public List<Libro> listarLibros(){
        try(Session session = HibernateUtil.getSessionFactory().openSession()){
            return session.createQuery("FROM Libro", Libro.class).getResultList();
        }catch(Exception e){
            System.out.println("ERROR: no se pudo listar los libros " + e.getMessage());
            return null;
        }
    }
    
    public boolean registrarLibro(Libro l){
        if (l == null) {
            System.out.println("Los datos del libro no pueden estar vacios");
            return false;
        }
        
        String isbn = l.getIsbn() != null ? l.getIsbn().trim() : "";
        String titulo = l.getTitulo() != null ? l.getTitulo().trim() : "";
        String autor = l.getAutor() != null ? l.getAutor().trim() : "";

        if (isbn.isEmpty() || titulo.isEmpty() || autor.isEmpty()) {
            System.out.println("ERROR: el ISBN, titulo o autor no pueden estar vacios");
            return false;
        }                
        
        Transaction tx = null;
        try(Session session = HibernateUtil.getSessionFactory().openSession()){
            tx = session.beginTransaction();
            session.persist(l);
            tx.commit();
            return true;
        }catch(Exception e){
            if (tx != null && tx.getStatus().canRollback()) {
                tx.rollback();
            }
            System.out.println("ERROR al registrar libro. " + e.getMessage());
            return false;
        }
    }
    
    public Libro buscarLibro(String isbn){
        if (isbn == null || isbn.isBlank() || isbn.isEmpty()) {
            System.out.println("El ISBN esta vacio!");
            return null;
        }
        
        try(Session session = HibernateUtil.getSessionFactory().openSession()){
            return session.find(Libro.class, isbn);
        }catch(Exception e){
            System.out.println("ERROR al buscar libro. " + e.getMessage());
            return null;
        }
    }
    
    public boolean modificarLibro(String isbn, String nTitulo, String nAutor, String nEditorial, Integer nAnioPub){
        if (isbn == null || isbn.isBlank()) {
            System.out.println("El ISBN esta vacio!");
            return false;
        }
        
        Transaction tx = null;
        try(Session session = HibernateUtil.getSessionFactory().openSession()){
            tx = session.beginTransaction();
            
            Libro actual = session.find(Libro.class, isbn.trim());
            if (actual == null) {
                System.out.println("No existe el libro con el ISBN " + isbn);
                tx.rollback();
                return false;
            }
            
            if (nTitulo != null && !nTitulo.trim().isEmpty()) {
                actual.setTitulo(nTitulo.trim());
            }
            if (nAutor != null && !nAutor.trim().isEmpty()) {
                actual.setAutor(nAutor);
            }
            if (nEditorial != null && !nEditorial.trim().isEmpty()) {
                actual.setEditorial(nEditorial);
            }
            if (nAnioPub != null) {
                actual.setAnioPub(nAnioPub);
            }
            
            tx.commit();
            return true;
        }catch(Exception e){
            if (tx != null && tx.getStatus().canRollback()) {
                tx.rollback();
            }
            System.out.println("ERROR al modificar el libro " + e.getMessage());
            return false;
        }
    }
    
    public boolean eliminarLibro(String isbn){
        if (isbn == null || isbn.isBlank()) {
            System.out.println("El ISBN esta vacio!");
            return false;
        }
        
        Transaction tx = null;
        try(Session s = HibernateUtil.getSessionFactory().openSession()){
            Long cantidadEjemplares = s.createQuery("SELECT COUNT(e) FROM Ejemplar e WHERE e.ISBN = :isbn", Long.class).setParameter("isbn", isbn).getSingleResult();
            
            if (cantidadEjemplares != null && cantidadEjemplares > 0) {
                System.out.println("No se puede eliminar el libro porque tiene ejemplares asociados!");
                return false;
            }
            
            tx = s.beginTransaction();
            Libro encontrado = s.find(Libro.class, isbn.trim());
            if (encontrado == null) {
                System.out.println("El libro con ISBN " + isbn + " no existe");
                tx.rollback();
                return false;
            }
            
            s.remove(encontrado);
            tx.commit();
            return true;
        }catch(Exception e){
            if (tx != null && tx.getStatus().canRollback()) {
                tx.rollback();
            }
            System.out.println("ERROR al eliminar libro " + e.getMessage());
            return false;
        }
    }
}
