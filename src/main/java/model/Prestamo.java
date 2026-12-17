/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

/**
 *
 * @author rojas
 */
@Entity
@Table(name = "prestamo")
public class Prestamo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_prestamo", nullable = false)
    private int idPrestamo;
    
    @Column(name = "id_socio", nullable = false)
    private int idSocio;
    
    @Column(name = "ISBN", length = 20, nullable = false)
    private String ISBN;
    
    @Column(name = "nro_ejemplar", nullable = false)
    private int nroEjemplar;
    
    @Column(name = "fecha_prestamo", nullable = false)
    private LocalDate fechaPrestamo;
    
    @Column(name = "fecha_devolucion_prevista", nullable = false)
    private LocalDate fechaDevolucionPrevista;
    
    @Column(name = "fecha_devolucion_real", nullable = true)
    private LocalDate fechaDevolucionReal;
    
    public Prestamo(){}
    
    public Prestamo(int idS, String isbn, int nroEj, LocalDate fechaP, LocalDate fechaDp, LocalDate fechaDevReal){        
        this.idSocio = idS;
        this.ISBN = isbn;
        this.nroEjemplar = nroEj;
        this.fechaPrestamo = fechaP;
        this.fechaDevolucionPrevista = fechaDp;
        this.fechaDevolucionReal = fechaDevReal;
    }
    
    public Prestamo(int idS, String isbn, int nroEj, LocalDate fechaP, LocalDate fechaDp){        
        this.idSocio = idS;
        this.ISBN = isbn;
        this.nroEjemplar = nroEj;
        this.fechaPrestamo = fechaP;
        this.fechaDevolucionPrevista = fechaDp;
        this.fechaDevolucionReal = null;
    }
    
    public int getIdPrestamo(){return this.idPrestamo;}
    public int getIdSocio(){return this.idSocio;}
    public String getIsbn(){return this.ISBN;}
    public int getNroEjemplar(){return this.nroEjemplar;}
    public LocalDate getFechaPrestamo(){return this.fechaPrestamo;}
    public LocalDate getFechaDevolucionPrevista(){return this.fechaDevolucionPrevista;}
    public LocalDate getFechaDevolucionReal(){return this.fechaDevolucionReal;}
    
    public void setIdPrestamo(int nIdP){this.idPrestamo = nIdP;}
    public void setIdSocio(int nIdS){this.idSocio = nIdS;}
    public void setIsbn(String nIsbn){this.ISBN = nIsbn;}
    public void setNroEjemplar(int nNroEjemplar){this.nroEjemplar = nNroEjemplar;}
    public void setFechaPrestamo(LocalDate nFechaPrestamo){this.fechaPrestamo = nFechaPrestamo;}
    public void setFechaDevPrevista(LocalDate nFechaPrevista){this.fechaDevolucionPrevista = nFechaPrevista;}
    public void setFechaDevReal(LocalDate nFechaReal){this.fechaDevolucionReal = nFechaReal;}
    
    @Override
    public String toString(){
        return "Prestamo\nId Prestamo: " + this.idPrestamo + " |Id Socio: " + this.idSocio 
                + " |ISBN: " + this.ISBN + " |Nro Ejemplar: " + this.nroEjemplar
                + " |Fecha Prestamo: " + this.fechaPrestamo + " |Devolucion prevista: "
                + this.fechaDevolucionPrevista + " |Devolucion Real: " + this.fechaDevolucionReal;
    }
    
}
