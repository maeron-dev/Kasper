package com.proyecto.fct.kasper.utilidades;

import javafx.scene.control.PasswordField;
import javafx.scene.control.skin.TextFieldSkin;

/**
 * Skin personalizado para los campos PasswordField, que sustituye los círculos
 * gigantes que JavaFX pinta por defecto por puntos más pequeños y elegantes.
 *
 * El skin se aplica automáticamente desde el CSS mediante "-fx-skin" en la
 * regla .password-field. Hereda de TextFieldSkin (el skin del TextField normal)
 * y remplaza maskText() para devolver el carácter "•" en lugar de los círculos
 * gigantes por defecto.
 */
public class SkinContrasenaUtilidad extends TextFieldSkin {

    private static final String punto = "•";

    /**
     * Crea el skin para un PasswordField concreto. JavaFX llama a este
     * constructor automáticamente cuando ve la regla -fx-skin del CSS.
     *
     * @param passwordField el campo de contraseña al que se le aplica el skin
     */
    public SkinContrasenaUtilidad(PasswordField passwordField) {
        super(passwordField);
    }

    /**
     * Devuelve el texto que se va a pintar en pantalla en vez del texto real.
     * En este caso, devuelve tantos puntos pequeños "•" como caracteres tenga
     * la contraseña, ocultando lo que el usuario está escribiendo.
     *
     * @param text el texto real introducido por el usuario
     * @return una cadena de puntos del mismo largo que el texto
     */
    @Override
    protected String maskText(String text) {
        return punto.repeat(text.length());
    }

    // Referencia https://stackoverflow.com/questions/76628789/password-field-circles-very-large
}
