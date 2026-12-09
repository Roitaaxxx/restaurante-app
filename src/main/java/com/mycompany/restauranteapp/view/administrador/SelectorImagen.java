
/**
 *
 * @author johan
 */
package com.mycompany.restauranteapp.view.administrador;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelReader;
import javafx.scene.input.Clipboard;
import javafx.scene.input.Dragboard;
import javafx.scene.input.KeyCode;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javax.imageio.ImageIO;

public class SelectorImagen extends VBox {

    private static final String CARPETA_LOCAL = "imagenes_app";
    private final String subcarpeta;
    private final ImageView vistaPrevia = new ImageView();
    private final Label lblEstado = new Label("Arrastra una foto, pégala (Ctrl+V), examina tu PC o elige una sugerencia");
    private final HBox contenedorSugerencias = new HBox(8);
    private String rutaImagenActual = "";

    private static final Map<String, String> SUGERENCIAS = new LinkedHashMap<>();
    static {
        SUGERENCIAS.put("Hamburguesa", "/com/mycompany/restauranteapp/images/categorias/hamburguesas.jpg");
        SUGERENCIAS.put("Pizza", "/com/mycompany/restauranteapp/images/categorias/pizzas.jpg");
        SUGERENCIAS.put("Perro Caliente", "/com/mycompany/restauranteapp/images/categorias/perros.jpg");
        SUGERENCIAS.put("Entradas / Salchipapa", "/com/mycompany/restauranteapp/images/categorias/entradas.jpg");
        SUGERENCIAS.put("Bebidas / Malteadas", "/com/mycompany/restauranteapp/images/categorias/bebidas.jpg");
    }

    public SelectorImagen(String subcarpeta) {
        this.subcarpeta = subcarpeta;

        setSpacing(10);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(12));
        setStyle(
            "-fx-background-color: #16100d;" +
            "-fx-border-color: #c99b42;" +
            "-fx-border-style: dashed;" +
            "-fx-border-width: 1.5;" +
            "-fx-border-radius: 10;" +
            "-fx-background-radius: 10;"
        );
        setFocusTraversable(true);

        vistaPrevia.setFitWidth(200);
        vistaPrevia.setFitHeight(120);
        vistaPrevia.setPreserveRatio(true);

        lblEstado.setStyle("-fx-text-fill: #cbb692; -fx-font-size: 12px;");
        lblEstado.setWrapText(true);

        Button btnExaminar = new Button("Examinar PC");
        btnExaminar.setStyle("-fx-background-color: #c99b42; -fx-text-fill: #120d0a; -fx-font-weight: bold; -fx-cursor: hand;");
        btnExaminar.setOnAction(e -> seleccionarDesdeExplorador());

        Button btnPegar = new Button("Pegar (Ctrl+V)");
        btnPegar.setStyle("-fx-background-color: #2b2019; -fx-text-fill: #f3e6cf; -fx-border-color: #c99b42; -fx-cursor: hand;");
        btnPegar.setOnAction(e -> pegarDesdePortapapeles());

        HBox filaBotones = new HBox(10, btnExaminar, btnPegar);
        filaBotones.setAlignment(Pos.CENTER);

        Label lblSug = new Label("Sugerencias rápidas:");
        lblSug.setStyle("-fx-text-fill: #9e8a6b; -fx-font-size: 11px;");

        contenedorSugerencias.setAlignment(Pos.CENTER_LEFT);
        contenedorSugerencias.setPadding(new Insets(4));

        ScrollPane scrollSugerencias = new ScrollPane(contenedorSugerencias);
        scrollSugerencias.setFitToHeight(true);
        scrollSugerencias.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollSugerencias.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollSugerencias.setPrefHeight(66);
        scrollSugerencias.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        getChildren().addAll(vistaPrevia, lblEstado, filaBotones, lblSug, scrollSugerencias);

        configurarDragAndDrop();
        configurarAtajoPegar();
        filtrarSugerencias("");
    }

    public void filtrarSugerencias(String textoBusqueda) {
        contenedorSugerencias.getChildren().clear();
        String filtro = textoBusqueda == null ? "" : textoBusqueda.trim().toLowerCase();

        for (Map.Entry<String, String> entry : SUGERENCIAS.entrySet()) {
            String nombre = entry.getKey();
            String rutaRecurso = entry.getValue();

            if (!filtro.isEmpty() && !nombre.toLowerCase().contains(filtro)) {
                continue;
            }

            URL url = getClass().getResource(rutaRecurso);
            if (url == null) {
                continue;
            }

            ImageView miniatura = new ImageView(new Image(url.toExternalForm(), 60, 42, true, true));
            Button btnMini = new Button(nombre, miniatura);
            btnMini.setStyle(
                "-fx-background-color: #231914;" +
                "-fx-text-fill: #f3e6cf;" +
                "-fx-font-size: 11px;" +
                "-fx-border-color: #5a4326;" +
                "-fx-border-radius: 6;" +
                "-fx-background-radius: 6;" +
                "-fx-cursor: hand;"
            );
            btnMini.setOnAction(e -> setRutaImagen(rutaRecurso));
            contenedorSugerencias.getChildren().add(btnMini);
        }

        if (contenedorSugerencias.getChildren().isEmpty() && !filtro.isEmpty()) {
            filtrarSugerencias("");
        }
    }

    private void seleccionarDesdeExplorador() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Seleccionar imagen");
        chooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Imágenes (*.jpg, *.jpeg, *.png)", "*.jpg", "*.jpeg", "*.png")
        );
        File archivo = chooser.showOpenDialog(getScene().getWindow());
        if (archivo != null) {
            copiarArchivoLocal(archivo.toPath());
        }
    }

    private void configurarDragAndDrop() {
        setOnDragOver(event -> {
            Dragboard db = event.getDragboard();
            if (db.hasFiles() || db.hasImage() || db.hasUrl()) {
                event.acceptTransferModes(TransferMode.COPY);
            }
            event.consume();
        });

        setOnDragDropped(event -> {
            Dragboard db = event.getDragboard();
            boolean exito = false;
            try {
                if (db.hasFiles() && !db.getFiles().isEmpty()) {
                    copiarArchivoLocal(db.getFiles().get(0).toPath());
                    exito = true;
                } else if (db.hasImage()) {
                    guardarImagenFX(db.getImage());
                    exito = true;
                } else if (db.hasUrl()) {
                    descargarDesdeUrl(db.getUrl());
                    exito = true;
                }
            } catch (Exception ex) {
                lblEstado.setText("No se pudo cargar la imagen arrastrada.");
            }
            event.setDropCompleted(exito);
            event.consume();
        });
    }

    private void configurarAtajoPegar() {
        setOnMouseClicked(e -> requestFocus());
        setOnKeyPressed(e -> {
            if (e.isControlDown() && e.getCode() == KeyCode.V) {
                pegarDesdePortapapeles();
            }
        });
    }

    private void pegarDesdePortapapeles() {
        Clipboard clipboard = Clipboard.getSystemClipboard();
        try {
            if (clipboard.hasFiles() && !clipboard.getFiles().isEmpty()) {
                copiarArchivoLocal(clipboard.getFiles().get(0).toPath());
            } else if (clipboard.hasImage()) {
                guardarImagenFX(clipboard.getImage());
            } else if (clipboard.hasUrl()) {
                descargarDesdeUrl(clipboard.getUrl());
            } else {
                lblEstado.setText("Copia primero una imagen (clic derecho -> Copiar imagen).");
            }
        } catch (Exception ex) {
            lblEstado.setText("Error al pegar la imagen.");
        }
    }

    private void copiarArchivoLocal(Path origen) {
        try {
            Path carpeta = Paths.get(CARPETA_LOCAL, subcarpeta);
            Files.createDirectories(carpeta);
            String limpio = origen.getFileName().toString().replaceAll("[^a-zA-Z0-9._-]", "_");
            Path destino = carpeta.resolve(System.currentTimeMillis() + "_" + limpio);
            Files.copy(origen, destino, StandardCopyOption.REPLACE_EXISTING);
            setRutaImagen(destino.toString().replace("\\", "/"));
        } catch (Exception e) {
            lblEstado.setText("Error al guardar la imagen seleccionada.");
        }
    }

    private void guardarImagenFX(Image img) throws Exception {
        Path carpeta = Paths.get(CARPETA_LOCAL, subcarpeta);
        Files.createDirectories(carpeta);
        Path destino = carpeta.resolve("pegada_" + System.currentTimeMillis() + ".png");

        int ancho = (int) img.getWidth();
        int alto = (int) img.getHeight();
        BufferedImage bImage = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);
        PixelReader reader = img.getPixelReader();
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                bImage.setRGB(x, y, reader.getArgb(x, y));
            }
        }
        ImageIO.write(bImage, "png", destino.toFile());
        setRutaImagen(destino.toString().replace("\\", "/"));
    }

    private void descargarDesdeUrl(String urlTexto) throws Exception {
        try (InputStream in = URI.create(urlTexto).toURL().openStream()) {
            Image img = new Image(in);
            if (img.isError() || img.getWidth() <= 0) {
                throw new IllegalArgumentException("URL inválida");
            }
            guardarImagenFX(img);
        }
    }

    public void setRutaImagen(String ruta) {
        this.rutaImagenActual = ruta == null ? "" : ruta;
        if (this.rutaImagenActual.isEmpty()) {
            vistaPrevia.setImage(null);
            lblEstado.setText("Arrastra una foto, pégala (Ctrl+V), examina tu PC o elige una sugerencia");
            return;
        }
        Image img = cargarImagenCompatible(this.rutaImagenActual);
        if (img != null) {
            vistaPrevia.setImage(img);
            lblEstado.setText("Imagen lista: " + Paths.get(this.rutaImagenActual).getFileName());
        } else {
            vistaPrevia.setImage(null);
            lblEstado.setText("Ruta guardada: " + this.rutaImagenActual);
        }
    }

    public String getRutaImagen() {
        return rutaImagenActual;
    }

    public static Image cargarImagenCompatible(String ruta) {
        if (ruta == null || ruta.isBlank()) {
            return null;
        }
        try {
            if (ruta.startsWith("/")) {
                URL url = SelectorImagen.class.getResource(ruta);
                return url != null ? new Image(url.toExternalForm()) : null;
            }
            File archivo = new File(ruta);
            if (archivo.exists()) {
                return new Image(archivo.toURI().toString());
            }
        } catch (Exception ignored) {
        }
        return null;
    }
}