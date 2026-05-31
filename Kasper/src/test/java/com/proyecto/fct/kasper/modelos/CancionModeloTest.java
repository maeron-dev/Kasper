package com.proyecto.fct.kasper.modelos;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// Tests del modelo CancionModelo: pruebo los dos constructores (con y sin favorito),
// los getters/setters y cómo se comporta la BooleanProperty del favorito.
public class CancionModeloTest {

    @Test
    @DisplayName("Crear una canción sin favorito la deja en false por defecto")
    public void cancionSinFavoritoPorDefectoEsFalse() {
        CancionModelo cancion = new CancionModelo(1, "Bohemian Rhapsody", "Queen", "Rock", "C:/cancion.mp3", "C:/portada.png");
        assertFalse(cancion.isFavorito());
    }

    @Test
    @DisplayName("Crear una canción sin favorito guarda bien los campos")
    public void constructorSinFavoritoAsignaCampos() {
        CancionModelo cancion = new CancionModelo(5, "Imagine", "John Lennon", "Pop", "C:/imagine.mp3", "C:/imagine.png");
        assertEquals(5, cancion.getIdCancion());
        assertEquals("Imagine", cancion.getNombre());
        assertEquals("John Lennon", cancion.getArtista());
        assertEquals("Pop", cancion.getGenero());
        assertEquals("C:/imagine.mp3", cancion.getRutaCancion());
        assertEquals("C:/imagine.png", cancion.getRutaImagen());
    }

    @Test
    @DisplayName("Crear una canción marcada como favorita la deja marcada")
    public void crearCancionComoFavoritaLaMarcaTrue() {
        CancionModelo cancion = new CancionModelo(2, "Yesterday", "The Beatles", "Pop", "C:/yesterday.mp3", null, true);
        assertTrue(cancion.isFavorito());
    }

    @Test
    @DisplayName("Crear una canción no marcada como favorita la deja sin marcar")
    public void crearCancionNoFavoritaLaDejaFalse() {
        CancionModelo cancion = new CancionModelo(3, "Hey Jude", "The Beatles", "Pop", "C:/heyjude.mp3", null, false);
        assertFalse(cancion.isFavorito());
    }

    @Test
    @DisplayName("La propiedad del favorito no es null (se usa para que los checkboxes funcionen)")
    public void favoritoPropertyNuncaEsNull() {
        CancionModelo cancion = new CancionModelo(1, "Test", "Artista", "Rock", "C:/test.mp3", null);
        assertNotNull(cancion.favoritoProperty());
    }

    @Test
    @DisplayName("Cambiar el estado del favorito funciona bien")
    public void setFavoritoCambiaElEstado() {
        CancionModelo cancion = new CancionModelo(1, "Test", "Artista", "Rock", "C:/test.mp3", null);
        assertFalse(cancion.isFavorito());
        cancion.setFavorito(true);
        assertTrue(cancion.isFavorito());
        cancion.setFavorito(false);
        assertFalse(cancion.isFavorito());
    }

    @Test
    @DisplayName("Los métodos para cambiar los campos de la canción funcionan bien")
    public void settersCambianLosCampos() {
        CancionModelo cancion = new CancionModelo(1, "Original", "OrigArtista", "Rock", "C:/orig.mp3", "C:/orig.png");

        cancion.setIdCancion(99);
        cancion.setNombre("Nuevo");
        cancion.setArtista("NuevoArtista");
        cancion.setGenero("Pop");
        cancion.setRutaCancion("C:/nuevo.mp3");
        cancion.setRutaImagen("C:/nuevo.png");

        assertEquals(99, cancion.getIdCancion());
        assertEquals("Nuevo", cancion.getNombre());
        assertEquals("NuevoArtista", cancion.getArtista());
        assertEquals("Pop", cancion.getGenero());
        assertEquals("C:/nuevo.mp3", cancion.getRutaCancion());
        assertEquals("C:/nuevo.png", cancion.getRutaImagen());
    }

    @Test
    @DisplayName("El género y la imagen pueden ser null (son opcionales)")
    public void generoEImagenPuedenSerNull() {
        CancionModelo cancion = new CancionModelo(1, "Test", "Artista", null, "C:/test.mp3", null);
        assertNull(cancion.getGenero());
        assertNull(cancion.getRutaImagen());
    }
}
