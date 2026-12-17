/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
/**
 *
 * @author rojas
 */
@Entity
@Table(name = "libro")
public class Libro {
    @Id
    @Column(name = "ISBN", length = 20, nullable = false)
    private String ISBN;
    
    @Column(name = "titulo", length = 150, nullable = false)
    private String titulo;
    
    @Column(name = "autor", length = 100, nullable = false)
    private String autor;
    
    @Column(name = "editorial", length = 100, nullable = true)
    private String editorial;
    
    @Column(name = "anio_publicacion", nullable = true)
    private Integer anioPublicacion;
    
    public Libro(){}
    
    public Libro(String isbn, String titulo, String autor, String editorial, Integer anioPub){
        this.ISBN = isbn;
        this.titulo = titulo;
        this.autor = autor;
        this.editorial = editorial;
        this.anioPublicacion = anioPub;
    }
    
        
    public String getIsbn(){return this.ISBN;}
    public String getTitulo(){return this.titulo;}
    public String getAutor(){return this.autor;}
    public String getEditorial(){return this.editorial;}
    public Integer getAnioPub(){return this.anioPublicacion;}
    
    public void setIsbn(String nIsbn){this.ISBN = nIsbn;}
    public void setTitulo(String nTitulo){this.titulo = nTitulo;}
    public void setAutor(String nAutor){this.autor = nAutor;}
    public void setEditorial(String nEditorial){this.editorial = nEditorial;}
    public void setAnioPub(Integer nAnioPub){this.anioPublicacion = nAnioPub;}
    
    @Override
    public String toString(){
        return "Libro:\nISBN: " + this.ISBN + " |Titulo: " + this.titulo + " |Autor: " 
                + this.autor + " |Editorial: " + this.editorial + " |Año de publicacion: "
                + this.anioPublicacion;
    }
}
