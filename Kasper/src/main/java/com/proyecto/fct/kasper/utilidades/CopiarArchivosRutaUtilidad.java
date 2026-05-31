package com.proyecto.fct.kasper.utilidades;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

/**
 * Utilidad para seleccionar y copiar archivos (canciones e imágenes) al directorio
 * del usuario, y para eliminar archivos del disco.
 *
 * La aplicación guarda los archivos en C:\Users\nombre_usuario\Kasper\ dentro
 * de subcarpetas (canciones/ e imagenes/). Esta clase abre los FileChooser de JavaFX
 * con los filtros adecuados y se encarga de las operaciones de copia y borrado,
 * gestionando los errores de IO sin romper la aplicación.
 *
 * El método cambiarFotoPerfilEnDisco hace una copia "segura": primero copia la nueva
 * foto y solo si va bien borra la anterior, para que el usuario nunca se quede sin foto.
 */
public class CopiarArchivosRutaUtilidad {

    // Carpeta base en el directorio del usuario: C:\Users\<nombre>\Kasper\
    private static final Path CARPETA_BASE = Paths.get(System.getProperty("user.home"), "Kasper");
    private final Path CARPETA_DESTINO = CARPETA_BASE.resolve("canciones");
    private final Path CARPETA_DESTINO_IMAGENES = CARPETA_BASE.resolve("imagenes");
    private FileChooser archivoElegido;
    private File archivoSeleccionado;
    private File imagenSeleccionada;

    /**
     * Abre el FileChooser para que el usuario seleccione un archivo MP3.
     * El archivo seleccionado queda guardado internamente para que luego pueda
     * copiarlo con copiarArchivoCancion().
     *
     * @param stage ventana padre del diálogo del FileChooser
     * @return la ruta absoluta al archivo seleccionado, o null si el usuario canceló
     */
    public String seleccionarArchivoCancion(Stage stage) {
        archivoElegido = new FileChooser();
        archivoElegido.setTitle("Selecciona un archivo");
        archivoElegido.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Archivos de Audio", "*.mp3"));

        archivoSeleccionado = archivoElegido.showOpenDialog(stage);

        String ruta = null;
        if (archivoSeleccionado != null) {
            ruta = archivoSeleccionado.getAbsolutePath();
        }
        return ruta;
    }

    /**
     * Copia el archivo de canción seleccionado a la carpeta canciones/ del usuario.
     * Si la carpeta destino no existe la crea, y si el archivo ya estaba copiado
     * no hace nada (devuelve null para indicar que no se copió).
     *
     * @return la ruta absoluta del fichero copiado, o null si ya existía o hubo error
     */
    public String copiarArchivoCancion() {
        String resultado = null;

        if (archivoSeleccionado != null) {
            try {
                if (!Files.exists(CARPETA_DESTINO)) {
                    Files.createDirectories(CARPETA_DESTINO);
                }

                String nombreArchivo = archivoSeleccionado.getName();
                Path rutaDestino = CARPETA_DESTINO.resolve(nombreArchivo);

                if (!Files.exists(rutaDestino)) {
                    Files.copy(archivoSeleccionado.toPath(), rutaDestino);
                    resultado = rutaDestino.toAbsolutePath().toString();
                }
                // si rutaDestino ya existe, resultado se queda en null
            } catch (IOException ex) {
                System.err.println("Error al copiar el archivo: " + ex.getMessage());
            }
        }

        return resultado;
    }

    /**
     * Elimina un archivo del disco dada su ruta absoluta. Aunque el nombre dice
     * "Cancion", sirve para borrar cualquier archivo (también se usa para fotos
     * de perfil al eliminar usuarios o cambiar la foto).
     *
     * @param ruta ruta absoluta al archivo que se quiere borrar
     * @return true solo si el archivo existía y se borró, false en cualquier otro caso
     */
    public boolean eliminarArchivoCancion(String ruta) {
        boolean borrado = false;

        if (ruta != null && !ruta.isEmpty()) {
            try {
                borrado = Files.deleteIfExists(Paths.get(ruta));
                if (!borrado) {
                    System.err.println("El archivo no existía en disco: " + ruta);
                }
            } catch (IOException ex) {
                System.err.println("Error al eliminar el archivo: " + ex.getMessage());
            }
        }

        return borrado;
    }

    /**
     * Abre el FileChooser para que el usuario seleccione una imagen (PNG, JPG, JPEG o WEBP).
     *
     * @param stage ventana padre del diálogo del FileChooser
     * @return la ruta absoluta a la imagen seleccionada, o null si el usuario canceló
     */
    public String seleccionarImagen(Stage stage) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Selecciona una imagen");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imágenes", "*.png", "*.jpg", "*.jpeg", "*.webp"));
        imagenSeleccionada = chooser.showOpenDialog(stage);

        String ruta = null;
        if (imagenSeleccionada != null) {
            ruta = imagenSeleccionada.getAbsolutePath();
        }
        return ruta;
    }

    /**
     * Copia la imagen seleccionada a la carpeta imagenes/ del usuario.
     * Si la carpeta destino no existe la crea, y si la imagen ya estaba copiada
     * no hace nada.
     *
     * @return la ruta absoluta del fichero copiado, o null si ya existía o hubo error
     */
    public String copiarImagen() {
        String resultado = null;

        if (imagenSeleccionada != null) {
            try {
                if (!Files.exists(CARPETA_DESTINO_IMAGENES)) {
                    Files.createDirectories(CARPETA_DESTINO_IMAGENES);
                }

                String nombreArchivo = imagenSeleccionada.getName();
                Path rutaDestino = CARPETA_DESTINO_IMAGENES.resolve(nombreArchivo);

                if (!Files.exists(rutaDestino)) {
                    Files.copy(imagenSeleccionada.toPath(), rutaDestino);
                    resultado = rutaDestino.toAbsolutePath().toString();
                }
                // si rutaDestino ya existe, resultado se queda en null
            } catch (IOException ex) {
                System.err.println("Error al copiar la imagen: " + ex.getMessage());
            }
        }

        return resultado;
    }

    /**
     * Gestiona el cambio de foto de perfil de un usuario de forma segura: primero
     * copia la nueva foto al disco y SOLO si la copia va bien borra la anterior.
     * Así, si la nueva imagen tiene un nombre que ya existe (o si la copia falla),
     * la foto antigua sigue intacta y el usuario no se queda sin foto.
     *
     * @param stage              ventana padre del diálogo del FileChooser
     * @param rutaFotoAnterior   ruta a la foto que se va a sustituir (puede ser null)
     * @return la ruta absoluta de la nueva foto, o null si el usuario canceló,
     *         la imagen nueva ya existía o hubo un error de IO
     */
    public String cambiarFotoPerfilEnDisco(Stage stage, String rutaFotoAnterior) {
        String resultado = null;

        // Abre el selector de imagen
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Selecciona tu foto de perfil");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imágenes", "*.png", "*.jpg", "*.jpeg", "*.webp"));
        File imagenNueva = chooser.showOpenDialog(stage);

        if (imagenNueva != null) {
            try {
                if (!Files.exists(CARPETA_DESTINO_IMAGENES)) {
                    Files.createDirectories(CARPETA_DESTINO_IMAGENES);
                }

                String nombreArchivo = imagenNueva.getName();
                Path rutaDestino = CARPETA_DESTINO_IMAGENES.resolve(nombreArchivo);

                // 1. Comprobamos PRIMERO que el destino está libre, ANTES de tocar la foto anterior
                if (!Files.exists(rutaDestino)) {
                    // 2. Copiamos la nueva
                    Files.copy(imagenNueva.toPath(), rutaDestino);

                    // 3. Solo ahora borramos la foto anterior, porque ya tenemos la nueva
                    if (rutaFotoAnterior != null && !rutaFotoAnterior.isEmpty()) {
                        eliminarArchivoCancion(rutaFotoAnterior);
                    }

                    resultado = rutaDestino.toAbsolutePath().toString();
                }
                // si rutaDestino ya existe, resultado se queda en null y la foto anterior sigue intacta
            } catch (IOException ex) {
                System.err.println("Error al cambiar la foto de perfil: " + ex.getMessage());
            }
        }

        return resultado;
    }
}
