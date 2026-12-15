package com.mycompany.restauranteapp.service;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.Multipart;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;

import java.util.Date;
import java.util.Properties;

/**
 * Servicio de infraestructura encargado de las notificaciones transaccionales por correo electrónico.
 *
 * <p>Intención: Desacoplar el envío SMTP (Jakarta Mail sobre servidor STARTTLS de Gmail)
 * de la interfaz gráfica JavaFX, ejecutando las transmisiones en hilos secundarios
 * ({@code Thread}) para evitar bloqueos en el hilo de eventos de la UI ({@code JavaFX Application Thread})
 * y enviando mensajes multiparte ({@code multipart/alternative}) con respaldo en texto plano
 * y diseño HTML corporativo.</p>
 */
public class CorreoService {

    private static final String CORREO_REMITENTE = "antojados.restaurante25@gmail.com";
    private static final String CLAVE_APLICACION = "nlqu mvpv wdsb rgis";

    private static final String URL_BANNER = "https://i.postimg.cc/g2pptsRh/bienvenida-antojados.jpg";

    /**
     * Dispara de forma asíncrona el correo de bienvenida tras el registro exitoso de un cliente.
     *
     * <p>Justificación: Al ejecutarse en un hilo independiente no-demonio ({@code setDaemon(false)}),
     * la ventana de JavaFX responde inmediatamente al usuario mientras la entrega SMTP concluye
     * en segundo plano sin interrumpirse prematuramente.</p>
     */
    public static void enviarBienvenidaAsync(String correoDestino, String nombreCliente) {
        Thread hiloEnvio = new Thread(() -> {
            try {
                enviarBienvenidaCliente(correoDestino, nombreCliente);
                System.out.println("Correo de bienvenida enviado correctamente a: " + correoDestino);
            } catch (Exception e) {
                System.err.println("Error enviando correo a " + correoDestino + ":");
                e.printStackTrace();
            }
        });
        hiloEnvio.setDaemon(false);
        hiloEnvio.start();
    }

    /**
     * Dispara de forma asíncrona la notificación de alta operativa y entrega de credenciales
     * temporales cuando el Administrador registra un nuevo mesero.
     */
    public static void enviarBienvenidaMeseroAsync(String correoDestino, String nombreMesero, String contrasenaTemporal) {
        Thread hiloEnvio = new Thread(() -> {
            try {
                enviarBienvenidaMesero(correoDestino, nombreMesero, contrasenaTemporal);
                System.out.println("Correo de mesero enviado correctamente a: " + correoDestino);
            } catch (Exception e) {
                System.err.println("Error enviando correo al mesero " + correoDestino + ":");
                e.printStackTrace();
            }
        });
        hiloEnvio.setDaemon(false);
        hiloEnvio.start();
    }

    /**
     * Construye el cuerpo HTML corporativo y su alternativa en texto plano para nuevos clientes.
     */
    private static void enviarBienvenidaCliente(String correoDestino, String nombreCliente) throws Exception {
        String asunto = "Registro exitoso en Antojados — " + nombreCliente;

        String textoPlano = "Hola " + nombreCliente + ",\n\n"
                + "Tu cuenta en Antojados ha sido creada con éxito.\n"
                + "Correo registrado: " + correoDestino + "\n\n"
                + "Ya puedes iniciar sesión en la aplicación y realizar tus pedidos.\n\n"
                + "Equipo Antojados — Algo más que un antojo.";

        String plantilla = """
            <!DOCTYPE html>
            <html lang="es">
            <head><meta charset="UTF-8"></head>
            <body style="margin:0; padding:0; background-color:#0b0807;">
              <table role="presentation" width="100%" cellpadding="0" cellspacing="0" style="background-color:#0b0807; padding:32px 16px;">
                <tr>
                  <td align="center">
                    <table role="presentation" width="580" cellpadding="0" cellspacing="0" style="max-width:580px; width:100%; background-color:#16100d; border:1px solid #c99b42; border-radius:10px; overflow:hidden;">
                      <tr>
                        <td style="background-color:#120c0a; padding:22px 24px; text-align:center; border-bottom:1px solid #8c6928;">
                          <div style="font-family:Georgia, 'Times New Roman', serif; color:#e6b85c; font-size:28px; font-weight:bold; letter-spacing:4px;">ANTOJADOS</div>
                          <div style="font-family:Georgia, 'Times New Roman', serif; color:#cbb692; font-size:11px; letter-spacing:3px; margin-top:6px;">ALGO MÁS QUE UN ANTOJO</div>
                        </td>
                      </tr>
                      <tr>
                        <td style="padding:0; background-color:#120c0a;">
                          <img src="{{BANNER}}" alt="Bienvenido a Antojados" style="width:100%; height:auto; display:block; border:0;" />
                        </td>
                      </tr>
                      <tr>
                        <td style="padding:32px 30px; background-color:#16100d;">
                          <h2 style="margin:0 0 14px; font-family:Georgia, 'Times New Roman', serif; color:#e6b85c; font-size:22px; font-weight:normal;">
                            Hola, {{NOMBRE}}
                          </h2>
                          <p style="margin:0 0 18px; font-family:Georgia, 'Times New Roman', serif; color:#eadcc5; font-size:15px; line-height:1.7;">
                            Tu cuenta en <strong style="color:#e6b85c;">Antojados</strong> ha sido creada con éxito. Ya puedes ingresar con tu correo electrónico y disfrutar de nuestras hamburguesas artesanales, pizzas y especialidades de la casa.
                          </p>
                          <table role="presentation" width="100%" cellpadding="0" cellspacing="0" style="background-color:#0f0b09; border:1px solid #6e521e; border-left:3px solid #e6b85c; border-radius:6px; margin:22px 0;">
                            <tr>
                              <td style="padding:14px 18px; font-family:Georgia, 'Times New Roman', serif; font-size:14px; color:#d8c4a3;">
                                <span style="color:#e6b85c; font-weight:bold;">Correo asociado:</span> {{CORREO}}
                              </td>
                            </tr>
                          </table>
                          <p style="margin:24px 0 0; font-family:Georgia, 'Times New Roman', serif; font-size:13px; color:#a89474; line-height:1.6;">
                            Te esperamos pronto en mesa o a domicilio.<br/>
                            <span style="color:#e6b85c; font-weight:bold;">Equipo Antojados</span>
                          </p>
                        </td>
                      </tr>
                      <tr>
                        <td style="background-color:#0f0b09; padding:14px 24px; text-align:center; border-top:1px solid #3d2e14; font-family:Georgia, 'Times New Roman', serif; font-size:11px; color:#857356; letter-spacing:1px;">
                          ANTOJADOS · EXPERIENCIA GASTRONÓMICA ARTESANAL
                        </td>
                      </tr>
                    </table>
                  </td>
                </tr>
              </table>
            </body>
            </html>
            """;

        String html = plantilla
                .replace("{{BANNER}}", URL_BANNER)
                .replace("{{NOMBRE}}", nombreCliente)
                .replace("{{CORREO}}", correoDestino);

        enviarCorreoLimpio(correoDestino, asunto, textoPlano, html);
    }

    /**
     * Construye la plantilla HTML con las credenciales de acceso asignadas al personal de salón.
     */
    private static void enviarBienvenidaMesero(String correoDestino, String nombreMesero, String contrasena) throws Exception {
        String asunto = "Habilitación de acceso en Antojados — " + nombreMesero;

        String textoPlano = "Hola " + nombreMesero + ",\n\n"
                + "Se ha habilitado tu perfil de Mesero en el sistema de Antojados.\n"
                + "Correo de acceso: " + correoDestino + "\n"
                + "Clave asignada: " + contrasena + "\n\n"
                + "Ingresa seleccionando el perfil Mesero en la aplicación.\n\n"
                + "Administración Antojados.";

        String plantilla = """
            <!DOCTYPE html>
            <html lang="es">
            <head><meta charset="UTF-8"></head>
            <body style="margin:0; padding:0; background-color:#0b0807;">
              <table role="presentation" width="100%" cellpadding="0" cellspacing="0" style="background-color:#0b0807; padding:32px 16px;">
                <tr>
                  <td align="center">
                    <table role="presentation" width="580" cellpadding="0" cellspacing="0" style="max-width:580px; width:100%; background-color:#16100d; border:1px solid #c99b42; border-radius:10px; overflow:hidden;">
                      <tr>
                        <td style="background-color:#120c0a; padding:22px 24px; text-align:center; border-bottom:1px solid #8c6928;">
                          <div style="font-family:Georgia, 'Times New Roman', serif; color:#e6b85c; font-size:28px; font-weight:bold; letter-spacing:4px;">ANTOJADOS</div>
                          <div style="font-family:Georgia, 'Times New Roman', serif; color:#cbb692; font-size:11px; letter-spacing:3px; margin-top:6px;">EQUIPO DE SERVICIO · PANEL OPERATIVO</div>
                        </td>
                      </tr>
                      <tr>
                        <td style="padding:0; background-color:#120c0a;">
                          <img src="{{BANNER}}" alt="Bienvenido al equipo Antojados" style="width:100%; height:auto; display:block; border:0;" />
                        </td>
                      </tr>
                      <tr>
                        <td style="padding:32px 30px; background-color:#16100d;">
                          <h2 style="margin:0 0 14px; font-family:Georgia, 'Times New Roman', serif; color:#e6b85c; font-size:22px; font-weight:normal;">
                            Bienvenido al equipo, {{NOMBRE}}
                          </h2>
                          <p style="margin:0 0 18px; font-family:Georgia, 'Times New Roman', serif; color:#eadcc5; font-size:15px; line-height:1.7;">
                            La administración ha activado tu perfil de <strong style="color:#e6b85c;">Mesero</strong> en <strong style="color:#e6b85c;">Antojados</strong>. Puedes iniciar sesión seleccionando el rol <em>Mesero</em> con los siguientes datos:
                          </p>
                          <table role="presentation" width="100%" cellpadding="0" cellspacing="0" style="background-color:#0f0b09; border:1px solid #6e521e; border-left:3px solid #e6b85c; border-radius:6px; margin:22px 0;">
                            <tr>
                              <td style="padding:16px 18px; font-family:Georgia, 'Times New Roman', serif; font-size:14px; color:#d8c4a3; line-height:1.8;">
                                <div><span style="color:#e6b85c; font-weight:bold;">Correo de acceso:</span> {{CORREO}}</div>
                                <div><span style="color:#e6b85c; font-weight:bold;">Clave asignada:</span> {{CLAVE}}</div>
                              </td>
                            </tr>
                          </table>
                          <p style="margin:24px 0 0; font-family:Georgia, 'Times New Roman', serif; font-size:13px; color:#a89474; line-height:1.6;">
                            Éxitos en tu jornada.<br/>
                            <span style="color:#e6b85c; font-weight:bold;">Administración Antojados</span>
                          </p>
                        </td>
                      </tr>
                      <tr>
                        <td style="background-color:#0f0b09; padding:14px 24px; text-align:center; border-top:1px solid #3d2e14; font-family:Georgia, 'Times New Roman', serif; font-size:11px; color:#857356; letter-spacing:1px;">
                          ANTOJADOS · EXPERIENCIA GASTRONÓMICA ARTESANAL
                        </td>
                      </tr>
                    </table>
                  </td>
                </tr>
              </table>
            </body>
            </html>
            """;

        String html = plantilla
                .replace("{{BANNER}}", URL_BANNER)
                .replace("{{NOMBRE}}", nombreMesero)
                .replace("{{CORREO}}", correoDestino)
                .replace("{{CLAVE}}", contrasena);

        enviarCorreoLimpio(correoDestino, asunto, textoPlano, html);
    }

    /**
     * Configura la sesión SMTP autenticada mediante STARTTLS (puerto 587) y ensambla un
     * mensaje {@code multipart/alternative} con codificación UTF-8 para evitar bloqueo por spam
     * y garantizar compatibilidad con clientes de correo que no renderizan HTML.
     */
    private static void enviarCorreoLimpio(String correoDestino, String asunto, String textoPlano, String html) throws Exception {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.ssl.trust", "smtp.gmail.com");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(CORREO_REMITENTE, CLAVE_APLICACION.replace(" ", ""));
            }
        });

        Message mensaje = new MimeMessage(session);
        mensaje.setFrom(new InternetAddress(CORREO_REMITENTE, "Antojados"));
        mensaje.setRecipients(Message.RecipientType.TO, InternetAddress.parse(correoDestino));
        mensaje.setSubject(asunto);
        mensaje.setSentDate(new Date());

        Multipart multipart = new MimeMultipart("alternative");

        MimeBodyPart parteTexto = new MimeBodyPart();
        parteTexto.setText(textoPlano, "UTF-8");
        multipart.addBodyPart(parteTexto);

        MimeBodyPart parteHtml = new MimeBodyPart();
        parteHtml.setContent(html, "text/html; charset=UTF-8");
        multipart.addBodyPart(parteHtml);

        mensaje.setContent(multipart);
        Transport.send(mensaje);
    }
}