package com.proyecto.fct.kasper.utilidades;

import javafx.scene.Scene;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Properties;

/**
 * Gestor del tema visual de la aplicación (claro y oscuro).
 *
 * Guarda en memoria una lista con todas las escenas abiertas para poder
 * cambiarles el CSS a todas a la vez cuando el usuario alterna el tema. El
 * estado del tema (claro u oscuro) se guarda en el archivo config.properties
 * dentro de la carpeta del usuario, así que se mantiene entre sesiones: cuando
 * el usuario cierra la app y la vuelve a abrir, ve el mismo tema que tenía la
 * última vez.
 */
public class GestorTemasUtilidad {

    private boolean estaEnOscuro = false; // aquí guardo el estado actual del tema
    private List<Scene> escenas = new ArrayList<>(); // es una lista de todas las ventanas abiertas para aplicarles a todas el tema
    // config.properties se guarda en C:\Users\<nombre>\Kasper\ para que siempre se encuentre
    private static final String RUTA_CONFIG = System.getProperty("user.home") + "/Kasper/config.properties";

    /**
     * Constructor: al crear el gestor lo primero que hace es leer el archivo
     * config.properties para cargar el tema que tenía el usuario la última vez.
     * Si no existe el archivo, se queda con el tema claro por defecto.
     */
    public GestorTemasUtilidad() {
        cargarConfiguracion();
    }

    /**
     * Registra una nueva escena en el gestor y le aplica el tema actual. Se
     * llama cada vez que se abre una ventana nueva para que el gestor pueda
     * cambiarle el CSS cuando el usuario alterne el tema.
     *
     * @param scene la escena que se quiere registrar
     */
    public void registrarEscena(Scene scene) {
        escenas.add(scene);
        aplicarTema(scene);
    }

    /**
     * Limpia la lista de escenas registradas. Se llama al cerrar sesión para no
     * acumular referencias a ventanas que ya no existen.
     */
    public void limpiarEscenas() {
        escenas.clear();
    }

    /**
     * Alterna el tema entre claro y oscuro. Repinta todas las escenas
     * registradas con el nuevo CSS y guarda el estado en disco para que
     * persista entre sesiones.
     *
     * @return true si todo fue bien, false si el cambio se aplicó visualmente
     * pero NO se pudo guardar en el archivo de configuración
     */
    public boolean alternarTema() {
        // Si ahora mismo está en oscuro, lo paso a claro
        if (estaEnOscuro) {
            estaEnOscuro = false;
        } // Si ahora mismo está en claro, lo paso a oscuro
        else {
            estaEnOscuro = true;
        }

        for (Scene scene : escenas) {
            aplicarTema(scene);
        }
        return guardarConfiguracion();
    }

    /**
     * Indica si el tema actual es el oscuro.
     *
     * @return true si está en tema oscuro, false si está en claro
     */
    public boolean estaEnOscuro() {
        return estaEnOscuro;
    }

    /**
     * Limpia los estilos actuales de una ventana y aplica el CSS
     * correspondiente al tema actual (claro.css u oscuro.css).
     *
     * @param scene la escena a la que aplicar el tema
     */
    private void aplicarTema(Scene scene) {
        scene.getStylesheets().clear();
        if (estaEnOscuro) {
            scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/css/oscuro.css")).toExternalForm());
        } else {
            scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/css/claro.css")).toExternalForm());
        }
    }

    /**
     * Escribe el tema actual en config.properties para que se mantenga al
     * cerrar la aplicación. Si la carpeta no existe la crea. Si hay cualquier
     * error de IO o permisos, devuelve false sin romper la aplicación.
     *
     * @return true si se guardó correctamente, false si hubo error
     */
    private boolean guardarConfiguracion() {
        try {
            // Crea la carpeta Kasper en el directorio del usuario si aún no existe
            File carpeta = new File(RUTA_CONFIG).getParentFile();
            if (!carpeta.exists() && !carpeta.mkdirs()) {
                System.err.println("No se pudo crear la carpeta de configuracion: " + carpeta);
                return false;
            }
            Properties props = new Properties();
            if (estaEnOscuro) {
                props.setProperty("tema", "oscuro");
            } else {
                props.setProperty("tema", "claro");
            }
            try (FileOutputStream fos = new FileOutputStream(RUTA_CONFIG)) {
                props.store(fos, null);
            }
            return true;
        } catch (IOException ex) {
            System.err.println("Error al guardar la configuracion: " + ex.getMessage());
            return false;
        }
    }

    /**
     * Lee config.properties si existe y carga el tema guardado. Si el archivo
     * no existe o está corrupto, no hace nada y se queda con el tema claro por
     * defecto, garantizando que la aplicación siempre pueda arrancar.
     */
    private void cargarConfiguracion() {
        try {
            File archivo = new File(RUTA_CONFIG);
            if (archivo.exists()) {
                Properties props = new Properties();
                try (FileInputStream fis = new FileInputStream(archivo)) {
                    props.load(fis);
                }
                estaEnOscuro = "oscuro".equals(props.getProperty("tema"));
            }
        } catch (Exception ex) {
            // Captura cualquier excepción (IOException, IllegalArgumentException por archivo corrupto, etc.)
            // para garantizar que la app arranca aunque el archivo esté dañado.
            // estaEnOscuro se queda en false (claro por defecto).
            System.err.println("Error al cargar la configuracion: " + ex.getMessage());
        }
    }

}
