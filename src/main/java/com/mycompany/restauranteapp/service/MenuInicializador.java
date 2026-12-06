/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.restauranteapp.service;

/**
 *
 * @author roita
 */

import com.mycompany.restauranteapp.model.Menu;
import com.mycompany.restauranteapp.model.Categoria;
import com.mycompany.restauranteapp.model.Producto;

public class MenuInicializador {
    
    public static Menu crearMenu() {

        Menu menu = new Menu();

        // CATEGORIA: HAMBURGUESAS
        Categoria hamburguesas = new Categoria(
            "Hamburguesas",
            "Deliciosas hamburguesas preparadas al momento.",
            ""
        );

        hamburguesas.agregarProducto(new Producto(
            "Hamburguesa clásica",
            "Carne de res, queso, lechuga, tomate y salsa de la casa.",
            18000, true, 1, ""
        ));

        hamburguesas.agregarProducto(new Producto(
            "Hamburguesa especial",
            "Doble carne, doble queso, tocineta y salsa especial.",
            25000, true, 2, ""
        ));

        hamburguesas.agregarProducto(new Producto(
            "Hamburguesa BBQ",
            "Carne de res, queso, cebolla caramelizada y salsa BBQ.",
            22000, true, 3, ""
        ));

        // CATEGORIA: PIZZAS
        Categoria pizzas = new Categoria(
            "Pizzas",
            "Pizzas con ingredientes frescos.",
            ""
        );

        pizzas.agregarProducto(new Producto(
            "Pizza hawaiana",
            "Jamón, piña, queso mozzarella y salsa de tomate.",
            30000, true, 4, ""
        ));

        pizzas.agregarProducto(new Producto(
            "Pizza de pollo",
            "Pollo, champiñones, queso mozzarella y salsa de tomate.",
            32000, true, 5, ""
        ));

        // CATEGORIA: ACOMPAÑAMIENTOS
        Categoria acompanamientos = new Categoria(
            "Acompañamientos",
            "Complementos para disfrutar tu pedido.",
            ""
        );

        acompanamientos.agregarProducto(new Producto(
            "Papas fritas",
            "Crujientes papas fritas con un toque de sal.",
            8000, true, 6, ""
        ));

        acompanamientos.agregarProducto(new Producto(
            "Nuggets de pollo",
            "Porción de nuggets de pollo acompañados de salsa.",
            12000, true, 7, ""
        ));

        // CATEGORIA: BEBIDAS
        Categoria bebidas = new Categoria(
            "Bebidas",
            "Refresca tu momento.",
            ""
        );

        bebidas.agregarProducto(new Producto(
            "Gaseosa personal",
            "Gaseosa fría de 400 ml.",
            5000, true, 8, ""
        ));

        bebidas.agregarProducto(new Producto(
            "Limonada natural",
            "Limonada preparada con limón natural.",
            7000, true, 9, ""
        ));

        // AGREGAR CATEGORIAS AL MENU
        menu.agregarCategoria(hamburguesas);
        menu.agregarCategoria(pizzas);
        menu.agregarCategoria(acompanamientos);
        menu.agregarCategoria(bebidas);

        return menu;
    }
}
