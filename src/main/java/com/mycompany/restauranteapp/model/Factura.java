package com.mycompany.restauranteapp.model;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Entidad encargada de la emisión de comprobantes comerciales en texto y formato PDF.
 *
 * <p>Intención: Transformar cualquier instancia concreta de {@code Pedido} ({@code PedidoMesa}
 * o {@code PedidoDomicilio}) en un documento fiscal formal mediante OpenPDF, aprovechando el
 * polimorfismo del modelo para desglosar subtotales, promociones vigentes, IVA del 19% y
 * cargos adicionales (propina o tarifa de domicilio).</p>
 */
public class Factura implements Serializable {

    private static final long serialVersionUID = 1L;
    private int numero;
    private LocalDateTime fecha;
    private Pedido pedido;

    public Factura(int numero, Pedido pedido) {
        this.numero = numero;
        this.fecha = LocalDateTime.now();
        this.pedido = pedido;
    }

    public int getNumero() {
        return numero;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public Pedido getPedido() {
        return pedido;
    }

    /**
     * Resuelve de forma multiplataforma la ruta {@code Downloads/Facturas_Antojados} del usuario
     * y crea el directorio si aún no existe, evitando rutas absolutas rígidas dependientes de un equipo.
     */
    public static File obtenerCarpetaFacturas() {
        Path carpeta = Paths.get(System.getProperty("user.home"), "Downloads", "Facturas_Antojados");
        try {
            Files.createDirectories(carpeta);
        } catch (Exception ignored) {
        }
        return carpeta.toFile();
    }

    /**
     * Construye una representación tabular en texto plano (estilo tirilla POS) del comprobante.
     *
     * <p>Justificación: Permite previsualizar el desglose exacto de la cuenta en interfaz o
     * consola sin depender de un visor PDF externo, deduciendo los cargos extra (propina o
     * domicilio) mediante la diferencia polimórfica entre {@code calcularTotal()} y la base gravable.</p>
     */
    public String generarComprobanteTexto(GestionDescuento gestion) {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        StringBuilder sb = new StringBuilder();

        sb.append("============================================\n");
        sb.append("           RESTAURANTE ANTOJADOS            \n");
        sb.append("      Sabor Artesanal & Comida Rápida       \n");
        sb.append("          NIT: 901.482.310-7                \n");
        sb.append("         Cartagena de Indias, Col.          \n");
        sb.append("============================================\n");
        sb.append(String.format("FACTURA DE VENTA : FAC-%04d\n", numero));
        sb.append("FECHA EMISIÓN    : ").append(fecha != null ? fecha.format(formato) : "").append("\n");

        if (pedido != null) {
            String modalidad = pedido.getClass().getSimpleName().replace("Pedido", "");
            sb.append(String.format("ORDEN N°         : #%d (%s)\n", pedido.getCodigo(), modalidad.toUpperCase()));
            sb.append("ESTADO           : PAGADO / CERRADO\n");
            sb.append("--------------------------------------------\n");
            sb.append(String.format("%-4s %-22s %14s\n", "CANT", "DESCRIPCIÓN", "SUBTOTAL"));
            sb.append("--------------------------------------------\n");

            for (DetallePedido det : pedido.getDetalles()) {
                String nomProd = det.getProducto() != null ? det.getProducto().getNombre() : "Producto";
                if (nomProd.length() > 22) {
                    nomProd = nomProd.substring(0, 19) + "...";
                }
                sb.append(String.format("%-4d %-22s $%,13.0f\n",
                        det.getCantidad(), nomProd, det.calcularSubtotal()));
                sb.append(String.format("     (V. Unit: $%,.0f)\n", det.getPrecioUnitario()));
            }

            // Liquidación financiera: descuento -> base gravable -> IVA 19% -> cargos específicos de subclase
            double subtotal = pedido.calcularSubtotal();
            double descuento = (gestion != null) ? pedido.calcularDescuento(gestion) : 0.0;
            double baseGravable = Math.max(0, subtotal - descuento);
            double iva = baseGravable * pedido.getIMPUESTO_IVA();
            double totalFinal = (gestion != null) ? pedido.calcularTotal(gestion) : (baseGravable + iva);
            double cargosExtra = Math.max(0, totalFinal - (baseGravable + iva));

            sb.append("--------------------------------------------\n");
            sb.append(String.format("%-27s $%,13.0f\n", "SUBTOTAL:", subtotal));
            if (descuento > 0) {
                sb.append(String.format("%-27s -$%,12.0f\n", "DESCUENTO PROMO:", descuento));
            }
            sb.append(String.format("%-27s $%,13.0f\n", "IVA (19%):", iva));
            if (cargosExtra > 1) {
                sb.append(String.format("%-27s $%,13.0f\n", "DOMICILIO / SERVICIO:", cargosExtra));
            }
            sb.append("============================================\n");
            sb.append(String.format("%-27s $%,13.0f\n", "TOTAL PAGADO (COP):", totalFinal));
            sb.append("============================================\n");
        } else {
            sb.append("Sin información de pedido asociada.\n");
        }

        sb.append("     ¡Gracias por preferir Antojados!       \n");
        sb.append("   Documento equivalente generado por App   \n");
        return sb.toString();
    }

    /**
     * Genera y exporta el documento PDF oficial en formato media carta ({@code PageSize.A5})
     * aplicando la paleta corporativa borgoña/verde de Antojados.
     *
     * <p>Justificación: Emplea {@code PdfPTable} con anchos relativos proporcionales para
     * garantizar alineación contable de cantidades, valores unitarios y subtotales.</p>
     */
    public File generarPDF(GestionDescuento gestion) {
        File carpeta = obtenerCarpetaFacturas();
        File archivoDestino = new File(carpeta, String.format("Factura_FAC-%04d.pdf", numero));

        Document documento = new Document(PageSize.A5, 28, 28, 30, 30);
        try {
            PdfWriter.getInstance(documento, new FileOutputStream(archivoDestino));
            documento.open();

            Font fontTitulo = new Font(Font.HELVETICA, 16, Font.BOLD, new Color(138, 28, 24));
            Font fontSub = new Font(Font.HELVETICA, 9, Font.NORMAL, new Color(110, 88, 73));
            Font fontBold = new Font(Font.HELVETICA, 9, Font.BOLD, Color.DARK_GRAY);
            Font fontNormal = new Font(Font.HELVETICA, 9, Font.NORMAL, Color.BLACK);
            Font fontTotal = new Font(Font.HELVETICA, 11, Font.BOLD, new Color(30, 126, 62));

            Paragraph pEmpresa = new Paragraph("RESTAURANTE ANTOJADOS", fontTitulo);
            pEmpresa.setAlignment(Element.ALIGN_CENTER);
            documento.add(pEmpresa);

            Paragraph pSub = new Paragraph("Sabor Artesanal & Comida Rápida\nNIT: 901.482.310-7 • Cartagena de Indias\n\n", fontSub);
            pSub.setAlignment(Element.ALIGN_CENTER);
            documento.add(pSub);

            DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            String modalidad = (pedido != null) ? pedido.getClass().getSimpleName().replace("Pedido", "") : "N/A";
            int codPedido = (pedido != null) ? pedido.getCodigo() : 0;

            Paragraph pMeta = new Paragraph(
                    String.format("Factura N°: FAC-%04d   |   Orden: #%d (%s)\nFecha de emisión: %s\n\n",
                            numero, codPedido, modalidad, fecha != null ? fecha.format(formato) : ""),
                    fontNormal
            );
            documento.add(pMeta);

            if (pedido != null) {
                PdfPTable tabla = new PdfPTable(new float[]{1.2f, 4.3f, 2.2f, 2.3f});
                tabla.setWidthPercentage(100);

                String[] headers = {"Cant.", "Producto", "V. Unit", "Subtotal"};
                for (String h : headers) {
                    PdfPCell cell = new PdfPCell(new Phrase(h, new Font(Font.HELVETICA, 9, Font.BOLD, Color.WHITE)));
                    cell.setBackgroundColor(new Color(138, 28, 24));
                    cell.setPadding(6);
                    cell.setHorizontalAlignment(h.equals("Producto") ? Element.ALIGN_LEFT : Element.ALIGN_RIGHT);
                    tabla.addCell(cell);
                }

                for (DetallePedido det : pedido.getDetalles()) {
                    PdfPCell cCant = new PdfPCell(new Phrase(String.valueOf(det.getCantidad()), fontNormal));
                    cCant.setPadding(5);
                    cCant.setHorizontalAlignment(Element.ALIGN_RIGHT);
                    tabla.addCell(cCant);

                    String nombre = det.getProducto() != null ? det.getProducto().getNombre() : "Producto";
                    PdfPCell cProd = new PdfPCell(new Phrase(nombre, fontNormal));
                    cProd.setPadding(5);
                    tabla.addCell(cProd);

                    PdfPCell cUnit = new PdfPCell(new Phrase(String.format("$%,.0f", det.getPrecioUnitario()), fontNormal));
                    cUnit.setPadding(5);
                    cUnit.setHorizontalAlignment(Element.ALIGN_RIGHT);
                    tabla.addCell(cUnit);

                    PdfPCell cSub = new PdfPCell(new Phrase(String.format("$%,.0f", det.calcularSubtotal()), fontNormal));
                    cSub.setPadding(5);
                    cSub.setHorizontalAlignment(Element.ALIGN_RIGHT);
                    tabla.addCell(cSub);
                }

                documento.add(tabla);

                double subtotal = pedido.calcularSubtotal();
                double descuento = (gestion != null) ? pedido.calcularDescuento(gestion) : 0.0;
                double baseGravable = Math.max(0, subtotal - descuento);
                double iva = baseGravable * pedido.getIMPUESTO_IVA();
                double totalFinal = (gestion != null) ? pedido.calcularTotal(gestion) : (baseGravable + iva);
                double cargosExtra = Math.max(0, totalFinal - (baseGravable + iva));

                Paragraph pTotales = new Paragraph();
                pTotales.setAlignment(Element.ALIGN_RIGHT);
                pTotales.setSpacingBefore(12);
                pTotales.add(new Phrase(String.format("Subtotal: $%,.0f\n", subtotal), fontNormal));
                if (descuento > 0) {
                    pTotales.add(new Phrase(String.format("Descuento: -$%,.0f\n", descuento), fontBold));
                }
                pTotales.add(new Phrase(String.format("IVA (19%%): $%,.0f\n", iva), fontNormal));
                if (cargosExtra > 1) {
                    pTotales.add(new Phrase(String.format("Domicilio / Servicio: $%,.0f\n", cargosExtra), fontNormal));
                }
                pTotales.add(new Phrase(String.format("\nTOTAL PAGADO: $%,.0f COP", totalFinal), fontTotal));
                documento.add(pTotales);
            }

            Paragraph pPie = new Paragraph("\n\n¡Gracias por tu compra en Antojados!", fontSub);
            pPie.setAlignment(Element.ALIGN_CENTER);
            documento.add(pPie);

            documento.close();
            return archivoDestino;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public File generarPDF() {
        return generarPDF(null);
    }

    @Override
    public String toString() {
        return generarComprobanteTexto(null);
    }
}