package com.proyecto.fct.kasper.utilidades;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import java.io.File;

/**
 * Utilidad que encapsula la reproducción de canciones MP3 con la API JavaFX
 * Media.
 *
 * Cada instancia guarda un único MediaPlayer activo. Cuando se reproduce una
 * nueva canción, primero se para la anterior. La utilidad gestiona los errores
 * comunes (ruta nula, archivo inexistente, formato corrupto) sin que la
 * aplicación se rompa, devolviendo simplemente false en esos casos.
 */
public class ReproductorUtilidad {

    private MediaPlayer mediaPlayer;

    /**
     * Reproduce la canción de la ruta indicada. Si había una canción
     * reproduciéndose la para primero. Maneja correctamente las rutas nulas,
     * vacías o inválidas devolviendo false sin romper la aplicación.
     *
     * @param ruta ruta absoluta al archivo MP3 que se quiere reproducir
     * @return true si pudo arrancar la reproducción, false si hubo cualquier
     * problema
     */
    public boolean reproducir(String ruta) {
        if (ruta == null || ruta.isEmpty()) {
            return false;
        }

        if (mediaPlayer != null) {
            mediaPlayer.stop();
        }

        File archivo = new File(ruta);
        if (!archivo.exists()) {
            System.err.println("El archivo de audio no existe: " + ruta);
            mediaPlayer = null;
            return false;
        }

        try {
            Media media = new Media(archivo.toURI().toString());
            mediaPlayer = new MediaPlayer(media);
            // Listener para errores del archivo (corrupto o que no se pueda leer)
            mediaPlayer.setOnError(()
                    -> System.err.println("Error reproduciendo " + ruta + ": " + mediaPlayer.getError())
            );
            mediaPlayer.play();
            return true;
        } catch (Exception ex) {
            System.err.println("No se pudo cargar el archivo de audio: " + ex.getMessage());
            mediaPlayer = null;
            return false;
        }
    }

    /**
     * Para la reproducción actual. Si no hay nada reproduciéndose, no hace
     * nada.
     */
    public void parar() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
        }
    }

    /**
     * Alterna entre reproducir y pausar la canción actual. Si está sonando la
     * pausa, y si está pausada la reanuda. Si no hay canción cargada, no hace
     * nada.
     */
    public void pausarReanudar() {
        if (mediaPlayer != null) {
            if (mediaPlayer.getStatus() == MediaPlayer.Status.PLAYING) {
                mediaPlayer.pause();
            } else {
                mediaPlayer.play();
            }
        }
    }

    /**
     * Devuelve el MediaPlayer interno, para que los controladores puedan
     * acceder a propiedades como la duración total, el tiempo actual o el
     * volumen.
     *
     * @return el MediaPlayer activo, o null si todavía no se ha llamado a
     * reproducir
     */
    public MediaPlayer getMediaPlayer() {
        return mediaPlayer;
    }

}
