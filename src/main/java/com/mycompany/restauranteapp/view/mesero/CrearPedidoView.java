package com.mycompany.restauranteapp.view.mesero;

import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.Categoria;
import com.mycompany.restauranteapp.model.DetallePedido;
import com.mycompany.restauranteapp.model.EstadoPedido;
import com.mycompany.restauranteapp.model.Mesa;
import com.mycompany.restauranteapp.model.Pedido;
import com.mycompany.restauranteapp.model.PedidoMesa;
import com.mycompany.restauranteapp.model.Producto;
import com.mycompany.restauranteapp.model.Restaurante;
import java.util.ArrayList;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

/**
 * Vista operativa del mesero para abrir comandas nuevas o editar cuentas activas por mesa.
 *
 * <p>Intención: Permitir seleccionar una {@code Mesa} (o recibirla preseleccionada desde el mapa
 * del salón), filtrar el catálogo de productos disponibles por categoría y administrar un carrito
 * editable en memoria ({@code itemsCarrito}). Al guardar, si la mesa ya posee un {@code PedidoMesa}
 * abierto actualiza sus líneas; de lo contrario crea uno nuevo, marca la mesa como ocupada y
 * persiste los cambios.</p>
 */
public class CrearPedidoView extends VBox {

    private final Restaurante restaurante;
    private final ArchivoPersistencia persistencia;

    private ComboBox<Mesa> comboMesas;
    private ComboBox<String> comboCategorias;
    private TableView<Producto> tablaProductos;
    private TableView<DetallePedido> tablaCarrito;
    private final ObservableList<DetallePedido> itemsCarrito = FXCollections.observableArrayList();
    private Label lblEstadoMesa;
    private Label lblSubtotalParcial;

    public CrearPedidoView(Restaurante restaurante, ArchivoPersistencia persistencia, Mesa mesaPreseleccionada) {
        this.restaurante = restaurante;
        this.persistencia = persistencia;

        setSpacing(16);
        setPadding(new Insets(18, 26, 26, 26));
        setStyle("-fx-background-color: #FAF6F0;");

        Label titulo = new Label("Pedido por Mesa");
        titulo.getStyleClass().add("admin-titulo-principal");

        Label descripcion = new Label("Elige una mesa para abrir su pedido o agregar más productos a su cuenta actual.");
        descripcion.getStyleClass().add("admin-descripcion");

        HBox barraFiltros = new HBox(14);
        barraFiltros.setAlignment(Pos.CENTER_LEFT);
        barraFiltros.getStyleClass().add("admin-tarjeta");
        barraFiltros.setPadding(new Insets(12, 16, 12, 16));

        Label lblMesa = new Label("Mesa:");
        lblMesa.getStyleClass().add("form-label");

        comboMesas = new ComboBox<>();
        comboMesas.setPrefWidth(220);
        comboMesas.setPromptText("Selecciona una mesa");
        comboMesas.setConverter(new StringConverter<Mesa>() {
            @Override
            public String toString(Mesa m) {
                if (m == null) return "";
                return "Mesa #" + m.getCodigo() + " (" + m.getEstado() + ")";
            }

            @Override
            public Mesa fromString(String s) {
                return null;
            }
        });
        if (restaurante != null && restaurante.getMesas() != null) {
            comboMesas.getItems().setAll(restaurante.getMesas());
        }
        comboMesas.setOnAction(e -> cargarPedidoDeMesaSeleccionada());

        Label lblCat = new Label("Categoría:");
        lblCat.getStyleClass().add("form-label");

        comboCategorias = new ComboBox<>();
        comboCategorias.setPrefWidth(190);
        comboCategorias.getItems().add("Todas");
        if (restaurante != null && restaurante.getMenu() != null) {
            for (Categoria c : restaurante.getMenu().consultarCategorias()) {
                comboCategorias.getItems().add(c.getNombre());
            }
        }
        comboCategorias.getSelectionModel().selectFirst();
        comboCategorias.setOnAction(e -> cargarProductos());

        lblEstadoMesa = new Label("");
        lblEstadoMesa.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #651A19;");

        barraFiltros.getChildren().addAll(lblMesa, comboMesas, lblCat, comboCategorias, lblEstadoMesa);

        HBox contenido = new HBox(18);
        VBox.setVgrow(contenido, Priority.ALWAYS);

        VBox colIzquierda = new VBox(10);
        colIzquierda.getStyleClass().add("admin-tarjeta");
        colIzquierda.setPadding(new Insets(16));
        HBox.setHgrow(colIzquierda, Priority.ALWAYS);

        Label lblCatalogo = new Label("Menú Disponible");
        lblCatalogo.getStyleClass().add("admin-subtitulo");

        tablaProductos = new TableView<>();
        tablaProductos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tablaProductos.setPrefHeight(320);
        VBox.setVgrow(tablaProductos, Priority.ALWAYS);

        TableColumn<Producto, String> colNombre = new TableColumn<>("Producto");
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));

        TableColumn<Producto, String> colPrecio = new TableColumn<>("Precio");
        colPrecio.setCellValueFactory(c -> new SimpleStringProperty(String.format("$%,.0f", c.getValue().getPrecio())));

        tablaProductos.getColumns().addAll(colNombre, colPrecio);

        Button btnAgregar = new Button("+ Agregar a la mesa");
        btnAgregar.getStyleClass().add("admin-boton-principal");
        btnAgregar.setMaxWidth(Double.MAX_VALUE);
        btnAgregar.setOnAction(e -> agregarProductoSeleccionado());

        colIzquierda.getChildren().addAll(lblCatalogo, tablaProductos, btnAgregar);

        VBox colDerecha = new VBox(10);
        colDerecha.getStyleClass().add("admin-tarjeta");
        colDerecha.setPadding(new Insets(16));
        colDerecha.setPrefWidth(390);
        colDerecha.setMinWidth(350);

        Label lblCarrito = new Label("Cuenta Actual de la Mesa");
        lblCarrito.getStyleClass().add("admin-subtitulo");

        tablaCarrito = new TableView<>(itemsCarrito);
        tablaCarrito.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tablaCarrito.setPrefHeight(240);
        VBox.setVgrow(tablaCarrito, Priority.ALWAYS);

        TableColumn<DetallePedido, String> colItem = new TableColumn<>("Producto");
        colItem.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getProducto().getNombre()));

        TableColumn<DetallePedido, String> colCant = new TableColumn<>("Cant.");
        colCant.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getCantidad())));

        TableColumn<DetallePedido, String> colSub = new TableColumn<>("Subtotal");
        colSub.setCellValueFactory(c -> new SimpleStringProperty(String.format("$%,.0f", c.getValue().calcularSubtotal())));

        tablaCarrito.getColumns().addAll(colItem, colCant, colSub);

        HBox controlesCantidad = new HBox(8);
        controlesCantidad.setAlignment(Pos.CENTER);

        Button btnMas = new Button("+1");
        btnMas.getStyleClass().add("admin-boton-secundario");
        btnMas.setOnAction(e -> cambiarCantidad(1));

        Button btnMenos = new Button("-1");
        btnMenos.getStyleClass().add("admin-boton-secundario");
        btnMenos.setOnAction(e -> cambiarCantidad(-1));

        Button btnQuitar = new Button("Quitar");
        btnQuitar.getStyleClass().add("admin-boton-cerrar");
        btnQuitar.setOnAction(e -> quitarItem());

        controlesCantidad.getChildren().addAll(btnMas, btnMenos, btnQuitar);

        lblSubtotalParcial = new Label("Subtotal actual: $0");
        lblSubtotalParcial.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #651A19;");

        Button btnConfirmar = new Button("Guardar Pedido de la Mesa");
        btnConfirmar.getStyleClass().add("admin-boton-principal");
        btnConfirmar.setMaxWidth(Double.MAX_VALUE);
        btnConfirmar.setOnAction(e -> guardarPedidoMesa());

        colDerecha.getChildren().addAll(lblCarrito, tablaCarrito, controlesCantidad, lblSubtotalParcial, btnConfirmar);

        contenido.getChildren().addAll(colIzquierda, colDerecha);
        getChildren().addAll(titulo, descripcion, barraFiltros, contenido);

        cargarProductos();

        if (mesaPreseleccionada != null) {
            comboMesas.setValue(mesaPreseleccionada);
            cargarPedidoDeMesaSeleccionada();
        }
    }

    public CrearPedidoView(Restaurante restaurante, ArchivoPersistencia persistencia) {
        this(restaurante, persistencia, null);
    }

    /**
     * Busca en el historial del restaurante un {@code PedidoMesa} no cerrado asociado a la mesa indicada.
     */
    private PedidoMesa buscarPedidoAbiertoDeMesa(Mesa mesa) {
        if (mesa == null || restaurante == null || restaurante.getPedidos() == null) return null;
        for (Pedido p : restaurante.getPedidos()) {
            if (p instanceof PedidoMesa) {
                PedidoMesa pm = (PedidoMesa) p;
                if (pm.getMesa() != null
                        && pm.getMesa().getCodigo() == mesa.getCodigo()
                        && pm.getEstado() != EstadoPedido.CERRADO) {
                    return pm;
                }
            }
        }
        return null;
    }

    /**
     * Sincroniza la tabla del carrito clonando las líneas de consumo si la mesa seleccionada
     * ya tiene una cuenta abierta, o inicializando una orden vacía si está libre.
     */
    private void cargarPedidoDeMesaSeleccionada() {
        itemsCarrito.clear();
        Mesa mesa = comboMesas.getValue();
        if (mesa == null) {
            lblEstadoMesa.setText("");
            actualizarSubtotal();
            return;
        }

        PedidoMesa abierto = buscarPedidoAbiertoDeMesa(mesa);
        if (abierto != null) {
            lblEstadoMesa.setText("• Cuenta #" + abierto.getCodigo() + " activa (editando orden existente)");
            for (DetallePedido d : abierto.getDetalles()) {
                itemsCarrito.add(new DetallePedido(d.getProducto(), d.getCantidad(), d.getPrecioUnitario()));
            }
        } else {
            lblEstadoMesa.setText("• Mesa libre (se abrirá cuenta nueva al guardar)");
        }
        actualizarSubtotal();
    }

    private void cargarProductos() {
        if (restaurante == null || restaurante.getMenu() == null) return;
        String catSel = comboCategorias.getValue();
        List<Producto> lista = new ArrayList<>();

        for (Categoria cat : restaurante.getMenu().consultarCategorias()) {
            if ("Todas".equals(catSel) || cat.getNombre().equalsIgnoreCase(catSel)) {
                List<Producto> disponibles = cat.consultarProductosDisponibles();
                if (disponibles != null) lista.addAll(disponibles);
            }
        }
        tablaProductos.getItems().setAll(lista);
    }

    private void agregarProductoSeleccionado() {
        if (comboMesas.getValue() == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Primero selecciona una mesa arriba.");
            return;
        }
        Producto sel = tablaProductos.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selecciona un producto del menú.");
            return;
        }

        for (DetallePedido d : itemsCarrito) {
            if (d.getProducto().getId() == sel.getId()) {
                d.setCantidad(d.getCantidad() + 1);
                tablaCarrito.refresh();
                actualizarSubtotal();
                return;
            }
        }

        itemsCarrito.add(new DetallePedido(sel, 1, sel.getPrecio()));
        actualizarSubtotal();
    }

    private void cambiarCantidad(int delta) {
        DetallePedido sel = tablaCarrito.getSelectionModel().getSelectedItem();
        if (sel == null) return;

        int nueva = sel.getCantidad() + delta;
        if (nueva <= 0) itemsCarrito.remove(sel);
        else {
            sel.setCantidad(nueva);
            tablaCarrito.refresh();
        }
        actualizarSubtotal();
    }

    private void quitarItem() {
        DetallePedido sel = tablaCarrito.getSelectionModel().getSelectedItem();
        if (sel != null) {
            itemsCarrito.remove(sel);
            actualizarSubtotal();
        }
    }

    private void actualizarSubtotal() {
        double total = 0;
        for (DetallePedido d : itemsCarrito) total += d.calcularSubtotal();
        lblSubtotalParcial.setText(String.format("Subtotal actual: $%,.0f", total));
    }

    /**
     * Crea o actualiza el {@code PedidoMesa} activo con los ítems actuales del carrito,
     * cambia el estado de la mesa a ocupada cuando corresponde y guarda en persistencia.
     */
    private void guardarPedidoMesa() {
        Mesa mesaSeleccionada = comboMesas.getValue();
        if (mesaSeleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selecciona la mesa primero.");
            return;
        }
        if (itemsCarrito.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Agrega al menos un producto.");
            return;
        }

        PedidoMesa pedido = buscarPedidoAbiertoDeMesa(mesaSeleccionada);

        if (pedido != null) {
            pedido.getDetalles().clear();
            for (DetallePedido item : itemsCarrito) {
                pedido.agregarProducto(item.getProducto(), item.getCantidad());
            }
            mostrarAlerta(Alert.AlertType.INFORMATION,
                    "Cuenta #" + pedido.getCodigo() + " actualizada para la Mesa #" + mesaSeleccionada.getCodigo() + ".");
        } else {
            int nuevoCodigo = 1;
            if (restaurante.getPedidos() != null && !restaurante.getPedidos().isEmpty()) {
                nuevoCodigo = restaurante.getPedidos().stream().mapToInt(Pedido::getCodigo).max().orElse(0) + 1;
            }

            PedidoMesa nuevoPedido = new PedidoMesa(nuevoCodigo, EstadoPedido.ABIERTO, mesaSeleccionada, null);
            for (DetallePedido item : itemsCarrito) {
                nuevoPedido.agregarProducto(item.getProducto(), item.getCantidad());
            }

            mesaSeleccionada.ocupar();
            restaurante.agregarPedido(nuevoPedido);

            mostrarAlerta(Alert.AlertType.INFORMATION,
                    "Pedido #" + nuevoCodigo + " abierto en la Mesa #" + mesaSeleccionada.getCodigo() + ".");
        }

        if (persistencia != null) persistencia.guardarDatos(restaurante);

        comboMesas.getItems().setAll(restaurante.getMesas());
        comboMesas.setValue(mesaSeleccionada);
        cargarPedidoDeMesaSeleccionada();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String mensaje) {
        Alert alert = new Alert(tipo, mensaje);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}