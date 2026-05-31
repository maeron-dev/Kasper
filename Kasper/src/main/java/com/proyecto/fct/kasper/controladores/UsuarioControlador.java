package com.proyecto.fct.kasper.controladores;

import com.proyecto.fct.kasper.dao.ConexionBD;
import com.proyecto.fct.kasper.modelos.CancionModelo;
import com.proyecto.fct.kasper.modelos.UsuarioModelo;
import com.proyecto.fct.kasper.servicios.ServicioUsuario;
import com.proyecto.fct.kasper.utilidades.*;

import java.io.File;
import java.net.URL;
import java.util.HashSet;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.function.Predicate;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.media.MediaPlayer;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Controlador del panel principal del usuario.
 *
 * Gestiona las tres pestañas (Explorar, Favoritos y Ajustes) y todo lo
 * relacionado con la reproducción de música: cargar las canciones desde la BD,
 * marcar/desmarcar favoritos (con sincronización automática entre las dos
 * tablas gracias a la BooleanProperty), filtrar por nombre/artista/género,
 * reproducir y controlar la canción (play/pause, anterior/siguiente, volumen,
 * slider de progreso), cambiar el tema y la foto de perfil.
 */
public class UsuarioControlador implements Initializable {

    private ConexionBD conexionBD;
    private UsuarioModelo usuarioSesion;
    private GestorTemasUtilidad gestorTema;
    private Stage stage;

    // Variables FXML
    @FXML
    private TabPane tbpGeneral;
    @FXML
    private AnchorPane ventanaUsuario;
    @FXML
    private TableView<CancionModelo> tbvExplorar, tbvFavoritos;
    @FXML
    private ImageView imgPerfil;
    @FXML
    private TableColumn<CancionModelo, Integer> tbcIdCancion, tbcIdCancionFavoritos;
    @FXML
    private TableColumn<CancionModelo, String> tbcNombreCancion, tbcNombreCancionFavoritos;
    @FXML
    private TableColumn<CancionModelo, String> tbcArtistaCancion, tbcArtistaCancionFavoritos;
    @FXML
    private TableColumn<CancionModelo, String> tbcGeneroCancion, tbcGeneroCancionFavoritos;
    @FXML
    private TableColumn<CancionModelo, Boolean> tbcFavoritos, tbcEliminarFavoritos;
    @FXML
    private ImageView imgAtras, imgPlayPause, imgSiguiente;
    @FXML
    private Slider sldProgreso;
    @FXML
    private Slider sldVolumen;
    @FXML
    private Label lbTiempo;
    @FXML
    private Label lbVolumen;
    @FXML
    private TextField tfBuscador;
    @FXML
    private ComboBox<String> cbGenero;
    @FXML
    private ImageView imgPortada;
    @FXML
    private CheckBox cbModoOscuro;
    @FXML
    private ImageView imgPerfilLateral;
    @FXML
    private ImageView imgCerrar, imgMinimizar;
    @FXML
    private Label lbNombreUsuarioLateral;

    // Instancias de clases auxiliares
    private FilteredList<CancionModelo> cancionesFiltradas;
    private FilteredList<CancionModelo> favoritosFiltrados;
    private CancionModelo cancionReproduciendo;
    private ReproductorUtilidad reproductorUtilidad = new ReproductorUtilidad();
    private ServicioUsuario servicioUsuario;
    private TableView<CancionModelo> tablaActiva;
    private CopiarArchivosRutaUtilidad copiarArchivosRuta = new CopiarArchivosRutaUtilidad();

    /**
     * Método llamado automáticamente por JavaFX al terminar de cargar la vista.
     * Configura las tablas, los volúmenes y oculta el buscador en la pestaña
     * Ajustes.
     *
     * @param url URL del archivo FXML
     * @param rb bundle de recursos asociado
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        redimensionarColumnasTabla();
        configurarColumnas();
        configurarVolumen();

        // Ocultar buscador y género en Ajustes
        tbpGeneral.getSelectionModel().selectedIndexProperty().addListener((obs, oldIndex, newIndex) -> {
            boolean esAjustes = newIndex.intValue() == 2;
            tfBuscador.setVisible(!esAjustes);
            cbGenero.setVisible(!esAjustes);
        });
    }

    /**
     * Configura las dos tablas (Explorar y Favoritos) para que las columnas se
     * redimensionen para llenar el ancho disponible y no se puedan reordenar.
     */
    private void redimensionarColumnasTabla() {
        tbvExplorar.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tbvExplorar.setEditable(true);
        tbvFavoritos.setEditable(true);
        tbvFavoritos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        tbcIdCancion.setReorderable(false);
        tbcNombreCancion.setReorderable(false);
        tbcArtistaCancion.setReorderable(false);
        tbcGeneroCancion.setReorderable(false);
        tbcFavoritos.setReorderable(false);
        tbcEliminarFavoritos.setReorderable(false);
    }

    /**
     * Configura las columnas de las dos tablas. Las columnas de texto usan
     * PropertyValueFactory para coger automáticamente el atributo del modelo
     * que tiene el mismo nombre. Las columnas de favorito usan lambdas que
     * devuelven la BooleanProperty para que los checkboxes estén enlazados al
     * estado favorito de cada canción.
     */
    private void configurarColumnas() {
        // Columnas normales: muestran datos del modelo
        tbcIdCancion.setCellValueFactory(new PropertyValueFactory<>("IdCancion"));
        tbcNombreCancion.setCellValueFactory(new PropertyValueFactory<>("Nombre"));
        tbcArtistaCancion.setCellValueFactory(new PropertyValueFactory<>("Artista"));
        tbcGeneroCancion.setCellValueFactory(new PropertyValueFactory<>("Genero"));

        tbcIdCancionFavoritos.setCellValueFactory(new PropertyValueFactory<>("IdCancion"));
        tbcNombreCancionFavoritos.setCellValueFactory(new PropertyValueFactory<>("Nombre"));
        tbcArtistaCancionFavoritos.setCellValueFactory(new PropertyValueFactory<>("Artista"));
        tbcGeneroCancionFavoritos.setCellValueFactory(new PropertyValueFactory<>("Genero"));

        // Columna de favoritos: conecta el checkbox con el valor favorito de la canción
        tbcFavoritos.setCellValueFactory(cellData -> cellData.getValue().favoritoProperty());
        tbcEliminarFavoritos.setCellValueFactory(cellData2 -> cellData2.getValue().favoritoProperty());
        // Hace que se vea un checkbox en vez de texto
        tbcFavoritos.setCellFactory(CheckBoxTableCell.forTableColumn(tbcFavoritos));
        tbcEliminarFavoritos.setCellFactory(CheckBoxTableCell.forTableColumn(tbcEliminarFavoritos));
        tbcFavoritos.setEditable(true);
        tbcEliminarFavoritos.setEditable(true);
    }

    /**
     * Inyecta la conexión a la BD, inicializa el servicio de usuario y activa
     * el arrastre de la ventana.
     *
     * @param conexionBD conexión activa a la base de datos
     */
    public void setConexion(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
        this.servicioUsuario = new ServicioUsuario(conexionBD);
        ArrastrarVentanasUtilidad.arrastrarVentana(ventanaUsuario, obtenerStage());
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
        imgCerrar.setImage(new Image(Objects.requireNonNull(getClass().getClassLoader().getResourceAsStream(rutaCerrar))));
        imgMinimizar.setImage(new Image(Objects.requireNonNull(getClass().getClassLoader().getResourceAsStream(rutaMinimizar))));
    }

    /**
     * Inyecta el usuario en sesión y termina de configurar la ventana: rellena
     * el combo de géneros, escribe el nombre en el lateral, aplica el clip
     * circular a las dos imágenes de perfil, carga la foto del usuario si tiene
     * y carga las canciones desde la BD.
     *
     * @param usuarioSesion el usuario que acaba de iniciar sesión
     */
    public void setUsuarioSesion(UsuarioModelo usuarioSesion) {
        this.usuarioSesion = usuarioSesion;
        cbGenero.getItems().add("");
        cbGenero.getItems().addAll(servicioUsuario.obtenerGeneros());

        // Nombre en el lateral
        lbNombreUsuarioLateral.setText(usuarioSesion.getUsuario());

        // Clip circular para la foto del lateral.
        // Lo hacemos 8px más pequeño (4px de margen por cada lado) para que la imagen no tape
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

        cargarCanciones();
    }

    /**
     * Obtiene el Stage actual a partir de la escena cargada en la ventana.
     *
     * @return el Stage de la ventana de usuario
     */
    private Stage obtenerStage() {
        stage = (Stage) ventanaUsuario.getScene().getWindow();
        return stage;
    }

    /**
     * Cambia a la pestaña Explorar al hacer clic en la opción del menú lateral.
     */
    @FXML
    private void onMouseClicked_paneExplorar() {
        tbpGeneral.getSelectionModel().select(0);
    }

    /**
     * Cambia a la pestaña Favoritos al hacer clic en la opción del menú
     * lateral.
     */
    @FXML
    private void onMouseClicked_paneFavoritos() {
        tbpGeneral.getSelectionModel().select(1);
    }

    /**
     * Cambia a la pestaña Ajustes al hacer clic en la opción del menú lateral.
     */
    @FXML
    private void onMouseClicked_paneAjustes() {
        tbpGeneral.getSelectionModel().select(2);
    }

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
     * Selecciona la canción anterior en la tabla activa al pulsar el botón
     * Atrás.
     */
    @FXML
    private void onMouseClicked_imgAtras() {
        if (tablaActiva != null) {
            tablaActiva.getSelectionModel().selectPrevious();
        }
    }

    /**
     * Pausa o reanuda la canción al pulsar el botón Play/Pause. Lee el estado
     * del MediaPlayer ANTES de cambiarlo para pintar el icono contrario al
     * actual.
     */
    @FXML
    private void onMouseClicked_imgPlayPause() {
        if (reproductorUtilidad.getMediaPlayer() != null) {
            // Leemos el estado ANTES de cambiar, porque MediaPlayer no actualiza 
            // su estado inmediatamente al llamar a pause()/play()
            boolean estaReproduciendo = reproductorUtilidad.getMediaPlayer().getStatus() == MediaPlayer.Status.PLAYING;
            reproductorUtilidad.pausarReanudar();

            String ruta;
            if (estaReproduciendo) {
                // Estaba reproduciendo → acaba de pausar → mostramos icono de play
                ruta = "botones/reproducir.png";
            } else {
                // Estaba pausado → acaba de reproducir → mostramos icono de pausa
                ruta = "botones/pausar.png";
            }
            imgPlayPause.setImage(new Image(getClass().getClassLoader().getResourceAsStream(ruta)));
        } else {
            reproductorUtilidad.pausarReanudar();
        }
    }

    /**
     * Selecciona la canción siguiente en la tabla activa al pulsar el botón
     * Siguiente.
     */
    @FXML
    private void onMouseClicked_imgSiguiente() {
        if (tablaActiva != null) {
            tablaActiva.getSelectionModel().selectNext();
        }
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

    /**
     * Abre el selector de imagen para cambiar la foto de perfil del usuario. La
     * utilidad de copia segura se encarga de copiar primero la nueva y solo
     * después borrar la anterior, para que el usuario nunca se quede sin foto.
     * Si la BD se actualiza correctamente, se reflejan las nuevas imágenes en
     * pantalla.
     */
    @FXML
    private void onMouseClicked_CambiarFoto() {
        stage = obtenerStage();
        // La utilidad copia la nueva foto y solo si va bien borra la anterior.
        // Devuelve null si el usuario canceló, si ya existía una imagen con ese nombre o si hubo un error de IO.
        String nuevaRuta = copiarArchivosRuta.cambiarFotoPerfilEnDisco(stage, usuarioSesion.getFotoPerfil());

        if (nuevaRuta != null) {
            // Si la operación fue correcta, actualizamos la BD, el modelo y las imágenes en pantalla
            if (servicioUsuario.actualizarFotoPerfilEnBD(usuarioSesion.getIdUsuario(), nuevaRuta)) {
                usuarioSesion.setFotoPerfil(nuevaRuta);
                Image foto = new Image(new File(nuevaRuta).toURI().toString());
                imgPerfil.setImage(foto);
                imgPerfilLateral.setImage(foto);
                AlertaUtilidad.exito("Foto actualizada", "Foto de perfil cambiada correctamente", stage);
            }
        }
    }

    /**
     * Cierra la sesión del usuario: para la música, limpia las escenas del
     * gestor de temas y vuelve a la ventana de inicio de sesión.
     */
    @FXML
    private void onMouseClicked_CerrarSesion() {
        if (conexionBD != null) {
            reproductorUtilidad.parar();
        }
        // Limpia las escenas antiguas para no acumularlas en cada inicio de sesión
        gestorTema.limpiarEscenas();
        stage = obtenerStage();
        stage.close();

        AbrirVentanaUtilidad.SESION.abrirSegunTipo(conexionBD, gestorTema);
    }

    /**
     * Carga las canciones desde la BD, marca cuáles son favoritas del usuario,
     * añade el listener a cada BooleanProperty para guardar los cambios en la
     * BD y reconstruir Favoritos, envuelve la lista en una FilteredList para el
     * buscador y configura los listeners de selección de las dos tablas.
     */
    private void cargarCanciones() {
        // LISTA RAÍZ: la única lista que contiene las canciones "de verdad" de la sesión.
        // Se crea aquí desde la BD y vive en memoria mientras la ventana esté abierta.
        // Todo lo demás (filteredlist de Explorar, lista de Favoritos) son envoltorios
        // o listas nuevas que apuntan a estas mismas canciones.
        // Es ObservableList y no ArrayList porque la TableView necesita una lista que
        // le avise de los cambios para repintarse sola.
        ObservableList<CancionModelo> cancionModelo = servicioUsuario.obtenerCanciones();

        // IDs favoritos en un HashSet en vez de List para que la comprobación sea
        // directa.
        HashSet<Integer> idsFavoritos = servicioUsuario.obtenerIdsFavoritos(usuarioSesion.getIdUsuario());

        // Bucle de preparación: se ejecuta UNA SOLA VEZ, al abrir la ventana.
        for (CancionModelo cancion : cancionModelo) {

            // Marca el estado inicial del favorito según el HashSet.
            // Aquí todavía no hay listener enganchado, así que esta línea no dispara nada.
            cancion.setFavorito(idsFavoritos.contains(cancion.getIdCancion()));

            // Engancha el listener al BooleanProperty de ESTA canción concreta.
            // El listener vive en la canción, no en ninguna tabla. Da igual desde qué
            // tabla se marque/desmarque el check: lo que cambia es la propiedad del
            // objeto canción, y eso es lo que dispara el listener.
            cancion.favoritoProperty().addListener((obs, oldVal, seleccionado) -> {
                if (seleccionado) {
                    servicioUsuario.anadirFavorito(usuarioSesion.getIdUsuario(), cancion.getIdCancion());
                } else {
                    servicioUsuario.eliminarFavorito(usuarioSesion.getIdUsuario(), cancion.getIdCancion());
                }
                // Reconstruye la tabla Favoritos para que aparezca o desaparezca la fila.
                // El check de la OTRA tabla se actualiza solo gracias al binding del
                // CheckBoxTableCell con la BooleanProperty, sin código extra.
                cargarFavoritos();
            });
        }

        // Envuelve la lista raíz en un FilteredList para aplicarle el buscador y el género
        // sin modificarla. La FilteredList no copia, solo enseña lo que pasa el predicado.
        cancionesFiltradas = new FilteredList<>(cancionModelo);
        tbvExplorar.setItems(cancionesFiltradas);

        // Listeners de selección de ambas tablas (para reproducir al hacer click en una fila).
        configurarListenerTabla(tbvExplorar, tbvFavoritos);
        configurarListenerTabla(tbvFavoritos, tbvExplorar);

        // Construye y muestra por primera vez la tabla Favoritos.
        cargarFavoritos();
    }

    /**
     * Reconstruye la tabla Favoritos a partir de la lista raíz de canciones,
     * filtrando solo las que tienen el favorito marcado. Las canciones se
     * comparten por referencia, así que cualquier cambio se refleja en las dos
     * tablas.
     */
    private void cargarFavoritos() {
        // Lista NUEVA y vacía solo para la tabla Favoritos.
        // Es necesaria porque cada TableView necesita su propia lista: la de Explorar
        // contiene todas las canciones, así que no sirve para mostrar solo las favoritas.
        // OJO: es OTRA lista distinta de la raíz, no la misma; lo que comparten son
        // las canciones que apuntan dentro (referencias compartidas, no copias).
        ObservableList<CancionModelo> favoritos = FXCollections.observableArrayList();

        // Recorre la lista RAÍZ (la misma que envuelve cancionesFiltradas).
        // getSource() devuelve esa lista raíz sin aplicar el filtro de buscador/género.
        // Si recorriéramos cancionesFiltradas directamente, y el usuario hubiera escrito
        // algo en el buscador, se perderían los favoritos que no coinciden con la búsqueda.
        for (CancionModelo cancion : cancionesFiltradas.getSource()) {

            // Añade las canciones que tengan el check marcado.
            // No se copia el objeto, se añade la MISMA referencia que ya está en la raíz.
            // Por eso cambiar un atributo de la canción se ve desde las dos tablas.
            if (cancion.isFavorito()) {
                favoritos.add(cancion);
            }
        }

        // Envuelve la lista de favoritos en otra FilteredList para que también admita
        // el filtro de buscador y género.
        favoritosFiltrados = new FilteredList<>(favoritos);
        tbvFavoritos.setItems(favoritosFiltrados);
    }

    /**
     * Añade el listener de selección a una de las dos tablas. Al seleccionar
     * una canción, se reproduce, se muestra la portada, se configura el slider
     * y se limpia la selección de la otra tabla. Si la canción no se puede
     * reproducir (archivo borrado, corrupto...), avisa al usuario sin romper la
     * app.
     *
     * @param tabla la tabla que se quiere configurar
     * @param tabla2 la otra tabla (para limpiar su selección al cambiar la
     * activa)
     */
    private void configurarListenerTabla(TableView<CancionModelo> tabla, TableView<CancionModelo> tabla2) {
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, seleccionada) -> {
            if (seleccionada != null) {
                // Guarda la canción seleccionada y la tabla activa para los botones anterior/siguiente
                cancionReproduciendo = seleccionada;
                tablaActiva = tabla;

                // Limpia la selección de la otra tabla para evitar confusión
                tabla2.getSelectionModel().clearSelection();

                // Reproduce la canción seleccionada. Si falla (archivo borrado, 
                //corrupto, etc.)
                // avisamos al usuario y no seguimos configurando slider/volumen 
                //para no provocar errores con valores nulos.
                boolean reproducidaOk = reproductorUtilidad.reproducir(seleccionada.getRutaCancion());
                if (!reproducidaOk) {
                    AlertaUtilidad.error("Error de reproducción",
                            "No se pudo reproducir la canción. El archivo puede haber sido movido o eliminado del disco.",
                            obtenerStage());
                    imgPortada.setImage(null);
                    return;
                }

                // La canción acaba de empezar → mostramos el icono de pausa
                imgPlayPause.setImage(new Image(getClass().getClassLoader().getResourceAsStream("botones/pausar.png")));

                // Muestra la portada si existe, si no (o si el archivo fue borrado) la deja vacía
                if (seleccionada.getRutaImagen() != null && !seleccionada.getRutaImagen().isEmpty()) {
                    File archivo = new File(seleccionada.getRutaImagen());
                    if (archivo.exists()) {
                        imgPortada.setImage(new Image(archivo.toURI().toString()));
                    } else {
                        imgPortada.setImage(null);
                    }
                } else {
                    imgPortada.setImage(null);
                }

                // Configura el slider con la duración de la nueva canción
                configurarSlider();

                // Aplica el volumen actual al nuevo MediaPlayer
                reproductorUtilidad.getMediaPlayer().setVolume(sldVolumen.getValue() / 100.0);

                // Al terminar la canción, selecciona la siguiente automáticamente
                reproductorUtilidad.getMediaPlayer().setOnEndOfMedia(() -> {
                    tabla.getSelectionModel().selectNext();
                });
            }
        });
    }

    /**
     * Se dispara al soltar una tecla en el campo de búsqueda y refresca el
     * filtro de las dos tablas.
     */
    @FXML
    private void onKeyReleased_tfBuscador() {
        filtrarCanciones();
    }

    /**
     * Se dispara al cambiar el género seleccionado en el combo y refresca el
     * filtro de las dos tablas.
     */
    @FXML
    private void onAction_cbGenero() {
        filtrarCanciones();
    }

    /**
     * Aplica el predicado de filtrado a las dos tablas (Explorar y Favoritos)
     * para reflejar los criterios actuales del buscador y del género.
     */
    private void filtrarCanciones() {
        // Cada vez que el usuario escribe o cambia el género, se llama a crearPredicate()
        // que devuelve la regla. setPredicate se la asigna a la FilteredList, que la aplica
        // a cada canción y decide cuáles se muestran (true) y cuáles se ocultan (false).
        cancionesFiltradas.setPredicate(crearPredicate());
        if (favoritosFiltrados != null) {
            favoritosFiltrados.setPredicate(crearPredicate());
        }
    }

    /**
     * Construye y devuelve la regla de filtrado (Predicate) usando el texto del
     * buscador y el género seleccionado en el momento de la llamada. Se
     * reutiliza para las dos tablas (Explorar y Favoritos) para que apliquen el
     * mismo filtro.
     *
     * @return predicado que devuelve true si la canción cumple ambos criterios
     */
    private Predicate<CancionModelo> crearPredicate() {
        // "cancionEvaluada" es cada canción que la FilteredList irá pasando por la regla una a una.
        // "devolverPredicate" guarda la regla entera para devolverla al setPredicate().
        Predicate<CancionModelo> devolverPredicate = cancionEvaluada -> {

            // Recoge lo que el usuario ha escrito y el género seleccionado en ese momento
            String texto = tfBuscador.getText().toLowerCase();
            String genero = cbGenero.getValue();

            // Evita errores si la BD devuelve campos vacíos
            String nombre = "";
            if (cancionEvaluada.getNombre() != null) {
                nombre = cancionEvaluada.getNombre().toLowerCase();
            }

            String artista = "";
            if (cancionEvaluada.getArtista() != null) {
                artista = cancionEvaluada.getArtista().toLowerCase();
            }

            String generoCancion = "";
            if (cancionEvaluada.getGenero() != null) {
                generoCancion = cancionEvaluada.getGenero();
            }

            // true si el texto buscado aparece en el nombre o el artista (o el buscador está vacío)
            boolean coincideTexto = texto.isEmpty()
                    || nombre.contains(texto)
                    || artista.contains(texto);

            // true si el género coincide con el seleccionado (o no hay género seleccionado)
            boolean coincideGenero = genero == null || genero.isEmpty()
                    || generoCancion.equals(genero);

            // La FilteredList recibe este true o false y decide si muestra o oculta la canción
            return coincideTexto && coincideGenero;
        };

        // Devuelve la regla al setPredicate() para que la aplique a la lista
        return devolverPredicate;
    }

    /**
     * Configura el slider de progreso de la canción actual: lo resetea al
     * cambiar de canción, ajusta su máximo cuando se conoce la duración total y
     * lo actualiza continuamente mientras suena. También permite saltar a otro
     * punto haciendo clic o arrastrando.
     */
    private void configurarSlider() {
        // Resetea el slider al cambiar de canción
        sldProgreso.setValue(0);

        // Se ejecuta una vez cuando el archivo está cargado y se conoce la duración total
        reproductorUtilidad.getMediaPlayer().setOnReady(()
                -> sldProgreso.setMax(reproductorUtilidad.getMediaPlayer().getTotalDuration().toSeconds())
        );

        // Se ejecuta continuamente mientras suena la canción para actualizar el slider y el tiempo
        reproductorUtilidad.getMediaPlayer().currentTimeProperty().addListener((obs, oldValue, actual) -> {
            // Solo actualiza el slider si el usuario no lo está arrastrando
            if (!sldProgreso.isValueChanging()) {
                sldProgreso.setValue(actual.toSeconds());
            }

            // Calcula y muestra el tiempo restante
            Duration total = reproductorUtilidad.getMediaPlayer().getTotalDuration();
            Duration restante = total.subtract(actual);
            int minutos = (int) restante.toMinutes();
            int segundos = (int) restante.toSeconds() % 60;
            // %02d garantiza que los segundos siempre tengan dos dígitos (ej: 2:05)
            lbTiempo.setText(String.format("%d:%02d", minutos, segundos));
        });

        // Cuando el usuario suelta el slider tras arrastrarlo, salta a esa posición
        sldProgreso.valueChangingProperty().addListener((obs, oldValue, cambiando) -> {
            if (!cambiando) {
                reproductorUtilidad.getMediaPlayer().seek(Duration.seconds(sldProgreso.getValue()));
            }
        });

        // Cuando el usuario hace click en el slider, salta a esa posición
        sldProgreso.setOnMousePressed(event
                -> reproductorUtilidad.getMediaPlayer().seek(Duration.seconds(sldProgreso.getValue()))
        );
    }

    /**
     * Configura el slider de volumen: lo inicializa al 50% y añade un listener
     * que actualiza el volumen del reproductor activo y cambia el icono según
     * el nivel (mute, bajo o alto).
     */
    private void configurarVolumen() {
        sldVolumen.setMin(0);
        sldVolumen.setMax(100);
        sldVolumen.setValue(50);

        // Actualiza el volumen del reproductor y el icono cuando cambia el slider
        sldVolumen.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (reproductorUtilidad.getMediaPlayer() != null) {
                reproductorUtilidad.getMediaPlayer().setVolume(newVal.doubleValue() / 100.0);
            }

            if (newVal.doubleValue() == 0) {
                lbVolumen.setText("🔇");
            } else if (newVal.doubleValue() < 50) {
                lbVolumen.setText("🔉");
            } else {
                lbVolumen.setText("🔊");
            }
        });
    }
}
