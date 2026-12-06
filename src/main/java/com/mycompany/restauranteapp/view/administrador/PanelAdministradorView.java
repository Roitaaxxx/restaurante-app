
package com.mycompany.restauranteapp.view.administrador;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import com.mycompany.restauranteapp.model.Localidad;

public class PanelAdministradorView extends BorderPane {

    private BorderPane contenido;
    private Button botonActivo;
    private Runnable accionCerrarSesion;
    private ArrayList<Localidad> localidades = new ArrayList<>();

    public PanelAdministradorView(Runnable accionCerrarSesion) {

        this.accionCerrarSesion = accionCerrarSesion;

        getStyleClass().add("admin-root");

        construirMenuLateral();
        construirContenido();

        mostrarInicio();
    }

    private void construirMenuLateral() {

        VBox menu = new VBox(8);
        menu.setPadding(new Insets(25, 15, 20, 15));
        menu.setPrefWidth(235);
        menu.getStyleClass().add("admin-sidebar");

        Label logo = new Label("ANTOJADOS");
        logo.getStyleClass().add("admin-logo");

        Label eslogan = new Label("ALGO MÁS QUE UN ANTOJO");
        eslogan.getStyleClass().add("admin-eslogan");

        VBox marca = new VBox(3, logo, eslogan);
        marca.setPadding(new Insets(0, 0, 25, 5));

        Label tituloMenu = new Label("ADMINISTRACIÓN");
        tituloMenu.getStyleClass().add("admin-titulo-menu");

        menu.getChildren().addAll(marca, tituloMenu);

        agregarBoton(menu, "Inicio", this::mostrarInicio);
        agregarBoton(menu, "Productos", () -> mostrarPagina("Productos"));
        agregarBoton(menu, "Categorías", () -> mostrarPagina("Categorías"));
        agregarBoton(menu, "Localidades", () -> mostrarLocalidades());
        agregarBoton(menu, "Descuentos", () -> mostrarPagina("Descuentos"));
        agregarBoton(menu, "Mesas", () -> mostrarPagina("Mesas"));
        agregarBoton(menu, "Meseros", () -> mostrarPagina("Meseros"));
        agregarBoton(menu, "Clientes", () -> mostrarPagina("Clientes"));
        agregarBoton(menu, "Pedidos", () -> mostrarPagina("Pedidos"));
        agregarBoton(menu, "Reservas", () -> mostrarPagina("Reservas"));
        agregarBoton(menu, "Facturas", () -> mostrarPagina("Facturas"));

        VBox espacio = new VBox();
        espacio.setMinHeight(10);
        VBox.setVgrow(espacio, javafx.scene.layout.Priority.ALWAYS);

        Button cerrarSesion = new Button("Cerrar sesión");
        cerrarSesion.getStyleClass().add("admin-boton-cerrar");
        cerrarSesion.setMaxWidth(Double.MAX_VALUE);

        cerrarSesion.setOnAction(e -> {
            if (this.accionCerrarSesion != null) {
                this.accionCerrarSesion.run();
            }
        });

        menu.getChildren().addAll(espacio, cerrarSesion);

        setLeft(menu);
    }

    private void agregarBoton(VBox menu, String texto, Runnable accion) {

        Button boton = new Button(texto);

        boton.getStyleClass().add("admin-menu-boton");
        boton.setMaxWidth(Double.MAX_VALUE);

        boton.setOnAction(e -> {
            if (botonActivo != null) {
                botonActivo.getStyleClass().remove("admin-menu-activo");
            }

            botonActivo = boton;

            if (!botonActivo.getStyleClass().contains("admin-menu-activo")) {
                botonActivo.getStyleClass().add("admin-menu-activo");
            }

            accion.run();
        });

        menu.getChildren().add(boton);
    }

    private void construirContenido() {

        contenido = new BorderPane();
        contenido.getStyleClass().add("admin-contenido");

        setCenter(contenido);
    }

    private void mostrarInicio() {

        Label bienvenida = new Label("BIENVENIDO, ADMINISTRADOR");
        bienvenida.getStyleClass().add("admin-bienvenida");

        Label titulo = new Label("Panel de administración");
        titulo.getStyleClass().add("admin-titulo-principal");

        Label descripcion = new Label(
                "Gestiona tu restaurante desde un solo lugar."
        );
        descripcion.getStyleClass().add("admin-descripcion");

        VBox pagina = new VBox(12);
        pagina.setPadding(new Insets(40));
        pagina.getChildren().addAll(bienvenida, titulo, descripcion);

        contenido.setCenter(pagina);
    }

    private void mostrarPagina(String nombre) {

        Label titulo = new Label(nombre);
        titulo.getStyleClass().add("admin-titulo-principal");

        Label descripcion = new Label(
                "Aquí podrás gestionar la sección de " + nombre.toLowerCase() + "."
        );
        descripcion.getStyleClass().add("admin-descripcion");

        VBox pagina = new VBox(12);
        pagina.setPadding(new Insets(40));
        pagina.getChildren().addAll(titulo, descripcion);

        contenido.setCenter(pagina);
    }
    
    private void mostrarLocalidades() {
        LocalidadesView vista = new LocalidadesView(localidades);
        contenido.setCenter(vista);
    }
}
