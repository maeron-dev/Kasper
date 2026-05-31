package com.proyecto.fct.kasper.utilidades;

import com.proyecto.fct.kasper.controladores.AdministradorControlador;
import com.proyecto.fct.kasper.controladores.RegistroControlador;
import com.proyecto.fct.kasper.controladores.SesionControlador;
import com.proyecto.fct.kasper.controladores.UsuarioControlador;
import com.proyecto.fct.kasper.dao.ConexionBD;
import com.proyecto.fct.kasper.modelos.UsuarioModelo;

import java.io.IOException;
import java.util.Objects;

import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

/**
 * Utilidad enum que centraliza la apertura de todas las ventanas de la aplicación.
 *
 * Cada valor del enum (SESION, REGISTRO, USUARIO, ADMINISTRADOR) lleva asociada
 * la ruta de su archivo FXML. El método abrirSegunTipo() carga el FXML, crea el
 * Stage, le pone el icono, registra la escena en el gestor de temas e inyecta
 * las dependencias en el controlador correspondiente.
 *
 * Gracias a este enum, abrir cualquier ventana se reduce a una única línea desde
 * cualquier parte del programa, evitando duplicar el código de carga en cada controlador.
 */
public enum AbrirVentanaUtilidad {
    /** Ventana de inicio de sesión. */
    SESION("/fxml/SesionVista.fxml"),
    /** Ventana de registro. */
    REGISTRO("/fxml/RegistroVista.fxml"),
    /** Ventana principal del usuario normal. */
    USUARIO("/fxml/UsuarioVista.fxml"),
    /** Ventana del administrador. */
    ADMINISTRADOR("/fxml/AdministradorVista.fxml");

    private final String ruta;

    /**
     * Constructor del enum: asocia cada valor a la ruta de su archivo FXML.
     *
     * @param ruta ruta dentro de resources al archivo FXML de la ventana
     */
    private AbrirVentanaUtilidad(String ruta) {
        this.ruta = ruta;
    }

    /**
     * @return la ruta dentro de resources al archivo FXML asociado
     */
    public String getRuta() {
        return ruta;
    }

    /**
     * Abre una ventana que no necesita usuario en sesión (SESION o REGISTRO).
     * Carga el FXML, crea el Stage sin decoración, registra la escena en el gestor
     * de temas e inyecta las dependencias (conexión y gestor de tema) en el controlador.
     *
     * @param conexionBD  conexión a la BD que se le pasa al controlador
     * @param gestorTema  gestor del tema visual que se le pasa al controlador
     */
    public void abrirSegunTipo(ConexionBD conexionBD, GestorTemasUtilidad gestorTema) {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(ruta));
        try {
            Parent root = loader.load();
            Stage nuevoStage = new Stage();
            nuevoStage.initStyle(StageStyle.UNDECORATED);
            Scene scene = new Scene(root);
            nuevoStage.setScene(scene);
            nuevoStage.getIcons().add(new Image(Objects.requireNonNull(getClass().getResourceAsStream("/iconos/logo.png"))));
            gestorTema.registrarEscena(scene);

            switch (this) {
                case SESION -> {
                    SesionControlador sesionControlador = loader.getController();
                    sesionControlador.setConexion(conexionBD);
                    sesionControlador.setGestorTema(gestorTema);
                    nuevoStage.setTitle("Inicio de Sesión");
                    limitarDimensionesSesionRegistro(nuevoStage);
                }
                case REGISTRO -> {
                    RegistroControlador registroControlador = loader.getController();
                    registroControlador.setConexion(conexionBD);
                    registroControlador.setGestorTema(gestorTema);
                    nuevoStage.setTitle("Registro");
                    limitarDimensionesSesionRegistro(nuevoStage);
                }
                default -> { }
            }

            nuevoStage.show();
            centrarVentana(nuevoStage);

        } catch (IOException ex) {
            System.err.println("Error al intentar abrir la nueva ventana" + ex.getMessage());
        }
    }

    /**
     * Abre una ventana que necesita un usuario ya autenticado (USUARIO o ADMINISTRADOR).
     * Funciona igual que el otro abrirSegunTipo pero además inyecta el usuario en sesión
     * en el controlador, para que la ventana sepa quién es el usuario actual.
     *
     * @param conexionBD     conexión a la BD que se le pasa al controlador
     * @param gestorTema     gestor del tema visual que se le pasa al controlador
     * @param usuarioSesion  usuario que ha iniciado sesión, se inyecta en el controlador
     */
    public void abrirSegunTipo(ConexionBD conexionBD, GestorTemasUtilidad gestorTema, UsuarioModelo usuarioSesion) {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(ruta));
        try {
            Parent root = loader.load();
            Stage nuevoStage = new Stage();
            nuevoStage.initStyle(StageStyle.UNDECORATED);
            Scene scene = new Scene(root);
            nuevoStage.setScene(scene);
            nuevoStage.getIcons().add(new Image(Objects.requireNonNull(getClass().getResourceAsStream("/iconos/logo.png"))));
            gestorTema.registrarEscena(scene);

            switch (this) {
                case ADMINISTRADOR -> {
                    AdministradorControlador administradorControlador = loader.getController();
                    administradorControlador.setConexion(conexionBD);
                    administradorControlador.setGestorTema(gestorTema);
                    administradorControlador.setUsuarioSesion(usuarioSesion);
                    nuevoStage.setTitle("Administrador");
                }
                case USUARIO -> {
                    UsuarioControlador usuarioControlador = loader.getController();
                    usuarioControlador.setConexion(conexionBD);
                    usuarioControlador.setGestorTema(gestorTema);
                    usuarioControlador.setUsuarioSesion(usuarioSesion);
                    nuevoStage.setTitle("Usuario");
                }
                default -> { }
            }

            nuevoStage.show();
            centrarVentana(nuevoStage);

        } catch (IOException ex) {
            System.err.println("Error al intentar abrir la nueva ventana" + ex.getMessage());
        }
    }

    /**
     * Centra la ventana en la pantalla principal a partir de sus dimensiones reales.
     *
     * @param stage la ventana que se quiere centrar
     */
    private void centrarVentana(Stage stage) {
        Rectangle2D screenBounds = Screen.getPrimary().getBounds();
        stage.setX((screenBounds.getWidth() - stage.getWidth()) / 2);
        stage.setY((screenBounds.getHeight() - stage.getHeight()) / 2);
    }

    /**
     * Aplica restricciones de tamaño a las ventanas de Sesión y Registro: tamaño
     * mínimo de 350x350 y no redimensionables. Sirve para que el usuario no pueda
     * dejar estas ventanas tan pequeñas que se vean rotas.
     *
     * @param stage la ventana a la que aplicar las restricciones
     */
    private void limitarDimensionesSesionRegistro(Stage stage) {
        stage.setMinWidth(350);
        stage.setMinHeight(350);
        stage.setResizable(false);
    }
}
