package com.mycompany.restauranteapp.service;

import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.mycompany.restauranteapp.model.Pedido;
import com.mycompany.restauranteapp.model.DetallePedido;
import com.mycompany.restauranteapp.model.GestionDescuento;
import java.io.FileOutputStream;

/**
 * Utilidad auxiliar de exportación directa de un {@code Pedido} a archivo PDF.
 *
 * <p>Intención: Proveer un mecanismo ligero de generación de comprobantes en una ruta
 * personalizada usando OpenPDF ({@code com.lowagie.text}) cuando no se requiere instanciar
 * la entidad completa {@code model.Factura}.</p>
 */
public class FacturaPDF {

    /**
     * Genera un documento PDF tabular con el detalle de productos, subtotal, descuentos
     * aplicados y total final calculado polimórficamente según el tipo de pedido.
     */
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