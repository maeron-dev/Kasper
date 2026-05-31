package com.proyecto.fct.kasper.servicios;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// Tests del ServicioBase: solo pruebo el método obtenerGeneros() porque es el único
// que no necesita conexión a la BD (los géneros están como lista en código).
// Uso ServicioUsuario para los tests porque ServicioBase es abstracta.
public class ServicioBaseTest {

    @Test
    @DisplayName("La lista de géneros no es null ni está vacía")
    public void listaDeGenerosNoEsNullNiVacia() {
        ServicioUsuario servicio = new ServicioUsuario(null);
        List<String> generos = servicio.obtenerGeneros();
        assertNotNull(generos);
        assertFalse(generos.isEmpty());
    }

    @Test
    @DisplayName("La lista de géneros tiene 6 elementos")
    public void listaDeGenerosTieneSeisElementos() {
        ServicioUsuario servicio = new ServicioUsuario(null);
        List<String> generos = servicio.obtenerGeneros();
        assertEquals(6, generos.size());
    }

    @Test
    @DisplayName("La lista de géneros tiene los géneros que toca")
    public void listaDeGenerosContieneLosGenerosEsperados() {
        ServicioUsuario servicio = new ServicioUsuario(null);
        List<String> generos = servicio.obtenerGeneros();
        assertTrue(generos.contains("Clasica"));
        assertTrue(generos.contains("Hip Hop"));
        assertTrue(generos.contains("Jazz"));
        assertTrue(generos.contains("Pop"));
        assertTrue(generos.contains("Reggaeton"));
        assertTrue(generos.contains("Rock"));
    }

    @Test
    @DisplayName("No se puede añadir un género a la lista porque es inmutable")
    public void noSePuedenAnadirGenerosALaLista() {
        ServicioUsuario servicio = new ServicioUsuario(null);
        List<String> generos = servicio.obtenerGeneros();
        assertThrows(UnsupportedOperationException.class, () -> generos.add("NuevoGenero"));
    }

    @Test
    @DisplayName("No se puede borrar un género de la lista porque es inmutable")
    public void noSePuedenEliminarGenerosDeLaLista() {
        ServicioUsuario servicio = new ServicioUsuario(null);
        List<String> generos = servicio.obtenerGeneros();
        assertThrows(UnsupportedOperationException.class, () -> generos.remove("Rock"));
    }
}
