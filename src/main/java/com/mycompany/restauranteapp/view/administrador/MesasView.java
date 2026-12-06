
/**
 *
 * @author johanS
 */
package com.mycompany.restauranteapp.view.administrador;

import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.EstadoMesa;
import com.mycompany.restauranteapp.model.Mesa;
import com.mycompany.restauranteapp.model.Restaurante;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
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

        setSpacing(20);
        setPadding(new Insets(40));

        construirEncabezado();
        construirFormulario();
        construirTabla();
    }

    private void construirEncabezado() {
        Label titulo = new Label("Gestión de mesas");
        titulo.getStyleClass().add("admin-titulo-principal");

        Label descripcion = new Label("Administra la capacidad y disponibilidad de las mesas del salón.");
        descripcion.getStyleClass().add("admin-descripcion");

        getChildren().addAll(titulo, descripcion);
    }

    private void construirFormulario() {
        Label tituloFormulario = new Label("Datos de la mesa");
        tituloFormulario.getStyleClass().add("admin-subtitulo");

        campoCodigo = new TextField();
        campoCodigo.setPromptText("Automático si se deja vacío");
        campoCodigo.setPrefWidth(180);

        campoCapacidad = new TextField();
        campoCapacidad.setPromptText("Ej: 4 personas");
        campoCapacidad.setPrefWidth(180);

        comboEstado = new ComboBox<>();
        comboEstado.getItems().setAll(EstadoMesa.values());
        comboEstado.setValue(EstadoMesa.Libre);
        comboEstado.setPrefWidth(180);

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
        btnModificar.getStyleClass().add("admin-boton-secundario");
        btnModificar.setOnAction(e -> modificarMesa());

        Button btnEliminar = new Button("Eliminar");
        btnEliminar.getStyleClass().add("admin-boton-secundario");
        btnEliminar.setOnAction(e -> eliminarMesa());

        Button btnLimpiar = new Button("Limpiar");
        btnLimpiar.getStyleClass().add("admin-boton-secundario");
        btnLimpiar.setOnAction(e -> limpiarCampos());

        HBox botones = new HBox(10, btnAgregar, btnModificar, btnEliminar, btnLimpiar);

        VBox tarjetaForm = new VBox(15, tituloFormulario, grid, botones);
        tarjetaForm.getStyleClass().add("admin-tarjeta");
        tarjetaForm.setPadding(new Insets(22));

        getChildren().add(tarjetaForm);
    }

    private void construirTabla() {
        Label tituloTabla = new Label("Mesas registradas");
        tituloTabla.getStyleClass().add("admin-subtitulo");

        tablaMesas = new TableView<>(datosTabla);
        tablaMesas.setPrefHeight(280);

        TableColumn<Mesa, Integer> colCodigo = new TableColumn<>("Mesa #");
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colCodigo.setPrefWidth(120);

        TableColumn<Mesa, Integer> colCapacidad = new TableColumn<>("Capacidad (personas)");
        colCapacidad.setCellValueFactory(new PropertyValueFactory<>("capacidad"));
        colCapacidad.setPrefWidth(180);

        TableColumn<Mesa, EstadoMesa> colEstado = new TableColumn<>("Estado actual");
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colEstado.setPrefWidth(160);

        TableColumn<Mesa, String> colDisp = new TableColumn<>("Disponibilidad");
        colDisp.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().estaDisponible() ? "Disponible" : "No disponible"
        ));
        colDisp.setPrefWidth(160);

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
        tarjetaTabla.setPadding(new Insets(22));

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
