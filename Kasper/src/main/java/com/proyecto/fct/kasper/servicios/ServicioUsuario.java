package com.proyecto.fct.kasper.servicios;

import com.proyecto.fct.kasper.dao.ConexionBD;
import com.proyecto.fct.kasper.modelos.CancionModelo;
import java.util.HashSet;
import javafx.collections.ObservableList;

/**
 * Servicio que gestiona las operaciones del usuario normal.
 *
 * Hereda de ServicioBase la gestión de canciones, géneros y foto de perfil, y
 * añade los métodos específicos del usuario: marcar canciones como favoritas,
 * quitar favoritos y consultar los favoritos del usuario.
 */
public class ServicioUsuario extends ServicioBase {

    /**
     * Crea el servicio de usuario con la conexión activa a la BD.
     *
     * @param conexionBD conexión activa a la base de datos
     */
    public ServicioUsuario(ConexionBD conexionBD) {
        super(conexionBD);
    }

    /**
     * Añade una canción a los favoritos de un usuario.
     *
     * @param idUsuario identificador del usuario
     * @param idCancion identificador de la canción
     */
    public void anadirFavorito(int idUsuario, int idCancion) {
        consultasBD.anadirFavorito(conexionBD, idUsuario, idCancion);
    }

    /**
     * Quita una canción de los favoritos de un usuario.
     *
     * @param idUsuario identificador del usuario
     * @param idCancion identificador de la canción
     */
    public void eliminarFavorito(int idUsuario, int idCancion) {
        consultasBD.eliminarFavorito(conexionBD, idUsuario, idCancion);
    }

    /**
     * Devuelve los ids de las canciones favoritas de un usuario.
     * Se usa al cargar el panel del usuario para marcar inicialmente los
     * checkboxes de las canciones que ya tenía marcadas como favoritas.
     *
     * @param idUsuario identificador del usuario
     * @return HashSet con los ids de las canciones favoritas
     */
    public HashSet<Integer> obtenerIdsFavoritos(int idUsuario) {
        return consultasBD.obtenerIdsFavoritos(conexionBD, idUsuario);
    }

    /**
     * Devuelve la lista completa de canciones favoritas de un usuario, con
     * todos los datos de cada canción para mostrarlos en la tabla Favoritos.
     *
     * @param idUsuario identificador del usuario
     * @return ObservableList con las canciones favoritas
     */
    public ObservableList<CancionModelo> obtenerFavoritos(int idUsuario) {
        return consultasBD.obtenerFavoritos(conexionBD, idUsuario);
    }
}
