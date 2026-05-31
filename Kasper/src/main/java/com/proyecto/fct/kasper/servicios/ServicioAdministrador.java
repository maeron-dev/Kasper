package com.proyecto.fct.kasper.servicios;

import com.proyecto.fct.kasper.dao.ConexionBD;
import com.proyecto.fct.kasper.modelos.CancionModelo;
import com.proyecto.fct.kasper.modelos.UsuarioModelo;
import com.proyecto.fct.kasper.utilidades.CopiarArchivosRutaUtilidad;
import javafx.collections.ObservableList;

/**
 * Servicio del administrador.
 *
 * Hereda de ServicioBase la gestión de canciones, géneros y foto de perfil, y
 * añade las operaciones exclusivas del administrador: CRUD completo de usuarios
 * y CRUD completo de canciones. Mantiene en memoria la lista de usuarios para
 * actualizar la tabla del panel sin tener que recargar de la BD cada vez.
 *
 * Al eliminar canciones o usuarios con foto de perfil, también borra los archivos
 * correspondientes del disco para no dejarlos huérfanos.
 */
public class ServicioAdministrador extends ServicioBase {

    // Lista de usuarios en memoria para actualizar la tabla sin recargar de la BD
    private ObservableList<UsuarioModelo> usuarios;

    // Utilidad para eliminar archivos del disco al borrar canciones
    private final CopiarArchivosRutaUtilidad copiarArchivosRuta = new CopiarArchivosRutaUtilidad();

    /**
     * Crea el servicio de administrador con la conexión activa a la BD.
     *
     * @param conexionBD conexión activa a la base de datos
     */
    public ServicioAdministrador(ConexionBD conexionBD) {
        super(conexionBD);
    }

    // --- Usuarios ---

    /**
     * Devuelve la lista completa de usuarios y la guarda en memoria. La misma
     * lista la pinta la TableView, así que cualquier cambio que se haga después
     * (añadir, editar, eliminar) se refleja automáticamente.
     *
     * @return ObservableList con todos los usuarios registrados
     */
    public ObservableList<UsuarioModelo> obtenerUsuarios() {
        usuarios = consultasBD.obtenerUsuarios(conexionBD);
        return usuarios;
    }

    /**
     * Crea un usuario nuevo en la BD y, si va bien, lo añade a la lista en
     * memoria para que la tabla se actualice sola.
     *
     * @param nombre     nombre de usuario (debe ser único)
     * @param contrasena contraseña en texto plano (se hashea en el DAO)
     * @param tipo       rol del usuario ("usuario" o "administrador")
     * @return el UsuarioModelo creado, o null si hubo error
     */
    public UsuarioModelo anadirUsuario(String nombre, String contrasena, String tipo) {
        UsuarioModelo usuarioNuevo = consultasBD.anadirUsuario(conexionBD, nombre, contrasena, tipo);
        if (usuarioNuevo != null && usuarios != null) {
            usuarios.add(usuarioNuevo);
        }
        return usuarioNuevo;
    }

    /**
     * Actualiza los datos de un usuario en la BD y, si va bien, sustituye el
     * usuario antiguo por el nuevo en la lista en memoria. Recorre la lista
     * buscando por id; como el id es PRIMARY KEY, solo hay una coincidencia.
     *
     * @param id         identificador del usuario a actualizar
     * @param nombre     nuevo nombre de usuario
     * @param contrasena nueva contraseña en texto plano (se hashea en el DAO)
     * @param tipo       nuevo tipo ("usuario" o "administrador")
     * @return el UsuarioModelo actualizado, o null si hubo error
     */
    public UsuarioModelo actualizarUsuario(int id, String nombre, String contrasena, String tipo) {
        UsuarioModelo usuarioActualizar = consultasBD.actualizarUsuario(conexionBD, id, nombre, contrasena, tipo);
        if (usuarioActualizar != null && usuarios != null) {
            for (int i = 0; i < usuarios.size(); i++) {
                if (usuarios.get(i).getIdUsuario() == id) {
                    usuarios.set(i, usuarioActualizar);
                }
            }
        }
        return usuarioActualizar;
    }

    /**
     * Elimina un usuario de la BD, borra su foto de perfil del disco (si tenía)
     * y lo quita de la lista en memoria para que la tabla se actualice sola.
     * Los favoritos del usuario se eliminan automáticamente por la BD gracias
     * a las claves foráneas con ON DELETE CASCADE.
     *
     * @param usuario el usuario a eliminar
     * @return true si se eliminó correctamente, false si hubo error
     */
    public boolean eliminarUsuario(UsuarioModelo usuario) {
        if (consultasBD.eliminarUsuario(conexionBD, usuario.getIdUsuario())) {
            // Borrar la foto de perfil del disco si tenía una.
            if (usuario.getFotoPerfil() != null && !usuario.getFotoPerfil().isEmpty()) {
                copiarArchivosRuta.eliminarArchivoCancion(usuario.getFotoPerfil());
            }
            if (usuarios != null) {
                usuarios.remove(usuario);
            }
            return true;
        }
        return false;
    }

    // --- Canciones (solo admin puede añadir, editar y eliminar) ---

    /**
     * Comprueba si ya existe una canción con el mismo nombre y artista.
     * Se usa antes de añadir una nueva para evitar duplicados.
     *
     * @param nombre  nombre de la canción
     * @param artista nombre del artista
     * @return true si ya existe esa pareja nombre/artista, false si no
     */
    public boolean existeCancion(String nombre, String artista) {
        return consultasBD.existeCancion(conexionBD, nombre, artista);
    }

    /**
     * Añade una canción nueva a la BD y, si va bien, la añade a la lista en
     * memoria para que la tabla se actualice sola.
     *
     * @param nombre      título de la canción
     * @param artista     nombre del artista
     * @param genero      género musical (puede ser null o vacío)
     * @param rutaCancion ruta al MP3 ya copiado
     * @param rutaImagen  ruta a la portada ya copiada (puede ser null)
     * @return la CancionModelo creada, o null si hubo error
     */
    public CancionModelo anadirCancion(String nombre, String artista, String genero, String rutaCancion, String rutaImagen) {
        CancionModelo cancionNueva = consultasBD.anadirCancion(conexionBD, nombre, artista, genero, rutaCancion, rutaImagen);
        if (cancionNueva != null && canciones != null) {
            canciones.add(cancionNueva);
        }
        return cancionNueva;
    }

    /**
     * Actualiza los datos de una canción en la BD y, si va bien, sustituye la
     * canción antigua por la nueva en la lista en memoria.
     *
     * @param id          identificador de la canción a actualizar
     * @param nombre      nuevo título
     * @param artista     nuevo artista
     * @param genero      nuevo género (puede ser null o vacío)
     * @param rutaCancion nueva ruta al MP3
     * @param rutaImagen  nueva ruta a la portada (puede ser null o vacía)
     * @return la CancionModelo actualizada, o null si hubo error
     */
    public CancionModelo actualizarCancion(int id, String nombre, String artista, String genero, String rutaCancion, String rutaImagen) {
        CancionModelo cancionActualizar = consultasBD.actualizarCancion(conexionBD, id, nombre, artista, genero, rutaCancion, rutaImagen);
        if (cancionActualizar != null && canciones != null) {
            for (int i = 0; i < canciones.size(); i++) {
                if (canciones.get(i).getIdCancion() == id) {
                    canciones.set(i, cancionActualizar);
                }
            }
        }
        return cancionActualizar;
    }

    /**
     * Elimina una canción de la BD, borra el archivo MP3 y la portada del disco
     * y la quita de la lista en memoria. Los favoritos asociados a la canción
     * se eliminan automáticamente por la BD gracias a las claves foráneas con
     * ON DELETE CASCADE.
     *
     * @param cancion la canción a eliminar
     * @return true si se eliminó correctamente, false si hubo error
     */
    public boolean eliminarCancion(CancionModelo cancion) {
        if (consultasBD.eliminarCancion(conexionBD, cancion.getIdCancion())) {
            if (cancion.getRutaCancion() != null && !cancion.getRutaCancion().isEmpty()) {
                copiarArchivosRuta.eliminarArchivoCancion(cancion.getRutaCancion());
            }
            if (cancion.getRutaImagen() != null && !cancion.getRutaImagen().isEmpty()) {
                copiarArchivosRuta.eliminarArchivoCancion(cancion.getRutaImagen());
            }
            if (canciones != null) {
                canciones.remove(cancion);
            }
            return true;
        }
        return false;
    }
}
