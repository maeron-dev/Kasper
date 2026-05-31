package com.proyecto.fct.kasper;

import com.proyecto.fct.kasper.dao.ConexionBD;
import com.proyecto.fct.kasper.utilidades.AbrirVentanaUtilidad;
import com.proyecto.fct.kasper.utilidades.GestorTemasUtilidad;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Clase principal de Kasper que extiene Application de JavaFX.
 *
 * Es la encargada de inicializar lo que necesita la aplicación para poder
 * funcionar: la conexión a la base de datos y el gestor de temas. La conexión a
 * la BD también se encarga de crear las tablas y el usuario administrador por
 * defecto si es la primera vez que se arranca la aplicación. Después abre la
 * ventana de inicio de sesión, que es la primera pantalla que el usuario ve.
 */
public class App extends Application {

    private ConexionBD conexionBD;
    private GestorTemasUtilidad gestorTemas;

    /**
     * Método de arranque de JavaFX. Lo llama automáticamente cuando se ejecuta
     * launch() desde el main. Aquí inicializo la conexión a la BD y el gestor
     * de temas, y abro la ventana de login.
     *
     * El Stage que recibo por parámetro no lo uso porque cada ventana de la
     * aplicación crea su propio Stage para poder personalzar la barra superior
     * con mis botones de cerrar y minimizar.
     *
     * @param primaryStage Stage que JavaFX pasa por defecto (no lo uso).
     * @throws Exception si JavaFX no puede arrancar correctamente salta una
     * excepción.
     */
    @Override
    public void start(Stage primaryStage) throws Exception {

        conexionBD = new ConexionBD();
        gestorTemas = new GestorTemasUtilidad();

        if (conexionBD.realizarConexion()) {
            // Si la BD hace conexión, abro la ventana de login
            AbrirVentanaUtilidad.SESION.abrirSegunTipo(conexionBD, gestorTemas);

        } else {
            // Sin la BD no puedo arrancar, salgo con un código de error.
            System.err.println("Error al intentar conectar a la base de datos");
            System.exit(1);
        }

    }

    /**
     * Método main de Java que arranca la aplicación JavaFX llamando a launch().
     *
     * @param args argumentos de la línea de comandos (no lo uso)
     */
    public static void main(String[] args) {
        launch();
    }

}
