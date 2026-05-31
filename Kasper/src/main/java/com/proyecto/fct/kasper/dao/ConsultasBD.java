package com.proyecto.fct.kasper.dao;

import com.proyecto.fct.kasper.modelos.CancionModelo;
import com.proyecto.fct.kasper.modelos.UsuarioModelo;
import com.proyecto.fct.kasper.utilidades.BCryptUtilidad;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Centraliza todas las consultas SQL de la aplicación.
 *
 * Cada método recibe la conexión y devuelve los datos ya convertidos en modelos
 * (UsuarioModelo, CancionModelo) u ObservableList para que las tablas de JavaFX
 * se actualicen solas. Todas las consultas usan PreparedStatement para evitar
 * inyección SQL.
 *
 * Está dividido en tres bloques: métodos de usuarios, métodos de canciones y
 * métodos de favoritos.
 */
public class ConsultasBD {

    // <editor-fold desc="Métodos Usuarios">
    /**
     * Busca un usuario por su nombre y comprueba que la contraseña coincide con
     * el hash BCrypt almacenado. Se usa para el login.
     *
     * @param conexionBD la conexión activa a la BD
     * @param usuario nombre de usuario que se quiere autenticar
     * @param contrasena contraseña en texto plano introducida por el usuario
     * @return el UsuarioModelo si las credenciales son correctas, o null si no
     */
    public UsuarioModelo comprobarExistenciaUsuario(ConexionBD conexionBD, String usuario, String contrasena) {
        String consulta = "SELECT * FROM usuarios WHERE usuario = ?";

        try (PreparedStatement pstmnt = conexionBD.getConexion().prepareStatement(consulta)) {
            pstmnt.setString(1, usuario.trim());

            try (ResultSet resultado = pstmnt.executeQuery()) {
                if (resultado.next()) {
                    String contrasenaHash = resultado.getString("contrasena");

                    if (BCryptUtilidad.comprobarClaveHash(contrasena, contrasenaHash)) {
                        return new UsuarioModelo(
                                resultado.getInt("idusuario"),
                                resultado.getString("usuario"),
                                resultado.getString("contrasena"),
                                resultado.getString("tipo"),
                                resultado.getString("fotoPerfil")
                        );
                    }
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al realizar la conexión con la base de datos: " + ex.getMessage());
        }

        return null;
    }

    /**
     * Inserta un usuario nuevo en la BD. La contraseña se hashea con BCrypt
     * antes de guardarla. Se usa desde la ventana de registro.
     *
     * @param conexionBD la conexión activa a la BD
     * @param usuario nombre de usuario (debe ser único)
     * @param contrasena contraseña en texto plano (se hashea aquí)
     * @param tipo rol del usuario ("usuario" o "administrador")
     * @return true si el INSERT fue correcto, false si hubo error o el usuario
     * ya existía
     */
    public boolean registrarNuevoUsuario(ConexionBD conexionBD, String usuario, String contrasena, String tipo) {
        String consulta = "INSERT INTO usuarios (usuario, contrasena, tipo) VALUES (?, ?, ?)";

        try (PreparedStatement pstmnt = conexionBD.getConexion().prepareStatement(consulta)) {
            pstmnt.setString(1, usuario.trim());
            pstmnt.setString(2, BCryptUtilidad.generarClaveHash(contrasena));
            pstmnt.setString(3, tipo);

            int resultado = pstmnt.executeUpdate();
            return resultado > 0;
        } catch (SQLException ex) {
            System.err.println("Error al realizar la conexión con la base de datos: " + ex.getMessage());
        }

        return false;
    }

    /**
     * Devuelve la lista completa de usuarios registrados. Se usa para llenar la
     * tabla del panel de administración.
     *
     * @param conexionBD la conexión activa a la BD
     * @return una ObservableList con todos los usuarios
     */
    public ObservableList<UsuarioModelo> obtenerUsuarios(ConexionBD conexionBD) {
        ObservableList<UsuarioModelo> usuarios = FXCollections.observableArrayList();
        String consulta = "SELECT * FROM usuarios";

        try (PreparedStatement pstmnt = conexionBD.getConexion().prepareStatement(consulta)) {
            try (ResultSet resultado = pstmnt.executeQuery()) {
                while (resultado.next()) {
                    usuarios.add(new UsuarioModelo(
                            resultado.getInt("idusuario"),
                            resultado.getString("usuario"),
                            resultado.getString("contrasena"),
                            resultado.getString("tipo"),
                            resultado.getString("fotoPerfil")
                    ));
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al realizar la conexión con la base de datos: " + ex.getMessage());
        }

        return usuarios;
    }

    /**
     * Crea un usuario nuevo desde el panel de administración. La contraseña se
     * hashea con BCrypt. Si la inserción es correcta, devuelve el usuario
     * creado ya con su id generado por la BD.
     *
     * @param conexionBD la conexión activa a la BD
     * @param usuario nombre de usuario (debe ser único)
     * @param contrasena contraseña en texto plano (se hashea aquí)
     * @param tipo rol del usuario ("usuario" o "administrador")
     * @return el UsuarioModelo creado, o null si hubo error o el usuario ya
     * existía
     */
    public UsuarioModelo anadirUsuario(ConexionBD conexionBD, String usuario, String contrasena, String tipo) {
        String consulta = "INSERT INTO usuarios (usuario, contrasena, tipo) VALUES (?, ?, ?)";

        try (PreparedStatement pstmnt = conexionBD.getConexion().prepareStatement(consulta)) {
            pstmnt.setString(1, usuario.trim());
            String claveHasheada = BCryptUtilidad.generarClaveHash(contrasena);
            pstmnt.setString(2, claveHasheada);
            pstmnt.setString(3, tipo.trim());

            int resultado = pstmnt.executeUpdate();

            if (resultado > 0) {
                Integer idusuario = obtenerIdUsuario(conexionBD, usuario);
                return new UsuarioModelo(idusuario, usuario, claveHasheada, tipo, null);
            }
        } catch (SQLException ex) {
            System.err.println("Error al realizar la conexión con la base de datos: " + ex.getMessage());
        }

        return null;
    }

    /**
     * Actualiza los datos de un usuario existente. La nueva contraseña se
     * hashea con BCrypt antes de guardarla. La foto de perfil se conserva (no
     * se cambia con este método).
     *
     * @param conexionBD la conexión activa a la BD
     * @param idusuario identificador del usuario a actualizar
     * @param usuario nuevo nombre de usuario
     * @param contrasena nueva contraseña en texto plano (se hashea aquí)
     * @param tipo nuevo rol ("usuario" o "administrador")
     * @return el UsuarioModelo actualizado, o null si hubo error
     */
    public UsuarioModelo actualizarUsuario(ConexionBD conexionBD, int idusuario, String usuario, String contrasena, String tipo) {
        String consulta = "UPDATE usuarios SET usuario = ?, contrasena = ?, tipo = ? WHERE idusuario = ?";

        try (PreparedStatement pstmnt = conexionBD.getConexion().prepareStatement(consulta)) {
            pstmnt.setString(1, usuario.trim());
            String claveHasheada = BCryptUtilidad.generarClaveHash(contrasena);
            pstmnt.setString(2, claveHasheada);
            pstmnt.setString(3, tipo.trim());
            pstmnt.setInt(4, idusuario);

            int resultado = pstmnt.executeUpdate();

            if (resultado > 0) {
                String fotoPerfil = obtenerFotoPerfil(conexionBD, idusuario);
                return new UsuarioModelo(idusuario, usuario, claveHasheada, tipo, fotoPerfil);
            }
        } catch (SQLException ex) {
            System.err.println("Error al realizar la conexión con la base de datos: " + ex.getMessage());
        }

        return null;
    }

    /**
     * Busca el id de un usuario a partir de su nombre. Método auxiliar usado
     * después de un INSERT para devolver el id que la BD acaba de generar.
     *
     * @param conexionBD la conexión activa a la BD
     * @param usuario nombre de usuario que se busca
     * @return el id del usuario, o null si no se encuentra
     */
    private Integer obtenerIdUsuario(ConexionBD conexionBD, String usuario) {
        String consulta = "SELECT idusuario FROM usuarios WHERE usuario = ?";

        try (PreparedStatement pstmnt = conexionBD.getConexion().prepareStatement(consulta)) {
            pstmnt.setString(1, usuario.trim());

            try (ResultSet rs = pstmnt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("idusuario");
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al realizar la conexión con la base de datos: " + ex.getMessage());
        }

        return null;
    }

    /**
     * Devuelve la ruta a la foto de perfil de un usuario. Método auxiliar usado
     * para conservar la foto al actualizar otros campos.
     *
     * @param conexionBD la conexión activa a la BD
     * @param idUsuario identificador del usuario
     * @return la ruta a la foto, o null si el usuario no tiene foto o no existe
     */
    private String obtenerFotoPerfil(ConexionBD conexionBD, int idUsuario) {
        String consulta = "SELECT fotoPerfil FROM usuarios WHERE idusuario = ?";
        try (PreparedStatement pstmnt = conexionBD.getConexion().prepareStatement(consulta)) {
            pstmnt.setInt(1, idUsuario);
            try (ResultSet rs = pstmnt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("fotoPerfil");
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al obtener fotoPerfil: " + ex.getMessage());
        }
        return null;
    }

    /**
     * Elimina un usuario de la BD. Como las claves foráneas están activas con
     * ON DELETE CASCADE, también se borran automáticamente sus favoritos.
     *
     * @param conexionBD la conexión activa a la BD
     * @param idusuario identificador del usuario a eliminar
     * @return true si se eliminó el usuario, false si no se encontró o hubo
     * error
     */
    public boolean eliminarUsuario(ConexionBD conexionBD, int idusuario) {
        String consulta = "DELETE FROM usuarios WHERE idusuario = ?";

        try (PreparedStatement pstmnt = conexionBD.getConexion().prepareStatement(consulta)) {
            pstmnt.setInt(1, idusuario);
            int resultado = pstmnt.executeUpdate();
            return resultado > 0;
        } catch (SQLException ex) {
            System.err.println("Error al realizar la conexión con la base de datos: " + ex.getMessage());
        }

        return false;
    }

    /**
     * Actualiza la ruta a la foto de perfil de un usuario en la BD.
     *
     * @param conexionBD la conexión activa a la BD
     * @param idUsuario identificador del usuario
     * @param rutaFoto nueva ruta absoluta a la foto en disco
     * @return true si se actualizó, false si hubo error
     */
    public boolean actualizarFotoPerfil(ConexionBD conexionBD, int idUsuario, String rutaFoto) {
        String consulta = "UPDATE usuarios SET fotoPerfil = ? WHERE idusuario = ?";
        try (PreparedStatement pstmnt = conexionBD.getConexion().prepareStatement(consulta)) {
            pstmnt.setString(1, rutaFoto);
            pstmnt.setInt(2, idUsuario);
            return pstmnt.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.err.println("Error al actualizar foto de perfil: " + ex.getMessage());
        }
        return false;
    }

    // </editor-fold>
    // <editor-fold desc="Métodos Canciones">
    /**
     * Devuelve la lista completa de canciones disponibles. Se usa para llenar
     * tanto la tabla Explorar del panel de usuario como la tabla del panel de
     * administración.
     *
     * @param conexionBD la conexión activa a la BD
     * @return una ObservableList con todas las canciones
     */
    public ObservableList<CancionModelo> obtenerCanciones(ConexionBD conexionBD) {
        ObservableList<CancionModelo> canciones = FXCollections.observableArrayList();
        String consulta = "SELECT * FROM canciones";

        try (PreparedStatement pstmnt = conexionBD.getConexion().prepareStatement(consulta)) {
            try (ResultSet resultado = pstmnt.executeQuery()) {
                while (resultado.next()) {
                    canciones.add(new CancionModelo(
                            resultado.getInt("idcancion"),
                            resultado.getString("nombre"),
                            resultado.getString("artista"),
                            resultado.getString("genero"),
                            resultado.getString("rutaCancion"),
                            resultado.getString("rutaImagen")
                    ));
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al realizar la conexión con la base de datos: " + ex.getMessage());
        }
        return canciones;
    }

    /**
     * Comprueba si ya existe una canción con el mismo nombre y artista. Se usa
     * antes de añadir una nueva para evitar duplicados.
     *
     * @param conexionBD la conexión activa a la BD
     * @param nombreCancion nombre de la canción a comprobar
     * @param artistaCancion nombre del artista a comprobar
     * @return true si ya existe esa pareja nombre/artista, false si no
     */
    public boolean existeCancion(ConexionBD conexionBD, String nombreCancion, String artistaCancion) {
        String consulta = "SELECT COUNT(*) as total FROM canciones WHERE nombre = ? AND artista = ?";

        try (PreparedStatement pstmnt = conexionBD.getConexion().prepareStatement(consulta)) {
            pstmnt.setString(1, nombreCancion.trim());
            pstmnt.setString(2, artistaCancion.trim());

            try (ResultSet rs = pstmnt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total") > 0;
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al realizar la conexión con la base de datos: " + ex.getMessage());
        }

        return false;
    }

    /**
     * Actualiza los datos de una canción existente.
     *
     * @param conexionBD la conexión activa a la BD
     * @param idCancion identificador de la canción a actualizar
     * @param nombreCancion nuevo título
     * @param artistaCancion nuevo artista
     * @param generoCancion nuevo género (puede ser null o vacío)
     * @param rutaCancion nueva ruta al MP3
     * @param rutaImagen nueva ruta a la portada (puede ser null o vacía)
     * @return la CancionModelo actualizada, o null si hubo error
     */
    public CancionModelo actualizarCancion(ConexionBD conexionBD, int idCancion, String nombreCancion,
            String artistaCancion, String generoCancion, String rutaCancion, String rutaImagen) {

        String consulta = "UPDATE canciones SET nombre = ?, artista = ?, genero = ?, rutaCancion = ?, rutaImagen = ? WHERE idcancion = ?";

        String genero = normalizarCampo(generoCancion);
        String imagen = normalizarCampo(rutaImagen);

        try (PreparedStatement pstmnt = conexionBD.getConexion().prepareStatement(consulta)) {
            pstmnt.setString(1, nombreCancion.trim());
            pstmnt.setString(2, artistaCancion.trim());
            pstmnt.setString(3, genero);
            pstmnt.setString(4, rutaCancion.trim());
            pstmnt.setString(5, imagen);
            pstmnt.setInt(6, idCancion);

            int resultado = pstmnt.executeUpdate();

            if (resultado > 0) {
                return new CancionModelo(idCancion, nombreCancion, artistaCancion, genero, rutaCancion, imagen);
            }

        } catch (SQLException ex) {
            System.err.println("Error al realizar la conexión con la base de datos: " + ex.getMessage());
        }

        return null;
    }

    /**
     * Inserta una canción nueva en el catálogo. Si la inserción es correcta,
     * devuelve la canción creada ya con su id generado por la BD.
     *
     * @param conexionBD la conexión activa a la BD
     * @param nombreCancion título de la canción
     * @param artistaCancion nombre del artista
     * @param generoCancion género (puede ser null o vacío)
     * @param rutaCancion ruta al MP3
     * @param rutaImagen ruta a la portada (puede ser null o vacía)
     * @return la CancionModelo creada, o null si hubo error
     */
    public CancionModelo anadirCancion(ConexionBD conexionBD, String nombreCancion, String artistaCancion,
            String generoCancion, String rutaCancion, String rutaImagen) {
        String consulta = "INSERT INTO canciones (nombre, artista, genero, rutaCancion, rutaImagen) VALUES (?, ?, ?, ?, ?)";

        String genero = normalizarCampo(generoCancion);
        String imagen = normalizarCampo(rutaImagen);

        try (PreparedStatement pstmnt = conexionBD.getConexion().prepareStatement(consulta)) {
            pstmnt.setString(1, nombreCancion.trim());
            pstmnt.setString(2, artistaCancion.trim());
            pstmnt.setString(3, genero);
            pstmnt.setString(4, rutaCancion.trim());
            pstmnt.setString(5, imagen);

            int resultado = pstmnt.executeUpdate();

            if (resultado > 0) {
                Integer idcancion = obtenerIdCancion(conexionBD, nombreCancion, artistaCancion);
                return new CancionModelo(idcancion, nombreCancion, artistaCancion,
                        genero, rutaCancion, imagen);
            }
        } catch (SQLException ex) {
            System.err.println("Error al realizar la conexión con la base de datos: " + ex.getMessage());
        }

        return null;
    }

    /**
     * Busca el id de una canción a partir de su nombre y artista. Método
     * auxiliar usado después de un INSERT para devolver el id generado.
     *
     * @param conexionBD la conexión activa a la BD
     * @param nombreCancion nombre de la canción
     * @param artistaCancion nombre del artista
     * @return el id de la canción, o null si no se encuentra
     */
    private Integer obtenerIdCancion(ConexionBD conexionBD, String nombreCancion, String artistaCancion) {
        String consulta = "SELECT idcancion FROM canciones WHERE nombre = ? AND artista = ?";

        try (PreparedStatement pstmnt = conexionBD.getConexion().prepareStatement(consulta)) {
            pstmnt.setString(1, nombreCancion.trim());
            pstmnt.setString(2, artistaCancion.trim());

            try (ResultSet rs = pstmnt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("idcancion");
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al realizar la conexión con la base de datos: " + ex.getMessage());
        }

        return null;
    }

    /**
     * Elimina una canción del catálogo. Como las claves foráneas están activas
     * con ON DELETE CASCADE, también se borra automáticamente de los favoritos
     * de todos los usuarios.
     *
     * @param conexionBD la conexión activa a la BD
     * @param idCancion identificador de la canción a eliminar
     * @return true si se eliminó, false si no se encontró o hubo error
     */
    public boolean eliminarCancion(ConexionBD conexionBD, int idCancion) {
        String consulta = "DELETE FROM canciones WHERE idcancion = ?";

        try (PreparedStatement pstmnt = conexionBD.getConexion().prepareStatement(consulta)) {
            pstmnt.setInt(1, idCancion);
            int resultado = pstmnt.executeUpdate();
            return resultado > 0;
        } catch (SQLException ex) {
            System.err.println("Error al realizar la conexión con la base de datos: " + ex.getMessage());
        }

        return false;
    }
    // </editor-fold>

    /**
     * Normaliza un campo de texto: si es null o solo tiene espacios devuelve
     * "", y si tiene contenido lo devuelve recortado. Sirve para que los campos
     * opcionales (género, imagen) se guarden de forma consistente en la BD.
     *
     * @param valor el texto a normalizar
     * @return cadena vacía si era null/blanco, o el texto recortado en caso
     * contrario
     */
    private String normalizarCampo(String valor) {
        if (valor == null || valor.isBlank()) {
            return "";
        }
        return valor.trim();
    }

    /**
     * Añade una canción a los favoritos de un usuario. La restricción UNIQUE de
     * la tabla favoritos evita que se inserte la misma pareja usuario/canción
     * más de una vez.
     *
     * @param conexionBD la conexión activa a la BD
     * @param idUsuario identificador del usuario
     * @param idCancion identificador de la canción
     * @return true si se insertó, false si ya existía o hubo error
     */
    public boolean anadirFavorito(ConexionBD conexionBD, int idUsuario, int idCancion) {
        String consulta = "INSERT INTO favoritos (usuarioid, cancionid) VALUES (?, ?)";

        try (PreparedStatement pstmnt = conexionBD.getConexion().prepareStatement(consulta)) {

            pstmnt.setInt(1, idUsuario);
            pstmnt.setInt(2, idCancion);

            int resultado = pstmnt.executeUpdate();
            return resultado > 0;

        } catch (SQLException ex) {
            System.err.println("Error al intentar insertar la canción: " + ex.getMessage());
        }
        return false;
    }

    /**
     * Elimina una canción de los favoritos de un usuario.
     *
     * @param conexionBD la conexión activa a la BD
     * @param idUsuario identificador del usuario
     * @param idCancion identificador de la canción
     * @return true si se eliminó, false si no existía o hubo error
     */
    public boolean eliminarFavorito(ConexionBD conexionBD, int idUsuario, int idCancion) {
        String consulta = "DELETE FROM favoritos WHERE usuarioid = ? AND cancionid = ?";

        try (PreparedStatement pstmnt = conexionBD.getConexion().prepareStatement(consulta)) {

            pstmnt.setInt(1, idUsuario);
            pstmnt.setInt(2, idCancion);

            int resultado = pstmnt.executeUpdate();
            return resultado > 0;

        } catch (SQLException ex) {
            System.err.println("Error al intentar eliminar la cancion de favoritos: " + ex.getMessage());
        }
        return false;
    }

    /**
     * Devuelve los ids de las canciones que un usuario tiene marcadas como
     * favoritas. Se usa un HashSet para que las comprobaciones (contains) sean
     * instantáneas al pintar las tablas, en vez de recorrer una lista cada vez.
     *
     * @param conexionBD la conexión activa a la BD
     * @param idUsuario identificador del usuario
     * @return HashSet con los ids de las canciones favoritas
     */
    public HashSet<Integer> obtenerIdsFavoritos(ConexionBD conexionBD, int idUsuario) {
        HashSet<Integer> ids = new HashSet<>();
        String consulta = "SELECT cancionid FROM favoritos WHERE usuarioid = ?";

        try (PreparedStatement pstmnt = conexionBD.getConexion().prepareStatement(consulta)) {
            pstmnt.setInt(1, idUsuario);
            try (ResultSet resultado = pstmnt.executeQuery()) {
                while (resultado.next()) {
                    ids.add(resultado.getInt("cancionid"));
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al obtener ids favoritos: " + ex.getMessage());
        }
        return ids;
    }

    /**
     * Devuelve las canciones favoritas de un usuario como modelos completos.
     * Hace un JOIN entre canciones y favoritos para traer los datos de cada
     * canción favorita. Las canciones se devuelven con favorito = true para que
     * aparezcan ya marcadas en la tabla.
     *
     * @param conexionBD la conexión activa a la BD
     * @param idUsuario identificador del usuario
     * @return una ObservableList con las canciones favoritas del usuario
     */
    public ObservableList<CancionModelo> obtenerFavoritos(ConexionBD conexionBD, int idUsuario) {
        ObservableList<CancionModelo> favoritos = FXCollections.observableArrayList();
        String consulta = "SELECT c.* FROM canciones c INNER JOIN favoritos f ON c.idcancion = f.cancionid WHERE f.usuarioid = ?";

        try (PreparedStatement pstmnt = conexionBD.getConexion().prepareStatement(consulta)) {
            pstmnt.setInt(1, idUsuario);

            try (ResultSet resultado = pstmnt.executeQuery()) {
                while (resultado.next()) {
                    favoritos.add(new CancionModelo(
                            resultado.getInt("idcancion"),
                            resultado.getString("nombre"),
                            resultado.getString("artista"),
                            resultado.getString("genero"),
                            resultado.getString("rutaCancion"),
                            resultado.getString("rutaImagen"),
                            true
                    ));
                }
            }

        } catch (SQLException ex) {
            System.err.println("Error al intentar obtener las caciones favoritas: " + ex.getMessage());
        }
        return favoritos;
    }
}
