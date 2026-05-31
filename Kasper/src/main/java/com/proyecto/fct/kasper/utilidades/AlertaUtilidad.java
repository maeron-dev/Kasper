package com.proyecto.fct.kasper.utilidades;

import javafx.scene.control.Alert;
import javafx.stage.Stage;

/**
 * Utilidad para mostrar alertas (diálogos emergentes) en la aplicación.
 *
 * Centraliza los tres tipos de alertas que usa la app: error, éxito
 * (información) y aviso (warning). A todas las alertas se les aplica el CSS de
 * la ventana padre para que se vean en modo claro u oscuro como el resto de la
 * aplicación.
 *
 * Esta clase es estática (no se instancia) porque solo expone funciones de
 * utilidad.
 */
public class AlertaUtilidad {

    /**
     * Constructor privado para impedir que se instancie esta clase de utilidad.
     */
    private AlertaUtilidad() {
    }

    /**
     * Muestra una alerta de tipo ERROR.
     *
     * @param titulo texto de la barra de título de la alerta
     * @param mensaje mensaje principal que se muestra al usuario
     * @param stage ventana padre de la alerta (se usa para heredar su CSS)
     */
    public static void error(String titulo, String mensaje, Stage stage) {
        mostrarAlerta(Alert.AlertType.ERROR, titulo, mensaje, stage);
    }

    /**
     * Muestra una alerta de tipo INFORMACIÓN, para confirmar que algo ha ido
     * bien.
     *
     * @param titulo texto de la barra de título de la alerta
     * @param mensaje mensaje principal que se muestra al usuario
     * @param stage ventana padre de la alerta (se usa para heredar su CSS)
     */
    public static void exito(String titulo, String mensaje, Stage stage) {
        mostrarAlerta(Alert.AlertType.INFORMATION, titulo, mensaje, stage);
    }

    /**
     * Muestra una alerta de tipo AVISO (warning), para situaciones que no son
     * un error pero requieren atención del usuario.
     *
     * @param titulo texto de la barra de título de la alerta
     * @param mensaje mensaje principal que se muestra al usuario
     * @param stage ventana padre de la alerta (se usa para heredar su CSS)
     */
    public static void aviso(String titulo, String mensaje, Stage stage) {
        mostrarAlerta(Alert.AlertType.WARNING, titulo, mensaje, stage);
    }

    /**
     * Construye la alerta concreta y le aplica los estilos CSS de la ventana
     * padre, para que se vea en modo claro u oscuro como el resto de la
     * aplicación. Es el método interno al que delegan los tres métodos
     * públicos.
     *
     * @param tipo tipo de alerta (ERROR, INFORMATION, WARNING)
     * @param titulo texto de la barra de título
     * @param mensaje mensaje principal
     * @param stage ventana padre (se usa para heredar el CSS activo)
     */
    private static void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje, Stage stage) {
        Alert alert = new Alert(tipo);
        alert.initOwner(stage);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);

        // Copiamos los stylesheets de la ventana padre a la ventana de la alerta
        // para que las reglas .dialog-pane del CSS activo (claro/oscuro) se apliquen.
        if (stage != null && stage.getScene() != null) {
            alert.getDialogPane().getStylesheets().addAll(stage.getScene().getStylesheets());
        }

        alert.showAndWait();
    }

}
