package com.proyecto.fct.kasper;

/**
 * Punto de entrada del JAR / ejecutable de Kasper.
 *
 * He creado esta clase para poder empaquetar la aplicación como un .exe con
 * jpackage. Cuando la clase principal extiende Application (como hace App), el
 * JAR ejecutable no arranca por su cuenta y da el error "JavaFX runtime
 * components are missing". Por eso uso Launcher como clase principal del JAR:
 * como no extiende Application, la JVM la lanza sin quejarse y desde aquí llamo
 * al main de App, que es la que realmente inicia JavaFX.
 *
 * Esta clase no se usa cuando ejecuto la app desde el IDE (NetBeans arranca App
 * directamente). Solo es necesaria para el JAR y el .exe.
 */
public class Launcher {

    /**
     * Punto de entrada del JAR. Llama al main de App para arrancar JavaFX.
     *
     * @param args argumentos de la línea de comandos (no se usan)
     */
    public static void main(String[] args) {
        App.main(args);
    }
}
