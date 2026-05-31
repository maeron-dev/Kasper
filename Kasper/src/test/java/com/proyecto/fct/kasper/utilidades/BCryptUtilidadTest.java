package com.proyecto.fct.kasper.utilidades;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// Tests de BCryptUtilidad: pruebo que el hashing de contraseñas funciona bien
// tanto con valores correctos como con valores que no deberían colar.
public class BCryptUtilidadTest {

    @Test
    @DisplayName("Generar un hash devuelve algo")
    public void hashGeneradoNoEsNullNiVacio() {
        String hash = BCryptUtilidad.generarClaveHash("admin");
        assertNotNull(hash);
        assertFalse(hash.isEmpty());
    }

    @Test
    @DisplayName("El hash no es la contraseña original")
    public void hashEsDistintoDeLaContrasenaOriginal() {
        String hash = BCryptUtilidad.generarClaveHash("admin");
        assertNotEquals("admin", hash);
    }

    @Test
    @DisplayName("Si meto la contraseña correcta devuelve true")
    public void verificacionConContrasenaCorrectaEsTrue() {
        String hash = BCryptUtilidad.generarClaveHash("admin");
        assertTrue(BCryptUtilidad.comprobarClaveHash("admin", hash));
    }

    @Test
    @DisplayName("Si meto una contraseña distinta devuelve false")
    public void verificacionConContrasenaIncorrectaEsFalse() {
        String hash = BCryptUtilidad.generarClaveHash("admin");
        assertFalse(BCryptUtilidad.comprobarClaveHash("contrasenaIncorrecta", hash));
    }

    @Test
    @DisplayName("Dos hashes de la misma contraseña son distintos pero los dos valen")
    public void hashesDeLaMismaContrasenaSonDistintosPeroValidos() {
        String hash1 = BCryptUtilidad.generarClaveHash("admin");
        String hash2 = BCryptUtilidad.generarClaveHash("admin");
        assertNotEquals(hash1, hash2);
        assertTrue(BCryptUtilidad.comprobarClaveHash("admin", hash1));
        assertTrue(BCryptUtilidad.comprobarClaveHash("admin", hash2));
    }
}
