package com.proyecto.fct.kasper.modelos;

/**
 * Representa a un usuario de la aplicación. Contiene los datos (id, nombre de
 * usuario, contraseña, tipo y foto de perfil) que se guardan en la tabla
 * "usuarios" de la base de datos.
 *
 * La contraseña no se guarda nunca en texto plano, siempre va hasheada con
 * BCrypt. La foto de perfil es opcional (puede ser null) y guarda la ruta
 * absoluta al archivo de imagen en disco.
 */
public class UsuarioModelo {

    // Atributos del modelo de usuario
    private int idUsuario;
    private String usuario;
    private String contrasena;
    private String tipo;
    private String fotoPerfil; // Ruta absoluta a la foto de perfil en disco

    /**
     * Crea un nuevo usuario con todos sus datos.
     *
     * @param idUsuario identificador único del usuario en la BD
     * @param usuario nombre de usuario (único en el sistema)
     * @param contrasena contraseña ya hasheada con BCrypt
     * @param tipo rol del usuario: "usuario" o "administrador"
     * @param fotoPerfil ruta absoluta a la foto de perfil en disco, o null si
     * no tiene
     */
    public UsuarioModelo(int idUsuario, String usuario, String contrasena, String tipo, String fotoPerfil) {
        this.idUsuario = idUsuario;
        this.usuario = usuario;
        this.contrasena = contrasena;
        this.tipo = tipo;
        this.fotoPerfil = fotoPerfil;
    }

    // Getters y Setters
    /**
     * @return el identificador único del usuario
     */
    public int getIdUsuario() {
        return this.idUsuario;
    }

    /**
     * @return el nombre de usuario
     */
    public String getUsuario() {
        return this.usuario;
    }

    /**
     * @return la contraseña hasheada con BCrypt
     */
    public String getContrasena() {
        return this.contrasena;
    }

    /**
     * @return el tipo del usuario ("usuario" o "administrador")
     */
    public String getTipo() {
        return this.tipo;
    }

    /**
     * @return la ruta absoluta a la foto de perfil, o null si el usuario no
     * tiene foto
     */
    public String getFotoPerfil() {
        return this.fotoPerfil;
    }

    /**
     * Cambia el identificador del usuario.
     *
     * @param idUsuario el nuevo identificador
     */
    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    /**
     * Cambia el nombre de usuario.
     *
     * @param usuario el nuevo nombre
     */
    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    /**
     * Cambia la contraseña del usuario.
     *
     * @param contrasena la nueva contraseña (ya hasheada con BCrypt)
     */
    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    /**
     * Cambia el tipo del usuario.
     *
     * @param tipo el nuevo tipo ("usuario" o "administrador")
     */
    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    /**
     * Cambia la ruta a la foto de perfil.
     *
     * @param fotoPerfil la nueva ruta, o null si se quiere quitar la foto
     */
    public void setFotoPerfil(String fotoPerfil) {
        this.fotoPerfil = fotoPerfil;
    }
}
