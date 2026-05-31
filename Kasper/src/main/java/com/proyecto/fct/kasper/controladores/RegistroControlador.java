package com.proyecto.fct.kasper.controladores;

import com.proyecto.fct.kasper.dao.ConexionBD;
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
 * Controlador de la ventana de registro de nuevos usuarios.
 *
 * Gestiona los eventos del registro: validar los campos, delegar el alta en el
 * ServicioSesion (que asigna automáticamente el tipo "usuario"), mostrar mensajes
 * de éxito o error y volver a la ventana de inicio de sesión al terminar.
 */
public class RegistroControlador implements Initializable {

    @FXML private AnchorPane ventanaRegistro;
    @FXML private TextField txfUsuario;
    @FXML private PasswordField pwfContrasena;
    @FXML private ImageView imgCerrar, imgMinimizar;

    private Stage stage;
    private ConexionBD conexionBD;
    private GestorTemasUtilidad gestorTemas;

    // Servicio que gestiona el registro — no llamo al DAO directamente
    private ServicioSesion servicioSesion;

    /**
     * Inyecta la conexión a la BD, inicializa el servicio de sesión y activa
     * el arrastre de la ventana.
     *
     * @param conexionBD conexión activa a la base de datos
     */
    public void setConexion(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
        // Inicializamos el servicio una vez que tenemos la conexión
        this.servicioSesion = new ServicioSesion(conexionBD);
        ArrastrarVentanasUtilidad.arrastrarVentana(ventanaRegistro, obtenerStage());
    }

    /**
     * Inyecta el gestor de temas y actualiza los iconos según el tema activo.
     *
     * @param gestorTema gestor del tema visual de la aplicación
     */
    public void setGestorTema(GestorTemasUtilidad gestorTema) {
        this.gestorTemas = gestorTema;
        actualizarIconosTema();
    }

    /**
     * Cambia los iconos de cerrar y minimizar según el tema activo (claro u oscuro).
     */
    private void actualizarIconosTema() {
        String rutaCerrar;
        String rutaMinimizar;
        if (gestorTemas.estaEnOscuro()) {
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
     * Método llamado automáticamente por JavaFX cuando se termina de cargar la vista.
     *
     * @param url URL del archivo FXML
     * @param rb  bundle de recursos asociado
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
    }

    /**
     * Obtiene el Stage actual a partir de la escena cargada en la ventana.
     *
     * @return el Stage de la ventana de registro
     */
    private Stage obtenerStage() {
        stage = (Stage) ventanaRegistro.getScene().getWindow();
        return stage;
    }

    /**
     * Maneja el clic en el botón Registrarse. Valida que los campos no estén vacíos
     * y delega el alta en el servicio. Muestra un mensaje de éxito si va bien (y
     * vuelve al login) o un error si el usuario ya existe.
     */
    @FXML
    private void onAction_Registrarse() {
        if (!txfUsuario.getText().isBlank() && !pwfContrasena.getText().isBlank()) {
            // Delegamos el registro al servicio, que asigna el tipo "usuario" automáticamente
            if (servicioSesion.registrar(txfUsuario.getText(), pwfContrasena.getText())) {
                AlertaUtilidad.exito("Registro Exitoso", "Usuario creado correctamente", stage);
                onMouseClicked_IniciarSesion();
            } else {
                AlertaUtilidad.error("Usuario duplicado", "Ya existe un usuario con ese nombre", stage);
            }
        } else {
            AlertaUtilidad.error("Campos vacíos", "Debe rellenar ambos campos para poder registrarse", stage);
        }
    }

    /**
     * Maneja el clic en el enlace Iniciar Sesión. Vuelve a la ventana de login
     * y cierra la de registro.
     */
    @FXML
    private void onMouseClicked_IniciarSesion() {
        // Volvemos a la ventana de login en la misma posición
        AbrirVentanaUtilidad.SESION.abrirSegunTipo(conexionBD, gestorTemas);
        cerrarVentanaRegistro();
    }

    /**
     * Maneja el clic en el botón Minimizar. Reduce la ventana a la barra de tareas.
     */
    @FXML
    private void onMouseClicked_Minimizar() {
        stage.setIconified(true);
    }

    /**
     * Maneja el clic en el botón Cerrar. Cierra la conexión a la BD y termina la app.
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
     * Cierra la ventana de registro. Método auxiliar usado al volver al login.
     */
    private void cerrarVentanaRegistro() {
        stage.close();
    }

}
