/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;
import java.io.Serializable;
import java.util.Objects;
/**
 *
 * @author rojas
 */
public class EjemplarId implements Serializable{
    private String ISBN;
    private Integer nroEjemplar;

    public EjemplarId() {
    }

    public EjemplarId(String ISBN, Integer nroEjemplar) {
        this.ISBN = ISBN;
        this.nroEjemplar = nroEjemplar;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EjemplarId that)) return false;
        return Objects.equals(ISBN, that.ISBN) && Objects.equals(nroEjemplar, that.nroEjemplar);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ISBN, nroEjemplar);
    }
    
}
