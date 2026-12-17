/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package model;

/**
 *
 * @author rojas
 */
public enum Estado {
    DISPONIBLE("Disponible"),
    PRESTADO("Prestado");
    
    private final String descripcion;
    
    private Estado(String descripcion){
        this.descripcion = descripcion;
    }
    
    public String getDescripcion(){return descripcion;}
    
    @Override
    public String toString(){return descripcion;}
    
}
