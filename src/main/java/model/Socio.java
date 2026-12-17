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
@Table(name = "socio")
public class Socio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_socio", nullable = false)
    private Integer idSocio;
    
    @Column(name = "nombre", length = 100, nullable = false)
    private String nombre;
    
    @Column(name = "DNI", length = 15, nullable = false, unique = true)
    private String dni;
    
    @Column(name = "telefono", length = 20, nullable = true)
    private String telefono;
    
    @Column(name = "fecha_alta", nullable = false)
    private LocalDate fechaAlta;
    
    @Column(name = "activo", nullable = true)
    private Boolean activo;
    
    public Socio(){}
    
    public Socio(String nombre, String dni, String telefono, LocalDate fechaAlta){        
        this.nombre = nombre;
        this.dni = dni;
        this.telefono = telefono;
        this.fechaAlta = fechaAlta;
        this.activo = true;
    }
    
    public Integer getId(){return this.idSocio;}
    public String getNombre(){return this.nombre;}
    public String getDni(){return this.dni;}
    public String getTelefono(){return this.telefono;}
    public LocalDate getFechaAlta(){return this.fechaAlta;}
    public Boolean getActivo(){return Boolean.TRUE.equals(this.activo);}
    
    public void setId(Integer nId){this.idSocio = nId;}
    public void setNombre(String nNombre){this.nombre = nNombre;}
    public void setDni(String nDni){this.dni = nDni;}
    public void setTelefono(String nTelefono){this.telefono = nTelefono;}
    public void setFechaAlta(LocalDate nFecha){this.fechaAlta = nFecha;}
    public void setActivo(boolean nActivo){this.activo = nActivo;}
    
    @Override
    public String toString(){
        String telMostrar = (this.telefono == null || this.telefono.isBlank()) ? "No registrado" : this.telefono;
        return "Socio\nID: " + this.idSocio 
                + " |Nombre: " + this.nombre 
                + " |Dni: " + this.dni 
                + " |Telefono: " + telMostrar 
                + " |Fecha de alta: " + this.fechaAlta
                + " |Activo: " + this.activo;
    }
    
}
