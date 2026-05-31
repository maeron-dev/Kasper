package com.proyecto.fct.kasper.utilidades;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// Tests del CopiarArchivosRutaUtilidad: solo pruebo los casos de eliminar con rutas malas
// porque copiar y seleccionar archivos hace falta un FileChooser de JavaFX abierto.
public class CopiarArchivosRutaUtilidadTest {

    @Test
    @DisplayName("Eliminar con ruta null devuelve false sin fallar")
    public void eliminarConRutaNullDevuelveFalse() {
        CopiarArchivosRutaUtilidad util = new CopiarArchivosRutaUtilidad();
        assertFalse(util.eliminarArchivoCancion(null));
    }

    @Test
    @DisplayName("Eliminar con ruta vacía devuelve false sin fallar")
    public void eliminarConRutaVaciaDevuelveFalse() {
        CopiarArchivosRutaUtilidad util = new CopiarArchivosRutaUtilidad();
        assertFalse(util.eliminarArchivoCancion(""));
    }

    @Test
    @DisplayName("Eliminar un archivo que no existe devuelve false")
    public void eliminarArchivoInexistenteDevuelveFalse() {
        CopiarArchivosRutaUtilidad util = new CopiarArchivosRutaUtilidad();
        assertFalse(util.eliminarArchivoCancion("C:/ruta/que/no/existe/archivo.mp3"));
    }

    @Test
    @DisplayName("Copiar canción sin haber seleccionado antes devuelve null")
    public void copiarCancionSinSeleccionarDevuelveNull() {
        CopiarArchivosRutaUtilidad util = new CopiarArchivosRutaUtilidad();
        assertNull(util.copiarArchivoCancion());
    }

    @Test
    @DisplayName("Copiar imagen sin haber seleccionado antes devuelve null")
    public void copiarImagenSinSeleccionarDevuelveNull() {
        CopiarArchivosRutaUtilidad util = new CopiarArchivosRutaUtilidad();
        assertNull(util.copiarImagen());
    }
}
