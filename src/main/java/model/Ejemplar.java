/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

/**
 *
 * @author rojas
 */
@Entity
@Table(name = "ejemplar")
@IdClass(EjemplarId.class)
public class Ejemplar {
    @Id
    @Column(name = "ISBN", length = 20, nullable = false)
    private String ISBN;
    
    @Id
    @Column(name = "nro_ejemplar", nullable = false)
    private Integer nroEjemplar;
    
    @Column(name = "estado", length = 20, nullable = false)
    private String estado;
    
    public Ejemplar(){}
    
    public Ejemplar(String isbn, Integer nroEjemplar){
        this.ISBN = isbn;
        this.nroEjemplar = nroEjemplar;
        this.estado = Estado.DISPONIBLE.getDescripcion();
    }
    
    public String getIsbn(){return this.ISBN;}
    public Integer getNroEjemplar(){return this.nroEjemplar;}
    public String getEstado(){return this.estado;}
    
    public void setIsbn(String nIsbn){this.ISBN = nIsbn;}
    public void setNroEjemplar(Integer nNroEjemplar){this.nroEjemplar = nNroEjemplar;}
    public void setEstado(String nEstado){this.estado = nEstado;}
    
    @Override
    public String toString(){
        return "Ejemplar\nISBN: " + this.ISBN + " |Numero Ejemplar: " + this.nroEjemplar
                + " |Estado: " + this.estado;
    }
}
