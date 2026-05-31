package com.proyecto.fct.kasper.servicios;

import com.proyecto.fct.kasper.dao.ConexionBD;
import com.proyecto.fct.kasper.dao.ConsultasBD;
import com.proyecto.fct.kasper.modelos.CancionModelo;
import javafx.collections.ObservableList;

import java.util.List;

/**
 * Clase base abstracta con los métodos compartidos entre ServicioAdministrador
 * y ServicioUsuario. Solo contiene la lógica común a los dos roles: obtener
 * canciones, obtener géneros y actualizar la foto de perfil.
 *
 * Cada servicio concreto extiende esta clase y añade sus métodos específicos
 * (los servicios de usuario añaden la gestión de favoritos, y el de
 * administrador añade la gestión completa de usuarios y canciones).
 */
public abstract class ServicioBase {

    /**
     * Conexión activa a la base de datos.
     */
    protected final ConexionBD conexionBD;
    /**
     * DAO con las consultas SQL.
     */
    protected final ConsultasBD consultasBD;
    /**
     * Lista de canciones cargadas en memoria, compartida con las clases hijas.
     */
    protected ObservableList<CancionModelo> canciones;

    /**
     * Constructor base que guarda la conexión a la BD e instancia el DAO de
     * consultas.
     *
     * @param conexionBD conexión activa a la base de datos
     */
    public ServicioBase(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
        this.consultasBD = new ConsultasBD();
    }

    // --- Perfil ---
    /**
     * Actualiza la ruta a la foto de perfil de un usuario en la base de datos.
     *
     * @param idUsuario identificador del usuario
     * @param rutaFoto nueva ruta absoluta a la foto
     * @return true si se actualizó correctamente, false si hubo error
     */
    public boolean actualizarFotoPerfilEnBD(int idUsuario, String rutaFoto) {
        return consultasBD.actualizarFotoPerfil(conexionBD, idUsuario, rutaFoto);
    }

    // --- Canciones ---
    /**
     * Devuelve la lista completa de canciones de la BD. La lista se guarda en
     * el campo "canciones" para que las clases hijas puedan modificarla más
     * tarde (añadir, editar, eliminar) sin tener que recargarla.
     *
     * @return una ObservableList con todas las canciones
     */
    public ObservableList<CancionModelo> obtenerCanciones() {
        canciones = consultasBD.obtenerCanciones(conexionBD);
        return canciones;
    }

    // --- Géneros ---
    /**
     * Devuelve la lista de géneros disponibles en la aplicación. La lista está
     * definida en el código como inmutable porque son fijos y no hace falta
     * gestionarlos desde la BD.
     *
     * @return lista inmutable con los géneros disponibles
     */
    public List<String> obtenerGeneros() {
        return List.of("Clasica", "Hip Hop", "Jazz", "Pop", "Reggaeton", "Rock");
    }
}
