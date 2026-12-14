/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.restauranteapp.service;

import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.mycompany.restauranteapp.model.Pedido;
import com.mycompany.restauranteapp.model.DetallePedido;
import com.mycompany.restauranteapp.model.GestionDescuento;
import java.io.FileOutputStream;
import com.lowagie.text.Document;
/**
 *
 * @author Yo-Mar
 */
public class FacturaPDF {
    public static void generar(Pedido pedido, GestionDescuento gestion, String rutaArchivo) {
        try {
            Document document = new Document();
            PdfWriter.getInstance(document, new FileOutputStream(rutaArchivo));
            document.open();

            document.add(new Paragraph("ANTOJADOS - FACTURA"));
            document.add(new Paragraph("Pedido #" + pedido.getCodigo()));
            document.add(new Paragraph("Fecha: " + pedido.getFecha()));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(3);
            table.addCell("Producto");
            table.addCell("Cantidad");
            table.addCell("Subtotal");

            for (DetallePedido d : pedido.getDetalles()) {
                table.addCell(d.getProducto().getNombre());
                table.addCell(String.valueOf(d.getCantidad()));
                table.addCell("$" + d.calcularSubtotal());
            }
            document.add(table);

            double subtotal = pedido.calcularSubtotal();
            double descuento = gestion != null ? pedido.calcularDescuento(gestion) : 0;
            double total = pedido.calcularTotal(gestion);

            document.add(new Paragraph(" "));
            document.add(new Paragraph("Subtotal: $" + subtotal));
            document.add(new Paragraph("Descuento: $" + descuento));
            document.add(new Paragraph("TOTAL: $" + total));

            document.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
