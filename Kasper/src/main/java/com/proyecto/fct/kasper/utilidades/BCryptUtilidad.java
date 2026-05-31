package com.proyecto.fct.kasper.utilidades;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Utilidad para hashear y verificar contraseñas con el algoritmo BCrypt.
 *
 * BCrypt es un algoritmo de hash diseñado para almacenar contraseñas de forma
 * segura. Cada llamada a generar un hash usa un "salt" aleatorio, así que dos
 * hashes de la misma contraseña son distintos, pero ambos se pueden verificar
 * correctamente contra la contraseña original.
 *
 * Esta clase es estática (no se instancia) porque solo expone funciones de
 * utilidad.
 */
public class BCryptUtilidad {

    /**
     * Constructor privado para impedir que se instancie esta clase de utilidad.
     */
    private BCryptUtilidad() {
    }

    /**
     * Genera un hash BCrypt a partir de una contraseña en texto plano. Usa un
     * factor de coste de 12, que es un buen equilibrio entre seguridad y
     * velocidad. Cada llamada devuelve un hash distinto por el salt aleatorio.
     *
     * @param clave la contraseña en texto plano
     * @return el hash BCrypt como String, listo para guardar en la BD
     */
    public static String generarClaveHash(String clave) {
        return BCrypt.hashpw(clave, BCrypt.gensalt(12));
    }

    /**
     * Comprueba si una contraseña en texto plano corresponde al hash guardado.
     * Se usa en el login para verificar las credenciales sin tener que
     * descifrar el hash (BCrypt no se puede revertir).
     *
     * @param clave la contraseña en texto plano que el usuario ha introducido
     * @param hashGuardado el hash que está guardado en la BD
     * @return true si la contraseña coincide con el hash, false si no
     */
    public static boolean comprobarClaveHash(String clave, String hashGuardado) {
        return BCrypt.checkpw(clave, hashGuardado);
    }
}
