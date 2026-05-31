package com.proyecto.fct.kasper.utilidades;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// Tests del GestorTemasUtilidad: pruebo el cambio de tema y la consulta del estado.
// Lo de aplicar el CSS a las ventanas no lo pruebo aquí porque haría falta un Stage de JavaFX.
public class GestorTemasUtilidadTest {

    @Test
    @DisplayName("Alternar el tema cambia el estado al contrario")
    public void alternarTemaCambiaElEstado() {
        GestorTemasUtilidad gestor = new GestorTemasUtilidad();
        boolean estadoInicial = gestor.estaEnOscuro();
        gestor.alternarTema();
        boolean estadoTrasAlternar = gestor.estaEnOscuro();
        assertNotEquals(estadoInicial, estadoTrasAlternar);
    }

    @Test
    @DisplayName("Si alterno dos veces vuelve a como estaba")
    public void alternarDosVecesVuelveAlEstadoInicial() {
        GestorTemasUtilidad gestor = new GestorTemasUtilidad();
        boolean estadoInicial = gestor.estaEnOscuro();
        gestor.alternarTema();
        gestor.alternarTema();
        assertEquals(estadoInicial, gestor.estaEnOscuro());
    }

    @Test
    @DisplayName("Limpiar escenas cuando no hay ninguna no falla")
    public void limpiarEscenasVaciasNoLanzaExcepcion() {
        GestorTemasUtilidad gestor = new GestorTemasUtilidad();
        assertDoesNotThrow(() -> gestor.limpiarEscenas());
    }
}
