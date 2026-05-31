package com.proyecto.fct.kasper.modelos;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

/**
 * Representa a una canción de la aplicación. Contiene los datos (id, nombre,
 * artista, género y las rutas en disco al MP3 y a la portada) que se guardan en
 * la tabla "canciones" de la base de datos.
 *
 * Además incluye una BooleanProperty "favorito" que NO se guarda en la BD, sino
 * que se usa para que los checkbox de las tablas Explorar y Favoritos estén
 * sincronizados automáticamente. Cuando el usuario marca o desmarca el check,
 * la propiedad cambia y los dos paneles se enteran a la vez.
 */
public class CancionModelo {

    // Declaración de variables
    private int idCancion;
    private String nombre;
    private String artista;
    private String genero;
    private String rutaCancion;
    private String rutaImagen;

    /**
     * Propiedas observable que indica si la canción está marcada como favorita.
     * se usa para que los checkbox de la tabla se sincronizen automáticamente.
     */
    private final BooleanProperty favorito = new SimpleBooleanProperty(false);

    /**
     * Constructor sin favorito: crea una canción con favorito en false por
     * defecto. Sirve para cuando se carga la lista de canciones desde la base
     * de datos, porque las canciones no guardan el favorito (eso depende de
     * cada usuario).
     *
     * @param idCancion identificador único de la canción
     * @param nombre título de la canción
     * @param artista artista o banda
     * @param genero género musical (puede ser null si no se especifica)
     * @param rutaCancion ruta absoluta al archivo MP3 en disco
     * @param rutaImagen ruta absoluta a la portada en disco (puede ser null)
     */
    public CancionModelo(int idCancion, String nombre, String artista, String genero, String rutaCancion, String rutaImagen) {
        this(idCancion, nombre, artista, genero, rutaCancion, rutaImagen, false);
    }

    /**
     * Constructor completo con favorito: es el único que asigna realmente los
     * atributos. Lo usa el DAO al cargar la lista de favoritos de un usuario,
     * donde sí se sabe que ya están marcados.
     *
     * @param idCancion identificador único de la canción
     * @param nombre título de la canción
     * @param artista artista o banda
     * @param genero género musical (puede ser null)
     * @param rutaCancion ruta absoluta al MP3 en disco
     * @param rutaImagen ruta absoluta a la portada en disco (puede ser null)
     * @param favorito si la canción se debe crear ya marcada como favorita
     */
    public CancionModelo(int idCancion, String nombre, String artista, String genero, String rutaCancion, String rutaImagen, boolean favorito) {
        this.idCancion = idCancion;
        this.nombre = nombre;
        this.artista = artista;
        this.genero = genero;
        this.rutaCancion = rutaCancion;
        this.rutaImagen = rutaImagen;
        this.favorito.set(favorito);
    }

    /**
     * @return el identificador único de la canción
     */
    public int getIdCancion() {
        return idCancion;
    }

    /**
     * @return el título de la canción
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * @return el nombre del artista o banda
     */
    public String getArtista() {
        return artista;
    }

    /**
     * @return el género musical, o null si no se ha especificado
     */
    public String getGenero() {
        return genero;
    }

    /**
     * @return la ruta absoluta al archivo MP3 en disco
     */
    public String getRutaCancion() {
        return rutaCancion;
    }

    /**
     * @return la ruta absoluta a la portada en disco, o null si no tiene
     */
    public String getRutaImagen() {
        return rutaImagen;
    }

    /**
     * @return true si la canción está marcada como favorita para el usuario
     * actual
     */
    public boolean isFavorito() {
        return favorito.get();
    }

    /**
     * Devuelve la BooleanProperty del favorito. Se usa para enlazar (binding)
     * los checkbox de las tablas con el estado favorito de la canción, de modo
     * que se sincronicen automáticamente.
     *
     * @return la propiedad observable del favorito
     */
    public BooleanProperty favoritoProperty() {
        return favorito;
    }

    /**
     * Cambia el identificador de la canción.
     *
     * @param idCancion el nuevo identificador
     */
    public void setIdCancion(int idCancion) {
        this.idCancion = idCancion;
    }

    /**
     * Cambia el título de la canción.
     *
     * @param nombre el nuevo título
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Cambia el artista de la canción.
     *
     * @param artista el nuevo artista
     */
    public void setArtista(String artista) {
        this.artista = artista;
    }

    /**
     * Cambia el género de la canción.
     *
     * @param genero el nuevo género (puede ser null)
     */
    public void setGenero(String genero) {
        this.genero = genero;
    }

    /**
     * Cambia la ruta al MP3.
     *
     * @param rutaCancion la nueva ruta
     */
    public void setRutaCancion(String rutaCancion) {
        this.rutaCancion = rutaCancion;
    }

    /**
     * Cambia la ruta a la portada.
     *
     * @param rutaImagen la nueva ruta (puede ser null)
     */
    public void setRutaImagen(String rutaImagen) {
        this.rutaImagen = rutaImagen;
    }

    /**
     * Marca o desmarca la canción como favorita. Al cambiar este valor, los
     * checkbox enlazados a esta propiedad se actualizan automáticamente en
     * todas las tablas que muestren esta canción.
     *
     * @param favorito true para marcar como favorita, false para desmarcar
     */
    public void setFavorito(boolean favorito) {
        this.favorito.set(favorito);
    }
}
