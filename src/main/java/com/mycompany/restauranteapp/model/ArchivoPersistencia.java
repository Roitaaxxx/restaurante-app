package com.mycompany.restauranteapp.model;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * @author johan
 */
public class ArchivoPersistencia {

    public static final String RUTA_POR_DEFECTO = "datos_restaurante.dat";
    private final String rutaDatos;

    public ArchivoPersistencia() {
        this(RUTA_POR_DEFECTO);
    }

    public ArchivoPersistencia(String rutaDatos) {
        this.rutaDatos = (rutaDatos == null || rutaDatos.isBlank()) ? RUTA_POR_DEFECTO : rutaDatos;
    }

    public void guardarDatos(Restaurante r) {
        if (r == null) return;

        try {
            Path destino = Paths.get(rutaDatos).toAbsolutePath();
            if (destino.getParent() != null) {
                Files.createDirectories(destino.getParent());
            }

            Path temporal = Paths.get(destino.toString() + ".tmp");
            Path respaldo = Paths.get(destino.toString() + ".bak");

            // 1. Escribir primero en archivo temporal para no corromper el principal si algo falla
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(temporal.toFile()))) {
                oos.writeObject(r);
                oos.flush();
            }

            // 2. Respaldar el archivo válido anterior antes de reemplazarlo
            if (Files.exists(destino) && Files.size(destino) > 0) {
                Files.copy(destino, respaldo, StandardCopyOption.REPLACE_EXISTING);
            }

            // 3. Reemplazar el archivo principal
            Files.move(temporal, destino, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("Datos guardados correctamente en: " + destino);

        } catch (IOException e) {
            System.err.println("Error al guardar datos: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public Restaurante cargarDatos() {
        Path principal = Paths.get(rutaDatos).toAbsolutePath();
        Restaurante r = intentarLeer(principal);
        if (r != null) {
            return r;
        }

        // Si el principal falla o no existe, intentar recuperar desde el respaldo (.bak)
        Path respaldo = Paths.get(principal.toString() + ".bak");
        if (Files.exists(respaldo)) {
            System.out.println("Recuperando datos desde el respaldo automático...");
            return intentarLeer(respaldo);
        }

        return null;
    }

    private Restaurante intentarLeer(Path archivoPath) {
        if (archivoPath == null || !Files.exists(archivoPath)) {
            return null;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(archivoPath.toFile()))) {
            Restaurante restaurante = (Restaurante) ois.readObject();
            System.out.println("Datos cargados correctamente desde: " + archivoPath);
            return restaurante;
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("No se pudo leer " + archivoPath + ": " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    public boolean existeArchivo() {
        File archivo = new File(rutaDatos);
        File respaldo = new File(rutaDatos + ".bak");
        return (archivo.exists() && !archivo.isDirectory())
                || (respaldo.exists() && !respaldo.isDirectory());
    }
}