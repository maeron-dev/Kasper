package com.proyecto.fct.kasper.utilidades;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// Tests del ReproductorUtilidad: solo pruebo los casos de entrada mala
// porque para reproducir de verdad hace falta un MediaPlayer y un MP3.
public class ReproductorUtilidadTest {

    @Test
    @DisplayName("Reproducir con ruta null devuelve false sin fallar")
    public void reproducirConRutaNullDevuelveFalse() {
        ReproductorUtilidad reproductor = new ReproductorUtilidad();
        assertFalse(reproductor.reproducir(null));
    }

    @Test
    @DisplayName("Reproducir con ruta vacía devuelve false sin fallar")
    public void reproducirConRutaVaciaDevuelveFalse() {
        ReproductorUtilidad reproductor = new ReproductorUtilidad();
        assertFalse(reproductor.reproducir(""));
    }

    @Test
    @DisplayName("Reproducir un archivo que no existe devuelve false")
    public void reproducirArchivoInexistenteDevuelveFalse() {
        ReproductorUtilidad reproductor = new ReproductorUtilidad();
        assertFalse(reproductor.reproducir("C:/ruta/que/no/existe/cancion.mp3"));
    }

    @Test
    @DisplayName("Al crear el reproductor el MediaPlayer es null")
    public void mediaPlayerInicialEsNull() {
        ReproductorUtilidad reproductor = new ReproductorUtilidad();
        assertNull(reproductor.getMediaPlayer());
    }

    @Test
    @DisplayName("Parar o pausar sin haber reproducido nada no falla")
    public void parPausaSinReproducirNoLanzaExcepcion() {
        ReproductorUtilidad reproductor = new ReproductorUtilidad();
        assertDoesNotThrow(() -> reproductor.parar());
        assertDoesNotThrow(() -> reproductor.pausarReanudar());
    }
}
