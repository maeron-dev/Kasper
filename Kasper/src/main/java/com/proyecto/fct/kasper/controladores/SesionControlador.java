package com.proyecto.fct.kasper.controladores;

import com.proyecto.fct.kasper.dao.ConexionBD;
import com.proyecto.fct.kasper.modelos.UsuarioModelo;
import com.proyecto.fct.kasper.servicios.ServicioSesion;
import com.proyecto.fct.kasper.utilidades.AbrirVentanaUtilidad;
import com.proyecto.fct.kasper.utilidades.AlertaUtilidad;
import com.proyecto.fct.kasper.utilidades.ArrastrarVentanasUtilidad;
import com.proyecto.fct.kasper.utilidades.GestorTemasUtilidad;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

/**
 * Controlador de la ventana de inicio de sesión.
 *
 * Gestiona los eventos del login: validar las credenciales delegando en el
 * ServicioSesion, abrir la ventana correspondiente según el tipo de usuario
 * (usuario normal o administrador), navegar a la ventana de registro y los
 * controles personalizados de la ventana (minimizar, cerrar, arrastrar).
 */
public class SesionControlador implements Initializable {

    @FXML
    private AnchorPane ventanaSesion;
    @FXML
    private TextField txfUsuario;
    @FXML
    private PasswordField pwfContrasena;
    @FXML
    private ImageView imgCerrar, imgMinimizar;

    private ConexionBD conexionBD;
    private Stage stage;
    private GestorTemasUtilidad gestorTema;

    // Servicio que gestiona el login — no llamo al DAO directamente
    private ServicioSesion servicioSesion;

    /**
     * Inyecta la conexión a la BD, inicializa el servicio de sesión y activa el
     * arrastre de la ventana.
     *
     * @param conexionBD conexión activa a la base de datos
     */
    public void setConexion(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
        // Inicializamos el servicio una vez que tenemos la conexión
        this.servicioSesion = new ServicioSesion(conexionBD);
        ArrastrarVentanasUtilidad.arrastrarVentana(ventanaSesion, obtenerStage());
    }

    /**
     * Inyecta el gestor de temas y actualiza los iconos según el tema activo.
     *
     * @param gestorTema gestor del tema visual de la aplicación
     */
    public void setGestorTema(GestorTemasUtilidad gestorTema) {
        this.gestorTema = gestorTema;
        actualizarIconosTema();
    }

    /**
     * Cambia los iconos de cerrar y minimizar según el tema activo (claro u
     * oscuro). Solo estos dos iconos tienen dos versiones porque son los únicos
     * que necesitan contrastar con el fondo de la ventana.
     */
    private void actualizarIconosTema() {
        String rutaCerrar;
        String rutaMinimizar;
        if (gestorTema.estaEnOscuro()) {
            rutaCerrar = "iconos/cerrar_claro.png";
            rutaMinimizar = "iconos/minimizar_claro.png";
        } else {
            rutaCerrar = "iconos/cerrar.png";
            rutaMinimizar = "iconos/minimizar.png";
        }
        imgCerrar.setImage(new Image(getClass().getClassLoader().getResourceAsStream(rutaCerrar)));
        imgMinimizar.setImage(new Image(getClass().getClassLoader().getResourceAsStream(rutaMinimizar)));
    }

    /**
     * Método llamado automáticamente por JavaFX cuando se termina de cargar la
     * vista.
     *
     * @param location URL del archivo FXML
     * @param resources bundle de recursos asociado
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
    }

    /**
     * Obtiene el Stage actual a partir de la escena cargada en la ventana.
     *
     * @return el Stage de la ventana de sesión
     */
    private Stage obtenerStage() {
        stage = (Stage) ventanaSesion.getScene().getWindow();
        return stage;
    }

    /**
     * Maneja el clic en el botón Acceder. Comprueba que los campos no están
     * vacíos y delega la autenticación al servicio. Si el login es correcto,
     * abre la ventana correspondiente al tipo de usuario; si no, muestra una
     * alerta.
     */
    @FXML
    private void onAction_Acceder() {
        if (!txfUsuario.getText().isBlank() && !pwfContrasena.getText().isBlank()) {
            // Delegamos la autenticación al servicio, que a su vez llama al DAO
            UsuarioModelo usuario = servicioSesion.login(txfUsuario.getText(), pwfContrasena.getText());

            if (usuario != null) {
                // Abrimos la ventana según el tipo de usuario
                if (usuario.getTipo().equals("administrador")) {
                    AbrirVentanaUtilidad.ADMINISTRADOR.abrirSegunTipo(conexionBD, gestorTema, usuario);
                } else {
                    AbrirVentanaUtilidad.USUARIO.abrirSegunTipo(conexionBD, gestorTema, usuario);
                }
                stage.close();
            } else {
                AlertaUtilidad.error("Error de acceso", "Usuario o contraseña incorrectos", stage);
            }
        } else {
            AlertaUtilidad.error("Campos vacíos", "Debe rellenar ambos campos para poder acceder", stage);
        }
    }

    /**
     * Maneja el clic en el enlace Crear Cuenta. Abre la ventana de registro y
     * cierra la de sesión.
     */
    @FXML
    private void onMouseClicked_CrearCuenta() {
        // Abrimos el registro en la misma posición y cerramos la ventana de sesión
        AbrirVentanaUtilidad.REGISTRO.abrirSegunTipo(conexionBD, gestorTema);
        cerrarVentanaSesion();
    }

    /**
     * Maneja el clic en el botón Minimizar. Reduce la ventana a la barra de
     * tareas.
     */
    @FXML
    private void onMouseClicked_Minimizar() {
        stage.setIconified(true);
    }

    /**
     * Maneja el clic en el botón Cerrar. Cierra la conexión a la BD y termina
     * la app.
     */
    @FXML
    private void onMouseClicked_Cerrar() {
        if (conexionBD != null) {
            conexionBD.cerrarConexion();
        }
        stage.close();
        System.exit(0);
    }

    /**
     * Cierra la ventana de sesión. Método auxiliar usado al cambiar a la
     * ventana de registro.
     */
    private void cerrarVentanaSesion() {
        stage.close();
    }
}
