package com.proyecto.fct.kasper.utilidades;

import javafx.scene.layout.Pane;
import javafx.stage.Stage;

/**
 * Utilidad para permitir arrastrar ventanas que no tienen decoración (barra del sistema).
 *
 * Como en Kasper todas las ventanas usan StageStyle.UNDECORATED (sin barra del
 * sistema operativo), sin esta utilidad no se podrían mover por la pantalla.
 * Esta clase añade los listeners de ratón necesarios al panel raíz de la ventana
 * para que arrastrando con el ratón se mueva el Stage.
 */
public class ArrastrarVentanasUtilidad {

    /**
     * Constructor privado para impedir que se instancie esta clase de utilidad.
     */
    private ArrastrarVentanasUtilidad() {}

    /**
     * Hace que un Pane se pueda arrastrar y, al arrastrarlo, mueva el Stage entero.
     * Guarda la posición del ratón al pulsar y, al arrastrar, recoloca la ventana
     * manteniendo el desplazamiento relativo del ratón.
     *
     * @param pane  el panel sobre el que se podrá hacer click y arrastrar
     * @param stage la ventana que se moverá al arrastrar el panel
     */
    public static void arrastrarVentana(Pane pane, Stage stage) {
        final double[] posicion = new double[2]; // Array para guardar 2 posiciones, X/Y

        pane.setOnMousePressed(event -> {
            posicion[0] = event.getSceneX();
            posicion[1] = event.getSceneY();
        });

        pane.setOnMouseDragged(event -> {
            stage.setX(event.getScreenX() - posicion[0]);
            stage.setY(event.getScreenY() - posicion[1]);
        });

    }
}
