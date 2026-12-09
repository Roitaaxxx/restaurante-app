/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author roita
 */

package com.mycompany.restauranteapp.service;

import com.mycompany.restauranteapp.model.Categoria;
import com.mycompany.restauranteapp.model.Menu;
import com.mycompany.restauranteapp.model.Producto;

public class MenuInicializador {

    public static Menu crearMenu() {

        Menu menu = new Menu();

        // ==========================================
        // CATEGORIA 1: HAMBURGUESAS ARTESANALES
        // ==========================================
        Categoria hamburguesas = new Categoria(
            "Hamburguesas Artesanales",
            "Carne 100 % res a la parrilla en pan brioche sellado con mantequilla.",
            "/com/mycompany/restauranteapp/images/categorias/hamburguesas.jpg"
        );

        hamburguesas.agregarProducto(new Producto(
            "Antojados Clásica",
            "150 g de res a la parrilla, queso cheddar, tocineta ahumada, lechuga, tomate y salsa de la casa.",
            22000, true, 1,
            "/com/mycompany/restauranteapp/images/productos/hamburguesas/clasica.jpg"
        ));

        hamburguesas.agregarProducto(new Producto(
            "Doble Smash Trufada",
            "Doble carne smash, doble queso americano, cebolla caramelizada y mayonesa de trufa.",
            28500, true, 2,
            "/com/mycompany/restauranteapp/images/productos/hamburguesas/doble-smash.jpg"
        ));

        hamburguesas.agregarProducto(new Producto(
            "Crispy Chicken BBQ",
            "Pechuga apanada crujiente, ensalada coleslaw, pepinillos y salsa BBQ artesanal.",
            23500, true, 3,
            "/com/mycompany/restauranteapp/images/productos/hamburguesas/pollo-bbq.jpg"
        ));

        // ==========================================
        // CATEGORIA 2: PIZZAS A LA PIEDRA
        // ==========================================
        Categoria pizzas = new Categoria(
            "Pizzas a la Piedra",
            "Masa madre crocante horneada a la piedra con queso mozzarella fundido.",
            "/com/mycompany/restauranteapp/images/categorias/pizzas.jpg"
        );

        pizzas.agregarProducto(new Producto(
            "Pepperoni Supremo",
            "Salsa napolitana casera, doble mozzarella, pepperoni madurado y albahaca fresca (8 porciones).",
            34000, true, 4,
            "/com/mycompany/restauranteapp/images/productos/pizzas/pepperoni.jpg"
        ));

        pizzas.agregarProducto(new Producto(
            "Antojados Especial",
            "Carne desmechada, maíz tierno, tocineta ahumada, pimentón asado y queso mozzarella.",
            38000, true, 5,
            "/com/mycompany/restauranteapp/images/productos/pizzas/especial.jpg"
        ));

        pizzas.agregarProducto(new Producto(
            "Margarita Artesanal",
            "Tomate fresco en rodajas, queso mozzarella, hojas de albahaca y aceite de oliva.",
            30000, true, 6,
            "/com/mycompany/restauranteapp/images/productos/pizzas/margarita.jpg"
        ));

        // ==========================================
        // CATEGORIA 3: PERROS CALIENTES
        // ==========================================
        Categoria perros = new Categoria(
            "Perros Calientes",
            "Salchicha americana premium con toppings artesanales en pan brioche suave.",
            "/com/mycompany/restauranteapp/images/categorias/perros.jpg"
        );

        perros.agregarProducto(new Producto(
            "Perro Antojados XL",
            "Salchicha suiza de 22 cm, queso fundido, tocineta picada, ripio de papa y salsa tártara.",
            18500, true, 7,
            "/com/mycompany/restauranteapp/images/productos/perros/perro-xl.jpg"
        ));

        perros.agregarProducto(new Producto(
            "Choriperro Criollo",
            "Chorizo santarrosano a la parrilla, chimichurri de la casa y queso costeño rallado.",
            19500, true, 8,
            "/com/mycompany/restauranteapp/images/productos/perros/choriperro.jpg"
        ));

        // ==========================================
        // CATEGORIA 4: ENTRADAS Y PARA PICAR
        // ==========================================
        Categoria entradas = new Categoria(
            "Entradas y Para Picar",
            "Porciones generosas ideales para compartir antes del plato fuerte.",
            "/com/mycompany/restauranteapp/images/categorias/entradas.jpg"
        );

        entradas.agregarProducto(new Producto(
            "Salchipapa Antojados",
            "Papa francesa crujiente, salchicha ranchera, pollo desmechado, tocineta y mozzarella gratinada.",
            24000, true, 9,
            "/com/mycompany/restauranteapp/images/productos/entradas/salchipapa.jpg"
        ));

        entradas.agregarProducto(new Producto(
            "Aros de Cebolla Crispy",
            "10 aros de cebolla apanados acompañados de salsa miel mostaza artesanal.",
            14000, true, 10,
            "/com/mycompany/restauranteapp/images/productos/entradas/aros-cebolla.jpg"
        ));

        // ==========================================
        // CATEGORIA 5: BEBIDAS Y MALTEADAS
        // ==========================================
        Categoria bebidas = new Categoria(
            "Bebidas y Malteadas",
            "Limonadas naturales, sodas saborizadas y malteadas cremosas.",
            "/com/mycompany/restauranteapp/images/categorias/bebidas.jpg"
        );

        bebidas.agregarProducto(new Producto(
            "Limonada de Coco",
            "Limonada natural cremosa preparada con leche de coco fresca (16 oz).",
            9500, true, 11,
            "/com/mycompany/restauranteapp/images/productos/bebidas/limonada-coco.jpg"
        ));

        bebidas.agregarProducto(new Producto(
            "Soda de Frutos Rojos",
            "Soda artesanal con reducción de fresas, moras y hojas de hierbabuena.",
            9000, true, 12,
            "/com/mycompany/restauranteapp/images/productos/bebidas/soda-rojos.jpg"
        ));

        bebidas.agregarProducto(new Producto(
            "Malteada de Oreo",
            "Helado de vainilla batido con galleta Oreo, crema chantilly y sirope de chocolate.",
            13500, true, 13,
            "/com/mycompany/restauranteapp/images/productos/bebidas/malteada-oreo.jpg"
        ));

        // AGREGAR CATEGORIAS AL MENU
        menu.agregarCategoria(hamburguesas);
        menu.agregarCategoria(pizzas);
        menu.agregarCategoria(perros);
        menu.agregarCategoria(entradas);
        menu.agregarCategoria(bebidas);

        return menu;
    }
}