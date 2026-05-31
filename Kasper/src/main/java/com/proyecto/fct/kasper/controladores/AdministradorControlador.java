package com.proyecto.fct.kasper.controladores;

import com.proyecto.fct.kasper.dao.ConexionBD;
import com.proyecto.fct.kasper.modelos.CancionModelo;
import com.proyecto.fct.kasper.modelos.UsuarioModelo;
import com.proyecto.fct.kasper.servicios.ServicioAdministrador;
import com.proyecto.fct.kasper.utilidades.*;

import java.io.File;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

/**
 * Controlador del panel de administración.
 *
 * Gestiona el CRUD completo de usuarios y canciones de la aplicación. Tiene
 * varias pestañas internas: lista de usuarios, lista de canciones, ventanas
 * para añadir y editar cada uno y la pestaña de ajustes (foto de perfil y
 * tema). Las tablas se actualizan solas cuando el servicio modifica la lista
 * que tienen asignada, sin necesidad de recargar la BD.
 */
public class AdministradorControlador implements Initializable {

    // <editor-fold desc="Componentes FXML">
    @FXML
    private AnchorPane ventanaAdministrador;
    @FXML
    private TabPane tbpGeneral;
    @FXML
    private CheckBox cbModoOscuro;
    @FXML
    private ImageView imgPerfil;

    // Usuarios
    @FXML
    private TextField txfNombre, txfContrasena, txfNombreActualizar, txfContrasenaActualizar;
    @FXML
    private ComboBox<String> cmbTipo, cmbTipoActualizar;
    @FXML
    private TableView<UsuarioModelo> tbvUsuarios;
    @FXML
    private TableColumn<UsuarioModelo, Integer> tbcIdUsuario;
    @FXML
    private TableColumn<UsuarioModelo, String> tbcNombreUsuario, tbcContrasenaUsuario, tbcTipoUsuario;

    // Canciones
    @FXML
    private TextField txfNombreCancion, txfArtistaCancion, txfRutaCancion, txfRutaImagen,
            txfArtistaCancionActualizar, txfNombreCancionActualizar, txfRutaImagenActualizar;
    @FXML
    private ComboBox<String> cmbGeneroCancion, cmbGeneroCancionActualizar;
    @FXML
    private TableView<CancionModelo> tbvCanciones;
    @FXML
    private TableColumn<CancionModelo, Integer> tbcIdCancion;
    @FXML
    private TableColumn<CancionModelo, String> tbcNombreCancion, tbcArtistaCancion,
            tbcGeneroCancion, tbcRutaCancion, tbcRutaImagen;
    // </editor-fold>

    @FXML
    private ImageView imgPerfilLateral;
    @FXML
    private ImageView imgCerrar, imgMinimizar;
    @FXML
    private Label lbNombreUsuarioLateral;

    // <editor-fold desc="Variables de instancia">
    private Stage stage;
    private ConexionBD conexionBD;
    private ServicioAdministrador servicioAdministrador;
    private CopiarArchivosRutaUtilidad copiarArchivosRuta;
    private GestorTemasUtilidad gestorTema;
    private UsuarioModelo usuarioSeleccionado;
    private UsuarioModelo usuarioSesion;
    private CancionModelo cancionSeleccionada;
    // </editor-fold>

    /**
     * Método llamado automáticamente por JavaFX al terminar de cargar la vista.
     * Configura las tablas, rellena los combos y crea la utilidad de copia.
     *
     * @param url URL del archivo FXML
     * @param rb bundle de recursos asociado
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        redimensionarColumnasTabla();
        configurarColumnas();
        rellenarTipoUsuario();
        copiarArchivosRuta = new CopiarArchivosRutaUtilidad();
    }

    // <editor-fold desc="Métodos Configuración Inicial">
    /**
     * Configura las dos tablas (usuarios y canciones) para que las columnas se
     * redimensionen para llenar el ancho disponible y no se puedan reordenar.
     */
    private void redimensionarColumnasTabla() {
        tbvUsuarios.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tbcIdUsuario.setReorderable(false);
        tbcNombreUsuario.setReorderable(false);
        tbcContrasenaUsuario.setReorderable(false);
        tbcTipoUsuario.setReorderable(false);

        tbvCanciones.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tbcIdCancion.setReorderable(false);
        tbcNombreCancion.setReorderable(false);
        tbcArtistaCancion.setReorderable(false);
        tbcGeneroCancion.setReorderable(false);
        tbcRutaCancion.setReorderable(false);
        tbcRutaImagen.setReorderable(false);
    }

    /**
     * Configura las columnas de las dos tablas usando PropertyValueFactory para
     * que cada celda muestre el atributo correspondiente del modelo.
     */
    private void configurarColumnas() {
        tbcIdUsuario.setCellValueFactory(new PropertyValueFactory<>("IdUsuario"));
        tbcNombreUsuario.setCellValueFactory(new PropertyValueFactory<>("Usuario"));
        tbcContrasenaUsuario.setCellValueFactory(new PropertyValueFactory<>("Contrasena"));
        tbcTipoUsuario.setCellValueFactory(new PropertyValueFactory<>("Tipo"));

        tbcIdCancion.setCellValueFactory(new PropertyValueFactory<>("IdCancion"));
        tbcNombreCancion.setCellValueFactory(new PropertyValueFactory<>("Nombre"));
        tbcArtistaCancion.setCellValueFactory(new PropertyValueFactory<>("Artista"));
        tbcGeneroCancion.setCellValueFactory(new PropertyValueFactory<>("Genero"));
        tbcRutaCancion.setCellValueFactory(new PropertyValueFactory<>("RutaCancion"));
        tbcRutaImagen.setCellValueFactory(new PropertyValueFactory<>("RutaImagen"));
    }
    // </editor-fold>

    /**
     * Inyecta la conexión a la BD, inicializa el servicio de administrador,
     * activa el arrastre de la ventana, rellena el combo de géneros y carga las
     * tablas de usuarios y canciones.
     *
     * @param conexionBD conexión activa a la base de datos
     */
    public void setConexion(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
        this.servicioAdministrador = new ServicioAdministrador(conexionBD);
        ArrastrarVentanasUtilidad.arrastrarVentana(ventanaAdministrador, obtenerStage());
        rellenarGeneroCancion();
        cargarUsuarios();
        cargarCanciones();
    }

    /**
     * Inyecta el gestor de temas, marca el checkbox de modo oscuro según el
     * estado actual y actualiza los iconos según el tema.
     *
     * @param gestorTema gestor del tema visual de la aplicación
     */
    public void setGestorTema(GestorTemasUtilidad gestorTema) {
        this.gestorTema = gestorTema;
        cbModoOscuro.setSelected(gestorTema.estaEnOscuro());
        actualizarIconosTema();
    }

    /**
     * Cambia los iconos de cerrar y minimizar según el tema activo (claro u
     * oscuro).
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
     * Inyecta el administrador que ha iniciado sesión y termina de configurar
     * la ventana: escribe el nombre en el lateral, aplica el clip circular a
     * las dos imágenes de perfil y carga la foto si tiene.
     *
     * @param usuarioSesion el administrador que ha iniciado sesión
     */
    public void setUsuarioSesion(UsuarioModelo usuarioSesion) {
        this.usuarioSesion = usuarioSesion;

        // Nombre en el lateral
        lbNombreUsuarioLateral.setText(usuarioSesion.getUsuario());

        // Clip circular para la foto del lateral.
        // Lo hago de 8px más pequeño (4px de margen por cada lado) para que la imagen no tape
        // el borde azul de 4px del Pane envoltorio. El clip se centra con offset (4,4).
        Rectangle clip = new Rectangle(4, 4, 82, 82);
        clip.setArcWidth(82);
        clip.setArcHeight(82);
        imgPerfilLateral.setClip(clip);

        // Clip circular para la foto de Ajustes (mismo principio: 100 - 4*2 = 92).
        Rectangle clipAjustes = new Rectangle(4, 4, 92, 92);
        clipAjustes.setArcWidth(92);
        clipAjustes.setArcHeight(92);
        imgPerfil.setClip(clipAjustes);

        // Carga la foto de perfil si el usuario tiene una guardada
        if (usuarioSesion.getFotoPerfil() != null && !usuarioSesion.getFotoPerfil().isEmpty()) {
            File archivo = new File(usuarioSesion.getFotoPerfil());
            if (archivo.exists()) {
                Image foto = new Image(archivo.toURI().toString());
                imgPerfil.setImage(foto);
                imgPerfilLateral.setImage(foto);
            }
        }
    }

    /**
     * Abre el selector de imagen para cambiar la foto de perfil del
     * administrador. Usa la utilidad de copia segura para garantizar que no se
     * pierda la foto anterior si la nueva ya existe o si hay error de IO.
     */
    @FXML
    private void onMouseClicked_CambiarFoto() {
        stage = obtenerStage();
        // La utilidad copia la nueva foto y solo si va bien borra la anterior.
        // Devuelve null si el usuario canceló, si ya existía una imagen con ese nombre o si hubo un error de IO.
        String nuevaRuta = copiarArchivosRuta.cambiarFotoPerfilEnDisco(stage, usuarioSesion.getFotoPerfil());

        if (nuevaRuta != null) {
            // Si la operación fue correcta, actualizamos la BD, el modelo y las imágenes en pantalla
            if (servicioAdministrador.actualizarFotoPerfilEnBD(usuarioSesion.getIdUsuario(), nuevaRuta)) {
                usuarioSesion.setFotoPerfil(nuevaRuta);
                Image foto = new Image(new File(nuevaRuta).toURI().toString());
                imgPerfil.setImage(foto);
                imgPerfilLateral.setImage(foto);
                AlertaUtilidad.exito("Foto actualizada", "Foto de perfil cambiada correctamente", stage);
            }
        }
    }

    /**
     * Obtiene el Stage actual a partir de la escena cargada en la ventana.
     *
     * @return el Stage de la ventana de administrador
     */
    private Stage obtenerStage() {
        stage = (Stage) ventanaAdministrador.getScene().getWindow();
        return stage;
    }

    // <editor-fold desc="Métodos Navegación">
    /**
     * Cambia a la pestaña de usuarios al hacer clic en la opción del menú
     * lateral.
     */
    @FXML
    private void onMouseClicked_paneUsuarios() {
        tbpGeneral.getSelectionModel().select(0);
    }

    /**
     * Cambia a la pestaña de canciones al hacer clic en la opción del menú
     * lateral.
     */
    @FXML
    private void onMouseClicked_paneCanciones() {
        tbpGeneral.getSelectionModel().select(1);
    }

    /**
     * Cambia a la pestaña de ajustes al hacer clic en la opción del menú
     * lateral.
     */
    @FXML
    private void onMouseClicked_paneAjustes() {
        tbpGeneral.getSelectionModel().select(6);
    }
    // </editor-fold>

    // <editor-fold desc="Métodos Ventana">
    /**
     * Minimiza la ventana al hacer clic en el botón correspondiente.
     */
    @FXML
    private void onMouseClicked_Minimizar() {
        stage = obtenerStage();
        stage.setIconified(true);
    }

    /**
     * Cierra la aplicación: cierra la conexión a la BD y termina el programa.
     */
    @FXML
    private void onMouseClicked_Cerrar() {
        if (conexionBD != null) {
            conexionBD.cerrarConexion();
        }
        stage = obtenerStage();
        stage.close();
        System.exit(0);
    }

    /**
     * Cierra la sesión del administrador: limpia las escenas del gestor de
     * temas y vuelve a la ventana de inicio de sesión.
     */
    @FXML
    private void onMouseClicked_CerrarSesion() {
        // Limpia las escenas antiguas para no acumularlas en cada inicio de sesión
        gestorTema.limpiarEscenas();
        stage = obtenerStage();
        stage.close();
        AbrirVentanaUtilidad.SESION.abrirSegunTipo(conexionBD, gestorTema);
    }

    /**
     * Alterna el tema entre claro y oscuro al marcar/desmarcar el checkbox. Si
     * el guardado en disco falla, muestra un aviso al usuario.
     */
    @FXML
    private void onAction_cbModoOscuro() {
        if (!gestorTema.alternarTema()) {
            AlertaUtilidad.aviso("Tema",
                    "El tema se ha cambiado pero no se pudo guardar la preferencia. "
                    + "Al reabrir la app puede volver al tema anterior.",
                    obtenerStage());
        }
        actualizarIconosTema();
    }
    // </editor-fold>

    // <editor-fold desc="Métodos carga de datos">
    /**
     * Carga la tabla de usuarios desde el servicio y añade un listener para que
     * al seleccionar una fila se rellenen los campos del formulario de edición.
     * El combo de tipo se desactiva si el usuario es el propio admin en sesión,
     * para que no pueda cambiarse el tipo a sí mismo.
     */
    private void cargarUsuarios() {
        tbvUsuarios.setItems(servicioAdministrador.obtenerUsuarios());
        // Cuando se selecciona un usuario en la tabla, rellena los campos de edición
        tbvUsuarios.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                usuarioSeleccionado = newValue;
                txfNombreActualizar.setText(newValue.getUsuario());
                cmbTipoActualizar.setValue(newValue.getTipo());
                // El administrador no puede cambiar su propio tipo para evitar quedarse sin acceso
                cmbTipoActualizar.setDisable(newValue.getIdUsuario() == usuarioSesion.getIdUsuario());
            }
        });
    }

    /**
     * Carga la tabla de canciones desde el servicio y añade un listener para
     * que al seleccionar una fila se rellenen los campos del formulario de
     * edición.
     */
    private void cargarCanciones() {
        tbvCanciones.setItems(servicioAdministrador.obtenerCanciones());
        // Cuando se selecciona una canción en la tabla, rellena los campos de edición
        tbvCanciones.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                cancionSeleccionada = newValue;
                txfNombreCancionActualizar.setText(newValue.getNombre());
                txfArtistaCancionActualizar.setText(newValue.getArtista());
                cmbGeneroCancionActualizar.setValue(newValue.getGenero());
                txfRutaImagenActualizar.setText(newValue.getRutaImagen());
            }
        });
    }
    // </editor-fold>

    // <editor-fold desc="Métodos Usuarios">
    /**
     * Cambia a la pestaña para añadir un usuario nuevo.
     */
    @FXML
    private void onMouseClicked_Anadir() {
        tbpGeneral.getSelectionModel().select(3);
    }

    /**
     * Maneja el clic en el botón Agregar Usuario. Valida que los campos no
     * estén vacíos, delega el alta en el servicio y muestra alertas según el
     * resultado (éxito o usuario duplicado).
     */
    @FXML
    private void onMouseClicked_AgregarUsuario() {
        if (txfNombre.getText().isBlank() || txfContrasena.getText().isBlank() || cmbTipo.getValue() == null) {
            AlertaUtilidad.error("Campos vacíos", "Debe rellenar todos los campos para poder añadir un nuevo usuario", obtenerStage());
        } else {
            UsuarioModelo usuarioNuevo = servicioAdministrador.anadirUsuario(
                    txfNombre.getText(),
                    txfContrasena.getText(),
                    cmbTipo.getValue()
            );

            if (usuarioNuevo != null) {
                AlertaUtilidad.exito("Usuario creado", "Usuario agregado con éxito", obtenerStage());
                limpiarCamposUsuarios();
                tbpGeneral.getSelectionModel().select(0);
            } else {
                AlertaUtilidad.error("Usuario duplicado", "Error, el usuario con nombre " + txfNombre.getText() + " ya existe", obtenerStage());
            }
        }
    }

    /**
     * Cambia a la pestaña para editar el usuario seleccionado.
     */
    @FXML
    private void onMouseClicked_EditarUsuario() {
        tbpGeneral.getSelectionModel().select(4);
    }

    /**
     * Maneja el clic en el botón Actualizar Usuario. Valida que haya un usuario
     * seleccionado y que los campos no estén vacíos, delega la actualización en
     * el servicio y muestra alertas según el resultado.
     */
    @FXML
    private void onMouseClicked_ActualizarUsuario() {
        if (usuarioSeleccionado == null) {
            AlertaUtilidad.aviso("Sin selección", "Debe seleccionar un usuario a editar", obtenerStage());
        } else if (txfNombreActualizar.getText().isBlank() || txfContrasenaActualizar.getText().isBlank() || cmbTipoActualizar.getValue() == null) {
            AlertaUtilidad.error("Campos vacíos", "Debe rellenar todos los campos para actualizar el usuario", obtenerStage());
        } else {
            UsuarioModelo usuariosActualizar = servicioAdministrador.actualizarUsuario(
                    usuarioSeleccionado.getIdUsuario(),
                    txfNombreActualizar.getText(),
                    txfContrasenaActualizar.getText(),
                    cmbTipoActualizar.getValue()
            );

            if (usuariosActualizar != null) {
                AlertaUtilidad.exito("Usuario actualizado", "El usuario se ha actualizado con exito", obtenerStage());
                usuarioSeleccionado = null;
                limpiarCamposUsuarios();
                tbpGeneral.getSelectionModel().select(0);
            } else {
                AlertaUtilidad.error("Error", "No se ha podido actualizar el usuario", obtenerStage());
            }
        }
    }

    /**
     * Maneja el clic en el botón Eliminar Usuario. Comprueba que haya un
     * usuario seleccionado y que no sea el propio administrador en sesión (un
     * admin no puede eliminarse a sí mismo para no quedar sin acceso).
     */
    @FXML
    private void onMouseClicked_EliminarUsuario() {
        UsuarioModelo usuario = tbvUsuarios.getSelectionModel().getSelectedItem();

        if (usuario == null) {
            AlertaUtilidad.aviso("Sin selección", "Debe seleccionar un usuario a eliminar", obtenerStage());
        } else if (usuario.getIdUsuario() == usuarioSesion.getIdUsuario()) {
            AlertaUtilidad.error("Acción no permitida", "No puedes eliminarte a ti mismo", obtenerStage());
        } else {
            if (servicioAdministrador.eliminarUsuario(usuario)) {
                AlertaUtilidad.exito("Usuario eliminado", "El usuario se ha eliminado correctamente", obtenerStage());
            } else {
                AlertaUtilidad.error("Error", "No se ha podido eliminar el usuario", obtenerStage());
            }
        }
    }

    /**
     * Rellena los dos combos de tipo de usuario con las opciones disponibles.
     */
    private void rellenarTipoUsuario() {
        cmbTipo.getItems().clear();
        cmbTipo.getItems().addAll("usuario", "administrador");
        cmbTipoActualizar.getItems().clear();
        cmbTipoActualizar.getItems().addAll("usuario", "administrador");
    }

    /**
     * Limpia los campos de los formularios de añadir y editar usuario.
     */
    private void limpiarCamposUsuarios() {
        txfNombre.clear();
        txfContrasena.clear();
        cmbTipo.getSelectionModel().clearSelection();
        rellenarTipoUsuario();

        txfNombreActualizar.clear();
        txfContrasenaActualizar.clear();
        cmbTipoActualizar.getSelectionModel().clearSelection();
        rellenarTipoUsuario();
    }
    // </editor-fold>

    // <editor-fold desc="Métodos Canciones">
    /**
     * Cambia a la pestaña para añadir una canción nueva.
     */
    @FXML
    private void onMouseClicked_AnadirCancion() {
        tbpGeneral.getSelectionModel().select(2);
    }

    /**
     * Abre el FileChooser para seleccionar el archivo MP3 de la canción nueva y
     * muestra la ruta en el campo correspondiente.
     */
    @FXML
    private void onMouseClicked_RutaCancion() {
        String rutaSeleccionada = copiarArchivosRuta.seleccionarArchivoCancion(obtenerStage());
        if (rutaSeleccionada != null) {
            txfRutaCancion.setText(rutaSeleccionada);
        }
    }

    /**
     * Abre el FileChooser para seleccionar la portada de la canción nueva y
     * muestra la ruta en el campo correspondiente.
     */
    @FXML
    private void onMouseClicked_RutaImagen() {
        String rutaSeleccionada = copiarArchivosRuta.seleccionarImagen(obtenerStage());
        if (rutaSeleccionada != null) {
            txfRutaImagen.setText(rutaSeleccionada);
        }
    }

    /**
     * Abre el FileChooser para seleccionar una nueva portada al editar una
     * canción y muestra la ruta en el campo correspondiente.
     */
    @FXML
    private void onMouseClicked_RutaImagenActualizar() {
        String rutaSeleccionada = copiarArchivosRuta.seleccionarImagen(obtenerStage());
        if (rutaSeleccionada != null) {
            txfRutaImagenActualizar.setText(rutaSeleccionada);
        }
    }

    /**
     * Maneja el clic en el botón Agregar Canción. Valida los campos
     * obligatorios, comprueba que la canción no esté duplicada, copia los
     * archivos al disco (y si la imagen falla, deshace la copia del MP3 para no
     * dejarlo huérfano) y delega el alta en el servicio. Si la inserción en BD
     * falla, también deshace las copias de archivos.
     */
    @FXML
    private void onMouseClicked_AgregarCancion() {
        if (txfNombreCancion.getText().isBlank()
                || txfArtistaCancion.getText().isBlank()
                || txfRutaCancion.getText().isBlank()) {
            AlertaUtilidad.error("Campos vacíos", "Los campos nombre, artista y ruta de la canción son obligatorios", obtenerStage());
            return;
        }

        if (servicioAdministrador.existeCancion(txfNombreCancion.getText(), txfArtistaCancion.getText())) {
            AlertaUtilidad.error("Canción duplicada", "El artista '" + txfArtistaCancion.getText()
                    + "' ya tiene una canción llamada '" + txfNombreCancion.getText() + "'", obtenerStage());
            return;
        }

        // Copia el archivo de audio a la carpeta canciones/
        String rutaCopiada = copiarArchivosRuta.copiarArchivoCancion();
        if (rutaCopiada == null) {
            AlertaUtilidad.error("Error", "Ya existe un archivo con ese nombre en la carpeta de canciones", obtenerStage());
            return;
        }

        // Copia la imagen si se seleccionó una.
        // Si falla, hay que borrar el MP3 que ya hemos copiado para no dejarlo huérfano.
        String rutaImagenCopiada = null;
        if (!txfRutaImagen.getText().isBlank()) {
            rutaImagenCopiada = copiarArchivosRuta.copiarImagen();
            if (rutaImagenCopiada == null) {
                copiarArchivosRuta.eliminarArchivoCancion(rutaCopiada);
                AlertaUtilidad.error("Error", "Ya existe una imagen con ese nombre en la carpeta de imágenes", obtenerStage());
                return;
            }
        }

        CancionModelo cancionNueva = servicioAdministrador.anadirCancion(
                txfNombreCancion.getText(),
                txfArtistaCancion.getText(),
                cmbGeneroCancion.getValue(),
                rutaCopiada,
                rutaImagenCopiada
        );

        if (cancionNueva != null) {
            AlertaUtilidad.exito("Canción agregada", "La canción se ha agregado con éxito", obtenerStage());
            limpiarCamposCanciones();
            tbpGeneral.getSelectionModel().select(1);
        } else {
            // Si la inserción en BD falla, deshacemos las copias de archivos
            // para que no queden huérfanos en disco sin registro en la BD.
            copiarArchivosRuta.eliminarArchivoCancion(rutaCopiada);
            if (rutaImagenCopiada != null) {
                copiarArchivosRuta.eliminarArchivoCancion(rutaImagenCopiada);
            }
            AlertaUtilidad.error("Error", "No se ha podido agregar la canción a la base de datos", obtenerStage());
        }
    }

    /**
     * Cambia a la pestaña para editar la canción seleccionada.
     */
    @FXML
    private void onMouseClicked_EditarCancion() {
        tbpGeneral.getSelectionModel().select(5);
    }

    /**
     * Maneja el clic en el botón Actualizar Canción. Valida los campos,
     * gestiona el posible cambio de imagen de forma segura (copia primero,
     * borra después) y delega la actualización en el servicio. Si la BD falla,
     * deshace la copia de la imagen nueva para no dejarla huérfana.
     */
    @FXML
    private void onMouseClicked_ActualizarCancion() {
        if (cancionSeleccionada == null) {
            AlertaUtilidad.aviso("Sin selección", "Debe seleccionar una canción a editar", obtenerStage());
            return;
        }

        if (txfNombreCancionActualizar.getText().isBlank() || txfArtistaCancionActualizar.getText().isBlank()) {
            AlertaUtilidad.error("Campos vacíos", "Debe rellenar todos los campos para actualizar la canción", obtenerStage());
            return;
        }

        String rutaImagenAnterior = cancionSeleccionada.getRutaImagen();
        String rutaImagenFinal = rutaImagenAnterior;
        boolean imagenCambiada = false;

        // Si se seleccionó una imagen nueva distinta a la actual, copiamos la nueva
        // pero NO borramos la anterior todavía: si la BD falla luego, queremos poder volver atrás.
        if (!txfRutaImagenActualizar.getText().isBlank()
                && !txfRutaImagenActualizar.getText().equals(rutaImagenAnterior)) {

            String rutaImagenCopiada = copiarArchivosRuta.copiarImagen();
            if (rutaImagenCopiada == null) {
                AlertaUtilidad.error("Error", "Ya existe una imagen con ese nombre", obtenerStage());
                return;
            }
            rutaImagenFinal = rutaImagenCopiada;
            imagenCambiada = true;
        }

        CancionModelo cancionesActualizar = servicioAdministrador.actualizarCancion(
                cancionSeleccionada.getIdCancion(),
                txfNombreCancionActualizar.getText(),
                txfArtistaCancionActualizar.getText(),
                cmbGeneroCancionActualizar.getValue(),
                cancionSeleccionada.getRutaCancion(),
                rutaImagenFinal
        );

        if (cancionesActualizar != null) {
            // BD OK: ahora sí, si había una imagen anterior y se cambió, la borramos del disco.
            if (imagenCambiada && rutaImagenAnterior != null && !rutaImagenAnterior.isEmpty()) {
                copiarArchivosRuta.eliminarArchivoCancion(rutaImagenAnterior);
            }
            AlertaUtilidad.exito("Canción actualizada", "La canción se ha actualizado con éxito", obtenerStage());
            cancionSeleccionada = null;
            limpiarCamposCanciones();
            tbpGeneral.getSelectionModel().select(1);
        } else {
            // BD ha fallado: borramos la imagen nueva que copiamos para no dejarla huérfana,
            // y mantenemos la anterior intacta (la BD aún apunta a ella).
            if (imagenCambiada) {
                copiarArchivosRuta.eliminarArchivoCancion(rutaImagenFinal);
            }
            AlertaUtilidad.error("Error", "No se ha podido actualizar la canción", obtenerStage());
        }
    }

    /**
     * Maneja el clic en el botón Eliminar Canción. Comprueba que haya una
     * canción seleccionada y delega la eliminación en el servicio (que también
     * borra los archivos del disco y la quita de los favoritos de los
     * usuarios).
     */
    @FXML
    private void onMouseClicked_EliminarCancion() {
        CancionModelo cancion = tbvCanciones.getSelectionModel().getSelectedItem();
        if (cancion != null) {
            if (servicioAdministrador.eliminarCancion(cancion)) {
                AlertaUtilidad.exito("Canción eliminada", "La canción se ha eliminado correctamente", obtenerStage());
            } else {
                AlertaUtilidad.error("Error", "No se ha podido eliminar la canción", obtenerStage());
            }
        } else {
            AlertaUtilidad.aviso("Sin selección", "Debe seleccionar una canción a eliminar", obtenerStage());
        }
    }

    /**
     * Vuelve a la pestaña de listado de canciones.
     */
    @FXML
    private void onMouseClicked_Volver() {
        tbpGeneral.getSelectionModel().select(1);
    }

    /**
     * Rellena los dos combos de género (añadir y editar canción) con la lista
     * de géneros del servicio.
     */
    private void rellenarGeneroCancion() {
        List<String> generos = servicioAdministrador.obtenerGeneros();
        cmbGeneroCancion.getItems().clear();
        cmbGeneroCancionActualizar.getItems().clear();
        cmbGeneroCancion.getItems().addAll(generos);
        cmbGeneroCancionActualizar.getItems().addAll(generos);
    }

    /**
     * Limpia los campos de los formularios de añadir y editar canción.
     */
    private void limpiarCamposCanciones() {
        txfNombreCancion.clear();
        txfArtistaCancion.clear();
        txfRutaCancion.clear();
        txfRutaImagen.clear();
        cmbGeneroCancion.getSelectionModel().clearSelection();

        txfNombreCancionActualizar.clear();
        txfArtistaCancionActualizar.clear();
        txfRutaImagenActualizar.clear();
        cmbGeneroCancionActualizar.getSelectionModel().clearSelection();

        rellenarGeneroCancion();
    }
    // </editor-fold>
}
