package com.mycompany.restauranteapp.model;

import java.io.Serializable; 

public class Producto implements Serializable {
    private String nombre;
    private String descripcion;
    private double precio;
    private boolean disponible;
    private int id;
    private String rutaImagen;
    private Categoria categoria;
    
    //constructor por defecto
    public Producto(){
        
    }
    
    public Producto(String nombre, String descripcion, double precio, boolean disponible, int id, String rutaImagen){
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.disponible = disponible;
        this.id = id;
        this.rutaImagen = rutaImagen;
    }
    
    public Categoria getCategoria()
    {
        return categoria;
    }
    
    public String getNombre(){
        return nombre;
    }
    
    public String getDescripcion(){
        return descripcion;
    }
    
    public double getPrecio(){
        return precio;
    }
    
    public boolean isDisponible(){
        return disponible;
    }
    
    public int getId(){
        return id;
    }
    
    public String getRutaImagen(){
        return rutaImagen;
    }
    
    public void setNombre(String nombre){
        this.nombre = nombre;
    }
    
    public void setPrecio(double precio){
        if(precio > 0){
            this.precio = precio;
        }
    }
    
    public void setDescripcion(String descripcion){
        this.descripcion = descripcion;
    }
    
    public void setCategoria(Categoria categoria)
    {
        if(categoria == null)
        {
            throw new IllegalArgumentException("La categoria no puede ser nula");
        }

        this.categoria = categoria;
    }
    
    public void marcarDisponible(){
        disponible = true;
    }
    
    public void marcarNoDisponible(){
        disponible = false;
    }
    
    public void modificarPrecio(double nuevoPrecio){
        if(nuevoPrecio > 0){
            precio = nuevoPrecio;
        }
    }
    
    public void modificarDescripcion(String nuevaDescripcion){
        descripcion = nuevaDescripcion;
    }
    
    public void setRutaImagen(String rutaImagen) {
        this.rutaImagen = rutaImagen;
    }
    
    @Override
    public String toString(){
        return "Producto: "+ nombre + "\nId: "+ id + "\nDescripcion: " + descripcion + "\nPrecio: " + precio + "\nDisponible: " + disponible;
    }
}