/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.mycompany.restauranteapp.view.mesero;

import com.mycompany.restauranteapp.view.componentes.PanelBaseView;
import com.mycompany.restauranteapp.model.Restaurante;
import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class PanelMeseroView extends PanelBaseView {
    private final Restaurante restaurante;
    private final ArchivoPersistencia persistencia;

    public PanelMeseroView(Restaurante restaurante, ArchivoPersistencia persistencia) {
        super("Mesero", "Mesero", "Inicio", "Mis mesas", "Crear pedido", "Cuentas", "Historial");
        this.restaurante = restaurante;
        this.persistencia = persistencia;
        aplicarEstilosForzados();
    }
    
    public PanelMeseroView() {
        super("Mesero", "Mesero", "Inicio", "Mis mesas", "Crear pedido", "Cuentas", "Historial");
        this.restaurante = null;
        this.persistencia = null;
        aplicarEstilosForzados();
    }

    //Color boton
    private void aplicarEstilosForzados() {
        try {
            
            VBox menu = (VBox) this.getLeft();
            if (menu != null) {
                //fondorojo
                menu.setStyle("-fx-background-color: #5A1111;");
                
                
                for (javafx.scene.Node nodo : menu.getChildren()) {
                    if (nodo instanceof Button) {
                        Button btn = (Button) nodo;
                        
                        btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #E6DDD0; -fx-font-size: 14px; -fx-padding: 10; -fx-alignment: center-left; -fx-cursor: hand;");
                        
                        
                        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: #B92620; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 10; -fx-alignment: center-left; -fx-cursor: hand;"));
                        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #E6DDD0; -fx-font-size: 14px; -fx-padding: 10; -fx-alignment: center-left; -fx-cursor: hand;"));
                    } else if (nodo instanceof Label) {
                        Label lbl = (Label) nodo;
                        
                        lbl.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("No se pudo forzar el estilo: " + e.getMessage());
        }
    }

    @Override
    protected void mostrarSeccion(String seccion) {
        this.contenido.getChildren().clear();
        
        Label titulo = new Label(seccion);
        titulo.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2B1E16; -fx-font-family: 'Segoe UI';");
        this.contenido.getChildren().add(titulo);

        if (seccion.equals("Inicio")) {
            this.contenido.getChildren().add(new InicioMeseroView(restaurante, persistencia));
        } else if (seccion.equals("Mis mesas")) {
            this.contenido.getChildren().add(new MesasMeseroView(restaurante, persistencia));
        } else if (seccion.equals("Crear pedido")) {
            this.contenido.getChildren().add(new CrearPedidoView(restaurante, persistencia));
        } else if (seccion.equals("Cuentas")) {
            this.contenido.getChildren().add(new CuentaView(restaurante, persistencia));
        } else if (seccion.equals("Historial")) {
            this.contenido.getChildren().add(new HistorialMeseroView(restaurante, persistencia));
        }
    }
}


