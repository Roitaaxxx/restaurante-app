
/**
 *
 * @author johan
 */
package com.mycompany.restauranteapp.view.administrador;

import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.EstadoMesa;
import com.mycompany.restauranteapp.model.Mesa;
import com.mycompany.restauranteapp.model.Restaurante;
import java.io.InputStream;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class MesasView extends VBox {

    private final Restaurante restaurante;
    private final ArchivoPersistencia persistencia;
    private final ObservableList<Mesa> datosTabla;

    private TableView<Mesa> tablaMesas;
    private TextField campoCodigo;
    private TextField campoCapacidad;
    private ComboBox<EstadoMesa> comboEstado;

    private Mesa mesaSeleccionada;

    public MesasView(Restaurante restaurante, ArchivoPersistencia persistencia) {
        this.restaurante = restaurante;
        this.persistencia = persistencia;
        this.datosTabla = FXCollections.observableArrayList(restaurante.getMesas());

        setSpacing(18);
        setPadding(new Insets(24, 32, 32, 32));
        setMinWidth(0);
        setMaxWidth(Double.MAX_VALUE);
        setStyle("-fx-background-color: #FAF6F0;");

        construirEncabezado();
        construirFormulario();
        construirTabla();
    }

    private void construirEncabezado() {
        VBox textos = new VBox(3);
        Label titulo = new Label("Gestión de mesas");
        titulo.getStyleClass().add("admin-titulo-principal");

        Label descripcion = new Label("Administra la capacidad y disponibilidad de las mesas del salón.");
        descripcion.getStyleClass().add("admin-descripcion");
        textos.getChildren().addAll(titulo, descripcion);

        Region espaciador = new Region();
        HBox.setHgrow(espaciador, Priority.ALWAYS);

        HBox cabecera = new HBox(14, textos, espaciador, crearInsigniaLogo());
        cabecera.setAlignment(Pos.CENTER_LEFT);
        cabecera.setPadding(new Insets(14, 18, 14, 18));
        cabecera.setStyle(
            "-fx-background-color: #F3ECE1; "
            + "-fx-border-color: #E6DDD0; "
            + "-fx-border-radius: 12; "
            + "-fx-background-radius: 12;"
        );

        getChildren().add(cabecera);
    }

    private HBox crearInsigniaLogo() {
        HBox badge = new HBox(8);
        badge.setAlignment(Pos.CENTER);
        badge.setPadding(new Insets(6, 12, 6, 12));
        badge.setStyle(
            "-fx-background-color: #FFFFFF; "
            + "-fx-border-color: #C99B42; "
            + "-fx-border-width: 1.2; "
            + "-fx-border-radius: 10; "
            + "-fx-background-radius: 10;"
        );

        InputStream flujo = getClass().getResourceAsStream("/com/mycompany/restauranteapp/images/logo-antojados.png");
        if (flujo != null) {
            ImageView visor = new ImageView(new Image(flujo));
            visor.setFitWidth(34);
            visor.setFitHeight(34);
            visor.setPreserveRatio(true);
            badge.getChildren().add(visor);
        }

        Label lbl = new Label("ANTOJADOS");
        lbl.setStyle("-fx-font-weight: bold; -fx-font-size: 11px; -fx-text-fill: #8C130D;");
        badge.getChildren().add(lbl);
        return badge;
    }

    private void construirFormulario() {
        Label tituloFormulario = new Label("Datos de la mesa");
        tituloFormulario.getStyleClass().add("admin-subtitulo");

        campoCodigo = new TextField();
        campoCodigo.setPromptText("Automático si se deja vacío");
        campoCodigo.setPrefWidth(190);

        campoCapacidad = new TextField();
        campoCapacidad.setPromptText("Ej: 4");
        campoCapacidad.setPrefWidth(190);

        comboEstado = new ComboBox<>();
        comboEstado.getItems().setAll(EstadoMesa.values());
        comboEstado.setValue(EstadoMesa.Libre);
        comboEstado.setPrefWidth(190);

        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(12);

        grid.add(crearLabel("Código mesa:"), 0, 0);
        grid.add(campoCodigo, 1, 0);
        grid.add(crearLabel("Capacidad:"), 2, 0);
        grid.add(campoCapacidad, 3, 0);
        grid.add(crearLabel("Estado:"), 0, 1);
        grid.add(comboEstado, 1, 1);

        Button btnAgregar = new Button("Agregar mesa");
        btnAgregar.getStyleClass().add("admin-boton-principal");
        btnAgregar.setOnAction(e -> agregarMesa());

        Button btnModificar = new Button("Guardar cambios");
        btnModificar.setStyle("-fx-background-color: #C99B42; -fx-text-fill: #1F1A17; -fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 10 18; -fx-cursor: hand;");
        btnModificar.setOnAction(e -> modificarMesa());

        Button btnEliminar = new Button("Eliminar");
        btnEliminar.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #8C130D; -fx-border-width: 1.2; -fx-text-fill: #8C130D; -fx-font-weight: bold; -fx-background-radius: 10; -fx-border-radius: 10; -fx-padding: 9 16; -fx-cursor: hand;");
        btnEliminar.setOnAction(e -> eliminarMesa());

        Button btnLimpiar = new Button("Limpiar");
        btnLimpiar.getStyleClass().add("admin-boton-secundario");
        btnLimpiar.setOnAction(e -> limpiarCampos());

        HBox botones = new HBox(10, btnAgregar, btnModificar, btnEliminar, btnLimpiar);
        botones.setPadding(new Insets(6, 0, 0, 0));

        VBox tarjetaForm = new VBox(14, tituloFormulario, grid, botones);
        tarjetaForm.getStyleClass().add("admin-tarjeta");
        tarjetaForm.setPadding(new Insets(20, 24, 20, 24));

        getChildren().add(tarjetaForm);
    }

    private void construirTabla() {
        Label tituloTabla = new Label("Mesas registradas");
        tituloTabla.getStyleClass().add("admin-subtitulo");

        tablaMesas = new TableView<>(datosTabla);
        tablaMesas.setPrefHeight(270);
        tablaMesas.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Mesa, Integer> colCodigo = new TableColumn<>("Mesa #");
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));

        TableColumn<Mesa, Integer> colCapacidad = new TableColumn<>("Capacidad (personas)");
        colCapacidad.setCellValueFactory(new PropertyValueFactory<>("capacidad"));

        TableColumn<Mesa, EstadoMesa> colEstado = new TableColumn<>("Estado actual");
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        TableColumn<Mesa, String> colDisp = new TableColumn<>("Disponibilidad");
        colDisp.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().estaDisponible() ? "Disponible" : "No disponible"
        ));

        tablaMesas.getColumns().addAll(colCodigo, colCapacidad, colEstado, colDisp);

        tablaMesas.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> {
            if (sel != null) {
                mesaSeleccionada = sel;
                campoCodigo.setText(String.valueOf(sel.getCodigo()));
                campoCapacidad.setText(String.valueOf(sel.getCapacidad()));
                comboEstado.setValue(sel.getEstado());
            }
        });

        VBox tarjetaTabla = new VBox(12, tituloTabla, tablaMesas);
        tarjetaTabla.getStyleClass().add("admin-tarjeta");
        tarjetaTabla.setPadding(new Insets(20, 24, 20, 24));

        getChildren().add(tarjetaTabla);
    }

    private void agregarMesa() {
        if (campoCapacidad.getText().trim().isEmpty()) {
            mostrarMensaje("Indica la capacidad de la mesa.");
            return;
        }

        int capacidad;
        try {
            capacidad = Integer.parseInt(campoCapacidad.getText().trim());
        } catch (NumberFormatException e) {
            mostrarMensaje("La capacidad debe ser un número entero.");
            return;
        }

        if (capacidad <= 0) {
            mostrarMensaje("La capacidad debe ser mayor que cero.");
            return;
        }

        int codigo;
        if (campoCodigo.getText().trim().isEmpty()) {
            codigo = generarSiguienteCodigo();
        } else {
            try {
                codigo = Integer.parseInt(campoCodigo.getText().trim());
            } catch (NumberFormatException e) {
                mostrarMensaje("El código debe ser un número entero.");
                return;
            }
        }

        for (Mesa m : restaurante.getMesas()) {
            if (m.getCodigo() == codigo) {
                mostrarMensaje("Ya existe una mesa con el código " + codigo + ".");
                return;
            }
        }

        EstadoMesa estado = (comboEstado.getValue() != null) ? comboEstado.getValue() : EstadoMesa.Libre;
        Mesa nueva = new Mesa(codigo, capacidad, estado);

        restaurante.agregarMesa(nueva);
        datosTabla.add(nueva);
        guardarCambios();
        limpiarCampos();
    }

    private void modificarMesa() {
        if (mesaSeleccionada == null) {
            mostrarMensaje("Selecciona una mesa de la tabla.");
            return;
        }

        if (campoCapacidad.getText().trim().isEmpty()) {
            mostrarMensaje("Indica la capacidad de la mesa.");
            return;
        }

        int capacidad;
        try {
            capacidad = Integer.parseInt(campoCapacidad.getText().trim());
        } catch (NumberFormatException e) {
            mostrarMensaje("La capacidad debe ser un número entero.");
            return;
        }

        if (capacidad <= 0) {
            mostrarMensaje("La capacidad debe ser mayor que cero.");
            return;
        }

        mesaSeleccionada.setCapacidad(capacidad);
        if (comboEstado.getValue() != null) {
            mesaSeleccionada.setEstado(comboEstado.getValue());
        }

        tablaMesas.refresh();
        guardarCambios();
        limpiarCampos();
    }

    private void eliminarMesa() {
        if (mesaSeleccionada == null) {
            mostrarMensaje("Selecciona una mesa de la tabla.");
            return;
        }

        restaurante.getMesas().remove(mesaSeleccionada);
        datosTabla.remove(mesaSeleccionada);
        guardarCambios();
        limpiarCampos();
    }

    private int generarSiguienteCodigo() {
        int max = 0;
        for (Mesa m : restaurante.getMesas()) {
            if (m.getCodigo() > max) {
                max = m.getCodigo();
            }
        }
        return max + 1;
    }

    private Label crearLabel(String texto) {
        Label lbl = new Label(texto);
        lbl.getStyleClass().add("form-label");
        return lbl;
    }

    private void guardarCambios() {
        if (persistencia != null) {
            persistencia.guardarDatos(restaurante);
        }
    }

    private void limpiarCampos() {
        campoCodigo.clear();
        campoCapacidad.clear();
        comboEstado.setValue(EstadoMesa.Libre);
        tablaMesas.getSelectionModel().clearSelection();
        mesaSeleccionada = null;
    }

    private void mostrarMensaje(String msg) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Mesas");
        alerta.setHeaderText(null);
        alerta.setContentText(msg);
        alerta.showAndWait();
    }
}