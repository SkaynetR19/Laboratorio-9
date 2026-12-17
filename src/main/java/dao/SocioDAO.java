/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import java.util.ArrayList;
import java.util.List;
import model.Socio;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateUtil;

/**
 *
 * @author rojas
 */
public class SocioDAO {
    public List<Socio> listarSocios(){
        try(Session s = HibernateUtil.getSessionFactory().openSession()){
            return s.createQuery("FROM Socio", Socio.class).getResultList();
        }catch(Exception e){
            System.out.println("ERROR no se pudo listar los socios " + e.getMessage());
            return null;
        }
    }
    
    public boolean registrarSocio(Socio s){
        if (s == null) {
            System.out.println("Los datos de socio no pueden estar vacios");
            return false;
        }
        
        String nombre = s.getNombre() != null ? s.getNombre().trim() : "";
        String dni = s.getDni() != null ? s.getDni().trim() : "";
        
        if (nombre.isEmpty() || dni.isEmpty() || s.getFechaAlta() == null) {
            System.out.println("El nombre, dni o fechaAlta no pueden estar vacios");
            return false;
        }
        
        Transaction tx = null;
        try(Session ses = HibernateUtil.getSessionFactory().openSession()){
            tx = ses.beginTransaction();
            ses.persist(s);
            tx.commit();
            return true;
        }catch(Exception e){
            if (tx != null && tx.getStatus().canRollback()) {
                tx.rollback();
            }
            System.out.println("ERROR al registrar socio " + e.getMessage());
            return false;
        }
    }
    
    public Socio buscarSocio(String dni){
        if (dni == null || dni.isBlank()) {
            System.out.println("El DNI esta vacio");
            return null;
        }
        
        try(Session s = HibernateUtil.getSessionFactory().openSession()){
            return s.createQuery("FROM Socio WHERE dni = :dni", Socio.class).setParameter("dni", dni.trim()).getSingleResultOrNull();
        }catch(Exception e){
            System.out.println("ERROR al buscar Socio " + e.getMessage());
            return null;
        }
    }
    
    public boolean modificarSocio(String dni, String nNombre, String nTelefono){
        if (dni == null || dni.isBlank()) {
            System.out.println("Dni esta vacio");
            return false;
        }        
        
        Transaction tx = null;
        try(Session s = HibernateUtil.getSessionFactory().openSession()){
            tx = s.beginTransaction();
            
            Socio actual = s.createQuery("FROM Socio WHERE dni = :dni", Socio.class).setParameter("dni", dni.trim()).getSingleResultOrNull();
            if (actual == null) {
                System.out.println("No existe el socio con el dni " + dni);
                tx.rollback();
                return false;
            }
         
            if (nNombre != null && !nNombre.isBlank()) {
                actual.setNombre(nNombre);
            }
            if (nTelefono != null && !nTelefono.isBlank()) {
                actual.setTelefono(nTelefono);
            }
            
            tx.commit();
            return true;
        }catch(Exception e){
            if (tx != null && tx.getStatus().canRollback()) {
                tx.rollback();
            }
            System.out.println("Error al modificar Socio " + e.getMessage());
            return false;
        }
    }
    
    public boolean eliminarSocio(Integer idSocio){
        if (idSocio == null) {
            System.out.println("El id es invalido");
            return false;
        }
        
        Transaction tx = null;
        try(Session s = HibernateUtil.getSessionFactory().openSession()){
            Long prestamosAsociados = s.createQuery("SELECT COUNT(e) FROM Prestamo e WHERE e.idSocio = :idSocio", Long.class).setParameter("idSocio", idSocio).getSingleResult();
            
            if (prestamosAsociados != null && prestamosAsociados > 0) {
                System.out.println("No se puede eliminar el socio porque tiene prestamos asociados!");
                return false;
            }
            
            tx = s.beginTransaction();
            Socio encontrado = s.find(Socio.class, idSocio);
            if (encontrado == null) {
                System.out.println("El Socio con id " + idSocio + " no exite!");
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
            System.out.println("ERROR al eliminar socio " + e.getMessage());
            return false;
        }
    }
    
    public boolean darBajaSocio(Integer idSocio) {
        if (idSocio == null) {
            System.out.println("El id es invalido");
            return false;
        }

        Transaction tx = null;
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            tx = s.beginTransaction();

            Socio encontrado = s.find(Socio.class, idSocio);
            if (encontrado == null) {
                System.out.println("El Socio con id " + idSocio + " no existe!");
                tx.rollback();
                return false;
            }

            encontrado.setActivo(false);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null && tx.getStatus().canRollback()) {
                tx.rollback();
            }
            System.out.println("ERROR al dar de baja al socio: " + e.getMessage());
            return false;
        }
    }
}
