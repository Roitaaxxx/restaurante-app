/**
 *
 * @author johan
 */
package com.mycompany.restauranteapp.view.administrador;

import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.Localidad;
import com.mycompany.restauranteapp.model.Restaurante;
import java.util.ArrayList;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class PanelAdministradorView extends BorderPane {

    private BorderPane contenido;
    private Button botonActivo;
    private Runnable accionCerrarSesion;
    private ArrayList<Localidad> localidades;
    private Restaurante restaurante;
    private ArchivoPersistencia persistencia;

    public PanelAdministradorView(Restaurante restaurante,ArchivoPersistencia persistencia, Runnable accionCerrarSesion) {

        this.restaurante = restaurante;
        this.persistencia = persistencia;
        this.accionCerrarSesion = accionCerrarSesion;
        this.localidades = new ArrayList<>();
        getStyleClass().add("admin-root");

        construirMenuLateral();
        construirContenido();
        mostrarInicio();
    }
    
    public ArrayList<Localidad> getLocalidades() {

        if (localidades == null) {
            localidades = new ArrayList<>();
        }

        return localidades;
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

        Button btnInicio = agregarBoton(menu, "Inicio", this::mostrarInicio);
        agregarBoton(menu, "Productos", this::mostrarProductos);
        agregarBoton(menu, "Categorías", this::mostrarCategorias);
        agregarBoton(menu, "Localidades", this::mostrarLocalidades);
        agregarBoton(menu, "Descuentos", this::mostrarDescuentos);
        agregarBoton(menu, "Mesas", this::mostrarMesas);
        agregarBoton(menu, "Meseros", this::mostrarMeseros);
        agregarBoton(menu, "Clientes", this::mostrarClientes);
        agregarBoton(menu, "Pedidos", this::mostrarPedidos);
        agregarBoton(menu, "Reservas", this::mostrarReservas);
        agregarBoton(menu, "Facturas", this::mostrarFacturas);

        botonActivo = btnInicio;
        botonActivo.getStyleClass().add("admin-menu-activo");

        VBox espacio = new VBox();
        espacio.setMinHeight(10);
        VBox.setVgrow(espacio, Priority.ALWAYS);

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

    private Button agregarBoton(VBox menu, String texto, Runnable accion) {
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
        return boton;
    }

    private void construirContenido() {
        contenido = new BorderPane();
        contenido.getStyleClass().add("admin-contenido");
        setCenter(contenido);
    }

    private void mostrarInicio() {
        contenido.setCenter(new InicioAdministradorView(restaurante));
    }

    private void mostrarProductos() {
        contenido.setCenter(new ProductosView(restaurante, persistencia));
    }

    private void mostrarCategorias() {
        contenido.setCenter(new CategoriasView(restaurante, persistencia));
    }

    private void mostrarLocalidades() {

        contenido.setCenter(
            new LocalidadesView(restaurante, persistencia)
        );
    }

    private void mostrarDescuentos() {
        contenido.setCenter(new DescuentosView(restaurante, persistencia));
    }

    private void mostrarMesas() {
        contenido.setCenter(new MesasView(restaurante, persistencia));
    }

    private void mostrarMeseros() {
        contenido.setCenter(new MeserosView(restaurante, persistencia));
    }

    private void mostrarClientes() {
        contenido.setCenter(new ClientesView(restaurante, persistencia));
    }

    private void mostrarPedidos() {
        contenido.setCenter(new PedidosAdminView(restaurante, persistencia));
    }

    private void mostrarReservas() {
        contenido.setCenter(new ReservasView(restaurante, persistencia));
    }

    private void mostrarFacturas() {
        contenido.setCenter(new FacturasView(restaurante));
    }
}