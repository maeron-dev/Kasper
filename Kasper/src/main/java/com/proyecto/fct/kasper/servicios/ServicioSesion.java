package com.proyecto.fct.kasper.servicios;

import com.proyecto.fct.kasper.dao.ConexionBD;
import com.proyecto.fct.kasper.dao.ConsultasBD;
import com.proyecto.fct.kasper.modelos.UsuarioModelo;

/**
 * Servicio que gestiona las operaciones de sesión: login y registro.
 *
 * Esta clase está entre los controladores y el DAO, siguiendo el patrón en capas.
 * Los controladores nunca llaman al DAO directamente, sino que pasan siempre por
 * este servicio, que es quien aplica la lógica de negocio (por ejemplo, fijar
 * el tipo "usuario" al registrar).
 */
public class ServicioSesion {

    private final ConexionBD conexionBD;
    private final ConsultasBD consultasBD;

    /**
     * Crea el servicio con la conexión activa y un nuevo DAO de consultas.
     *
     * @param conexionBD conexión activa a la base de datos
     */
    public ServicioSesion(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
        this.consultasBD = new ConsultasBD();
    }

    /**
     * Comprueba las credenciales del usuario y, si son correctas, devuelve el
     * UsuarioModelo correspondiente. Si las credenciales son inválidas o el
     * usuario no existe, devuelve null.
     *
     * @param usuario    nombre de usuario que se quiere autenticar
     * @param contrasena contraseña en texto plano introducida
     * @return el UsuarioModelo si el login es correcto, o null si no
     */
    public UsuarioModelo login(String usuario, String contrasena) {
        return consultasBD.comprobarExistenciaUsuario(conexionBD, usuario, contrasena);
    }

    /**
     * Registra un nuevo usuario en el sistema con tipo "usuario" (el tipo lo
     * fija el servicio, no el controlador, para que desde el registro no se
     * puedan crear cuentas de administrador).
     *
     * @param usuario    nombre de usuario que se quiere registrar
     * @param contrasena contraseña en texto plano (se hashea internamente)
     * @return true si se registró correctamente, false si ya existía o hubo error
     */
    public boolean registrar(String usuario, String contrasena) {
        return consultasBD.registrarNuevoUsuario(conexionBD, usuario, contrasena, "usuario");
    }
}
