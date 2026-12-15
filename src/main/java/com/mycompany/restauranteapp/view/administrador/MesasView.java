package com.mycompany.restauranteapp.view.administrador;

import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.EstadoMesa;
import com.mycompany.restauranteapp.model.Mesa;
import com.mycompany.restauranteapp.model.Restaurante;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;

/**
 * Vista administrativa para gestionar el inventario físico y estado de las mesas del salón.
 *
 * <p>Intención: Permitir al Administrador dar de alta nuevas mesas con código único
 * (o autogenerado), modificar su capacidad de comensales y cambiar manualmente su
 * {@code EstadoMesa} ({@code Libre}, {@code Ocupada}, {@code Reservada}).</p>
 */
public class MesasView extends VBox {

    private final Restaurante restaurante;
    private final ArchivoPersistencia persistencia;
    private final ObservableList<Mesa> datosTabla;

    // Métricas
    private Label lblTotalMesasVal;
    private Label lblLibresVal;
    private Label lblOcupadasVal;

    // Formulario
    private Label lblTituloForm;
    private TextField campoCodigo;
    private TextField campoCapacidad;
    private ComboBox<EstadoMesa> comboEstado;
    private Button btnGuardar;
    private Button btnLimpiar;

    // Tabla
    private TableView<Mesa> tablaMesas;
    private Mesa mesaSeleccionada = null;

    // Iconos vectoriales
    private static final String SVG_MESA = "M3 11h18v2H3v-2zm2 2h2v7H5v-7zm12 0h2v7h-2v-7zM4 7h4v3H4V7zm12 0h4v3h-4V7z";
    private static final String SVG_EDITAR = "M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zM20.71 7.04c.39-.39.39-1.02 0-1.41l-2.34-2.34a.995.995 0 0 0-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z";
    private static final String SVG_ELIMINAR = "M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z";

    public MesasView(Restaurante restaurante, ArchivoPersistencia persistencia) {
        this.restaurante = restaurante;
        this.persistencia = persistencia;
        this.datosTabla = FXCollections.observableArrayList(restaurante.getMesas());

        setSpacing(16);
        setPadding(new Insets(14, 24, 24, 24));
        setMinWidth(0);
        setMaxWidth(Double.MAX_VALUE);
        setStyle("-fx-background-color: #FAF6F0;");

        construirCabeceraYMetricas();

        // Cuerpo en 2 columnas: Formulario (32%) y Tabla (68%)
        GridPane cuerpo = new GridPane();
        cuerpo.setHgap(16);
        cuerpo.setMinWidth(0);
        cuerpo.setMaxWidth(Double.MAX_VALUE);
        VBox.setVgrow(cuerpo, Priority.ALWAYS);

        ColumnConstraints colIzq = new ColumnConstraints();
        colIzq.setPercentWidth(32);
        colIzq.setMinWidth(0);

        ColumnConstraints colDer = new ColumnConstraints();
        colDer.setPercentWidth(68);
        colDer.setMinWidth(0);

        cuerpo.getColumnConstraints().addAll(colIzq, colDer);

        cuerpo.add(construirPanelFormulario(), 0, 0);
        cuerpo.add(construirPanelTabla(), 1, 0);

        getChildren().add(cuerpo);
        actualizarMetricas();
    }

    private void construirCabeceraYMetricas() {
        VBox textos = new VBox(4);
        Label titulo = new Label("Gestión de Mesas");
        titulo.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");

        Label descripcion = new Label("Administra la capacidad, asignación y estado de las mesas del salón");
        descripcion.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12.5px; -fx-text-fill: #6E5849;");
        textos.getChildren().addAll(titulo, descripcion);

        Region espaciador = new Region();
        HBox.setHgrow(espaciador, Priority.ALWAYS);

        HBox kpis = new HBox(12);
        kpis.setAlignment(Pos.CENTER_RIGHT);

        lblTotalMesasVal = new Label("0 Mesas");
        kpis.getChildren().add(crearTarjetaKpi("Total Mesas", lblTotalMesasVal));

        lblLibresVal = new Label("0 Libres");
        lblLibresVal.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1E7E3E;");
        kpis.getChildren().add(crearTarjetaKpi("Mesas Libres", lblLibresVal));

        lblOcupadasVal = new Label("0 Ocupadas");
        lblOcupadasVal.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #B92620;");
        kpis.getChildren().add(crearTarjetaKpi("Mesas Ocupadas", lblOcupadasVal));

        HBox filaArriba = new HBox(textos, espaciador, kpis);
        filaArriba.setAlignment(Pos.CENTER_LEFT);
        getChildren().add(filaArriba);
    }

    private VBox crearTarjetaKpi(String etiqueta, Label valor) {
        VBox tarjeta = new VBox(3);
        tarjeta.setPrefWidth(125);
        tarjeta.setPadding(new Insets(8, 12, 10, 12));
        tarjeta.setStyle(
            "-fx-background-color: #FFFFFF; "
            + "-fx-border-color: #B92620 #E6DDD0 #E6DDD0 #E6DDD0; "
            + "-fx-border-width: 3 1 1 1; "
            + "-fx-border-radius: 8; "
            + "-fx-background-radius: 8; "
            + "-fx-effect: dropshadow(gaussian, rgba(35, 20, 10, 0.03), 6, 0, 0, 1);"
        );

        Label lblEtiqueta = new Label(etiqueta);
        lblEtiqueta.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 11px; -fx-text-fill: #6E5849;");

        if (!valor.getStyle().contains("-fx-font-size")) {
            valor.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");
        }

        tarjeta.getChildren().addAll(lblEtiqueta, valor);
        return tarjeta;
    }

    private VBox construirPanelFormulario() {
        VBox tarjeta = new VBox(14);
        tarjeta.setPadding(new Insets(16, 18, 18, 18));
        tarjeta.setStyle(
            "-fx-background-color: #FFFFFF; "
            + "-fx-border-color: #B92620 #E6DDD0 #E6DDD0 #E6DDD0; "
            + "-fx-border-width: 3 1 1 1; "
            + "-fx-border-radius: 10; "
            + "-fx-background-radius: 10; "
            + "-fx-effect: dropshadow(gaussian, rgba(35, 20, 10, 0.04), 8, 0, 0, 2);"
        );

        lblTituloForm = new Label("Datos de la mesa");
        lblTituloForm.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 14.5px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");

        Label lblCod = new Label("Código de mesa");
        lblCod.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 11.5px; -fx-font-weight: 600; -fx-text-fill: #5A4B3F;");
        campoCodigo = new TextField();
        campoCodigo.setPromptText("Automático si se deja vacío");
        campoCodigo.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-padding: 7 10; -fx-background-radius: 6; -fx-border-color: #DCD3C6; -fx-border-radius: 6; -fx-background-color: #FFFFFF;");

        Label lblCap = new Label("Capacidad (personas)");
        lblCap.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 11.5px; -fx-font-weight: 600; -fx-text-fill: #5A4B3F;");
        campoCapacidad = new TextField();
        campoCapacidad.setPromptText("Ej: 4");
        campoCapacidad.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-padding: 7 10; -fx-background-radius: 6; -fx-border-color: #DCD3C6; -fx-border-radius: 6; -fx-background-color: #FFFFFF;");

        Label lblEst = new Label("Estado actual");
        lblEst.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 11.5px; -fx-font-weight: 600; -fx-text-fill: #5A4B3F;");
        comboEstado = new ComboBox<>();
        comboEstado.getItems().setAll(EstadoMesa.values());
        comboEstado.setValue(EstadoMesa.Libre);
        comboEstado.setMaxWidth(Double.MAX_VALUE);
        comboEstado.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-padding: 4 8; -fx-background-radius: 6; -fx-border-color: #DCD3C6; -fx-border-radius: 6; -fx-background-color: #FFFFFF;");

        btnGuardar = new Button("Registrar mesa");
        btnGuardar.setMaxWidth(Double.MAX_VALUE);
        btnGuardar.setStyle("-fx-background-color: #B92620; -fx-text-fill: #FFFFFF; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 10; -fx-cursor: hand;");
        btnGuardar.setOnAction(e -> guardarMesa());

        btnLimpiar = new Button("Limpiar campos");
        btnLimpiar.setMaxWidth(Double.MAX_VALUE);
        btnLimpiar.setStyle("-fx-background-color: #FAF6F0; -fx-text-fill: #4A3C31; -fx-border-color: #DCD3C6; -fx-border-radius: 8; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 8; -fx-cursor: hand;");
        btnLimpiar.setOnAction(e -> limpiarCampos());

        Region esp = new Region();
        VBox.setVgrow(esp, Priority.ALWAYS);

        Label lblAyuda = new Label("* Haz clic en una mesa de la lista para editarla o eliminarla.");
        lblAyuda.setWrapText(true);
        lblAyuda.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 11px; -fx-text-fill: #7C6A5B;");

        tarjeta.getChildren().addAll(
            lblTituloForm,
            new VBox(4, lblCod, campoCodigo),
            new VBox(4, lblCap, campoCapacidad),
            new VBox(4, lblEst, comboEstado),
            new VBox(8, btnGuardar, btnLimpiar),
            esp,
            lblAyuda
        );
        return tarjeta;
    }

    private VBox construirPanelTabla() {
        VBox tarjeta = new VBox(12);
        tarjeta.setPadding(new Insets(16, 18, 18, 18));
        tarjeta.setStyle(
            "-fx-background-color: #FFFFFF; "
            + "-fx-border-color: #E6DDD0; "
            + "-fx-border-width: 1; "
            + "-fx-border-radius: 10; "
            + "-fx-background-radius: 10; "
            + "-fx-effect: dropshadow(gaussian, rgba(35, 20, 10, 0.04), 8, 0, 0, 2);"
        );

        VBox titulos = new VBox(2);
        Label tituloTabla = new Label("Mesas registradas");
        tituloTabla.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");
        Label subtituloTabla = new Label("Listado del salón principal");
        subtituloTabla.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12px; -fx-text-fill: #7C6A5B;");
        titulos.getChildren().addAll(tituloTabla, subtituloTabla);

        tablaMesas = new TableView<>(datosTabla);
        VBox.setVgrow(tablaMesas, Priority.ALWAYS);
        tablaMesas.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Mesa, String> colCodigo = new TableColumn<>("Mesa #");
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty("Mesa " + c.getValue().getCodigo()));
        colCodigo.setStyle("-fx-alignment: CENTER-LEFT; -fx-font-weight: bold;");

        TableColumn<Mesa, String> colCapacidad = new TableColumn<>("Capacidad");
        colCapacidad.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCapacidad() + " personas"));

        TableColumn<Mesa, EstadoMesa> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colEstado.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(EstadoMesa item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    Label pill = new Label(item.name());
                    String style;
                    if (item == EstadoMesa.Libre) {
                        style = "-fx-background-color: #E2F3E8; -fx-text-fill: #1E7E3E;";
                    } else if (item == EstadoMesa.Ocupada) {
                        style = "-fx-background-color: #FBEAE8; -fx-text-fill: #B92620;";
                    } else {
                        style = "-fx-background-color: #FDF3E2; -fx-text-fill: #B57F1E;";
                    }
                    pill.setStyle(style + " -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 3 9; -fx-background-radius: 6;");
                    setGraphic(pill);
                }
            }
        });

        TableColumn<Mesa, String> colDisp = new TableColumn<>("Disponibilidad");
        colDisp.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().estaDisponible() ? "Disponible" : "En uso"
        ));

        TableColumn<Mesa, Mesa> colAcciones = new TableColumn<>("Acciones");
        colAcciones.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue()));
        colAcciones.setMaxWidth(90);
        colAcciones.setMinWidth(90);
        colAcciones.setCellFactory(col -> new TableCell<>() {
            private final Button btnEdit = new Button("", crearIconoSvg(SVG_EDITAR, 13, "#5A4B3F"));
            private final Button btnDel = new Button("", crearIconoSvg(SVG_ELIMINAR, 13, "#B92620"));
            private final HBox cajaAcciones = new HBox(8, btnEdit, btnDel);

            {
                cajaAcciones.setAlignment(Pos.CENTER);
                btnEdit.setStyle("-fx-background-color: transparent; -fx-padding: 4; -fx-cursor: hand;");
                btnDel.setStyle("-fx-background-color: transparent; -fx-padding: 4; -fx-cursor: hand;");

                btnEdit.setOnAction(e -> {
                    Mesa m = getItem();
                    if (m != null) {
                        seleccionarMesa(m);
                    }
                });

                btnDel.setOnAction(e -> {
                    Mesa m = getItem();
                    if (m != null) {
                        confirmarEliminarMesa(m);
                    }
                });
            }

            @Override
            protected void updateItem(Mesa item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    setGraphic(cajaAcciones);
                }
            }
        });

        tablaMesas.getColumns().addAll(colCodigo, colCapacidad, colEstado, colDisp, colAcciones);

        tablaMesas.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> {
            if (sel != null) {
                seleccionarMesa(sel);
            }
        });

        tarjeta.getChildren().addAll(titulos, tablaMesas);
        return tarjeta;
    }

    /**
     * Carga la mesa seleccionada en el formulario bloqueando su código identificador
     * para evitar colisiones con reservas o pedidos en curso asociados a ese número.
     */
    private void seleccionarMesa(Mesa m) {
        mesaSeleccionada = m;
        campoCodigo.setText(String.valueOf(m.getCodigo()));
        campoCodigo.setEditable(false);
        campoCapacidad.setText(String.valueOf(m.getCapacidad()));
        comboEstado.setValue(m.getEstado());

        lblTituloForm.setText("Editando Mesa #" + m.getCodigo());
        btnGuardar.setText("Actualizar mesa");
        btnGuardar.setStyle("-fx-background-color: #C99B42; -fx-text-fill: #1F1A17; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 10; -fx-cursor: hand;");
    }

    /**
     * Registra una mesa nueva o actualiza la seleccionada validando capacidad entera positiva
     * y unicidad del código numérico (autogenerado si el campo se deja vacío).
     */
    private void guardarMesa() {
        String capTxt = campoCapacidad.getText().trim();
        if (capTxt.isEmpty()) {
            mostrarMensaje("Indica la capacidad de la mesa.");
            return;
        }

        int capacidad;
        try {
            capacidad = Integer.parseInt(capTxt);
            if (capacidad <= 0) {
                mostrarMensaje("La capacidad debe ser mayor que cero.");
                return;
            }
        } catch (NumberFormatException e) {
            mostrarMensaje("La capacidad debe ser un número entero.");
            return;
        }

        EstadoMesa estado = comboEstado.getValue() != null ? comboEstado.getValue() : EstadoMesa.Libre;

        if (mesaSeleccionada != null) {
            mesaSeleccionada.setCapacidad(capacidad);
            mesaSeleccionada.setEstado(estado);
            tablaMesas.refresh();
            mostrarMensaje("Mesa #" + mesaSeleccionada.getCodigo() + " actualizada con éxito.");
        } else {
            int codigo;
            String codTxt = campoCodigo.getText().trim();
            if (codTxt.isEmpty()) {
                codigo = generarSiguienteCodigo();
            } else {
                try {
                    codigo = Integer.parseInt(codTxt);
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

            Mesa nueva = new Mesa(codigo, capacidad, estado);
            restaurante.agregarMesa(nueva);
            datosTabla.add(nueva);
            mostrarMensaje("Mesa #" + codigo + " registrada con éxito.");
        }

        guardarCambios();
        actualizarMetricas();
        limpiarCampos();
    }

    private void confirmarEliminarMesa(Mesa m) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Eliminar mesa");
        confirm.setHeaderText(null);
        confirm.setContentText("¿Estás seguro de eliminar la Mesa " + m.getCodigo() + "?");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                restaurante.getMesas().remove(m);
                datosTabla.remove(m);
                guardarCambios();
                actualizarMetricas();
                if (mesaSeleccionada == m) {
                    limpiarCampos();
                }
            }
        });
    }

    private void actualizarMetricas() {
        List<Mesa> lista = restaurante.getMesas();
        int total = lista.size();
        int libres = 0;
        int ocupadas = 0;

        for (Mesa m : lista) {
            if (m.getEstado() == EstadoMesa.Libre) {
                libres++;
            } else if (m.getEstado() == EstadoMesa.Ocupada) {
                ocupadas++;
            }
        }

        lblTotalMesasVal.setText(total + " Mesas");
        lblLibresVal.setText(libres + " Libres");
        lblOcupadasVal.setText(ocupadas + " Ocupadas");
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

    private void limpiarCampos() {
        mesaSeleccionada = null;
        campoCodigo.clear();
        campoCodigo.setEditable(true);
        campoCapacidad.clear();
        comboEstado.setValue(EstadoMesa.Libre);

        lblTituloForm.setText("Datos de la mesa");
        btnGuardar.setText("Registrar mesa");
        btnGuardar.setStyle("-fx-background-color: #B92620; -fx-text-fill: #FFFFFF; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 10; -fx-cursor: hand;");

        tablaMesas.getSelectionModel().clearSelection();
    }

    private void guardarCambios() {
        if (persistencia != null) {
            persistencia.guardarDatos(restaurante);
        }
    }

    private SVGPath crearIconoSvg(String pathData, double tamano, String colorHex) {
        SVGPath svg = new SVGPath();
        svg.setContent(pathData);
        svg.setFill(Color.web(colorHex));
        double escala = tamano / 24.0;
        svg.setScaleX(escala);
        svg.setScaleY(escala);
        return svg;
    }

    private void mostrarMensaje(String msg) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Mesas");
        alerta.setHeaderText(null);
        alerta.setContentText(msg);
        alerta.showAndWait();
    }
}