package com.proyecto.fct.kasper.dao;

import com.proyecto.fct.kasper.utilidades.BCryptUtilidad;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Gestiona la conexión a la base de datos SQLite de la aplicación.
 *
 * La BD vive en C:\Users\nombre_usuario\Kasper\kasper.db (la carpeta se crea
 * automáticamente la primera vez que arranca la aplicación). Esta clase también
 * se encarga de crear las tres tablas (usuarios, canciones y favoritos) si no
 * existen, de activar las claves foráneas de SQLite y de crear un usuario
 * administrador por defecto la primera vez para garantizar el acceso inicial.
 */
public class ConexionBD {

    private Connection con = null;
    // Ruta absoluta para que siempre se cree en el mismo sitio independientemente de dónde se ejecute
    private final File archivo = new File(System.getProperty("user.home") + "/Kasper/kasper.db");

    /**
     * Abre la conexión con la base de datos SQLite. Si la carpeta o el archivo
     * de la BD no existen, los crea. Activa las claves foráneas (que en SQLite
     * vienen desactivadas por defecto) y crea las tablas si hace falta.
     *
     * @return true si la conexión y la inicialización fueron correctas, false
     * si hubo error
     */
    public boolean realizarConexion() {
        try {
            // Crea la carpeta Kasper si no existe antes de intentar crear la BD
            if (!archivo.getParentFile().exists()) {
                archivo.getParentFile().mkdirs();
            }
            con = DriverManager.getConnection("jdbc:sqlite:" + archivo);

            // SQLite tiene las foreign keys DESACTIVADAS por defecto.
            // Hay que activarlas en cada conexión para que se apliquen los ON DELETE CASCADE
            // declarados en el esquema (al borrar una canción o usuario se limpian sus favoritos).
            try (Statement stmt = con.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON");
            }

            creacionTablas(con);
            return true;

        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return false;
    }

    /**
     * Crea las tres tablas (usuarios, canciones y favoritos) si no existen. Las
     * sentencias usan CREATE TABLE IF NOT EXISTS, así que se pueden ejecutar
     * siempre sin riesgo: si las tablas ya están, no hace nada. Después de
     * crear las tablas, crea el administrador por defecto si no hay ninguno.
     *
     * @param con la conexión activa a la BD
     */
    private void creacionTablas(Connection con) {

        String tablaUsuarios = """
                     CREATE TABLE IF NOT EXISTS usuarios (
                            idusuario INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                            usuario TEXT NOT NULL UNIQUE,
                            contrasena TEXT NOT NULL,
                            tipo TEXT NOT NULL,
                            fotoPerfil TEXT
                     );
                     """;

        String tablaCanciones = """
                                CREATE TABLE IF NOT EXISTS canciones (
                                    idcancion INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                                    nombre TEXT NOT NULL,
                                    artista TEXT NOT NULL,
                                    genero TEXT,
                                    rutaCancion TEXT NOT NULL,
                                    rutaImagen TEXT
                                );
                                """;

        String tablaFavoritos = """
                                    CREATE TABLE IF NOT EXISTS favoritos (
                                        id          INTEGER PRIMARY KEY AUTOINCREMENT,
                                        usuarioid   INTEGER NOT NULL,
                                        cancionid   INTEGER NOT NULL,
                                        FOREIGN KEY (usuarioid) REFERENCES usuarios(idusuario) ON DELETE CASCADE,
                                        FOREIGN KEY (cancionid) REFERENCES canciones(idcancion) ON DELETE CASCADE,
                                        UNIQUE (usuarioid, cancionid)
                                    );
                                    """;

        try (Statement stmt = con.createStatement()) {
            stmt.execute(tablaUsuarios);
            stmt.execute(tablaCanciones);
            stmt.execute(tablaFavoritos);

            // Crea un administrador por defecto la primera vez que se arranca la app
            // para que se pueda acceder al panel de administración sin tener
            // que registrar uno manualmente. Si ya existe algún admin, no hace nada.
            crearAdminPorDefecto(con);

        } catch (SQLException e) {
            System.err.println("Error al crear las tablas ");
        }

    }

    /**
     * Si no hay ningún usuario de tipo administrador en la BD, crea uno por
     * defecto con credenciales "admin" / "admin" para garantizar el acceso
     * inicial. Si ya existe algún administrador, no hace nada.
     *
     * @param con la conexión activa a la BD
     */
    private void crearAdminPorDefecto(Connection con) {
        String comprobacion = "SELECT COUNT(*) AS total FROM usuarios WHERE tipo = 'administrador'";

        try (PreparedStatement pstmnt = con.prepareStatement(comprobacion); ResultSet rs = pstmnt.executeQuery()) {

            if (rs.next() && rs.getInt("total") == 0) {
                String insercion = "INSERT INTO usuarios (usuario, contrasena, tipo) VALUES (?, ?, ?)";
                try (PreparedStatement insert = con.prepareStatement(insercion)) {
                    insert.setString(1, "admin");
                    insert.setString(2, BCryptUtilidad.generarClaveHash("admin"));
                    insert.setString(3, "administrador");
                    insert.executeUpdate();
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al crear el administrador por defecto: " + ex.getMessage());
        }
    }

    /**
     * Devuelve la conexión activa a la BD para que las clases DAO la usen.
     *
     * @return la conexión SQL, o null si todavía no se ha llamado a
     * realizarConexion()
     */
    public Connection getConexion() {
        return con;
    }

    /**
     * Cierra la conexión con la base de datos. Se debe llamar al cerrar la
     * aplicación para liberar el recurso.
     */
    public void cerrarConexion() {
        if (con != null) {
            try {
                con.close();
            } catch (SQLException ex) {
                System.err.println("Error al intentar cerrar la conexion con la base de datos " + ex.getMessage());
            }
        }
    }

}
