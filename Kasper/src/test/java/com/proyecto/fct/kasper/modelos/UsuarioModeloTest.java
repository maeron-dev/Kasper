package com.proyecto.fct.kasper.modelos;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// Tests del modelo UsuarioModelo: pruebo el constructor, los getters/setters
// y casos límite como la foto de perfil null.
public class UsuarioModeloTest {

    @Test
    @DisplayName("Al crear un usuario los campos se guardan bien")
    public void crearUsuarioAsignaTodosLosCampos() {
        UsuarioModelo usuario = new UsuarioModelo(1, "admin", "hash123", "administrador", "C:/fotos/admin.png");
        assertEquals(1, usuario.getIdUsuario());
        assertEquals("admin", usuario.getUsuario());
        assertEquals("hash123", usuario.getContrasena());
        assertEquals("administrador", usuario.getTipo());
        assertEquals("C:/fotos/admin.png", usuario.getFotoPerfil());
    }

    @Test
    @DisplayName("La foto de perfil puede ser null (es opcional)")
    public void fotoPerfilPuedeSerNull() {
        UsuarioModelo usuario = new UsuarioModelo(1, "admin", "hash123", "usuario", null);
        assertNull(usuario.getFotoPerfil());
    }

    @Test
    @DisplayName("Los métodos para cambiar los campos del usuario funcionan bien")
    public void settersCambianLosCampos() {
        UsuarioModelo usuario = new UsuarioModelo(1, "admin", "hash123", "usuario", null);

        usuario.setIdUsuario(99);
        usuario.setUsuario("nuevoNombre");
        usuario.setContrasena("nuevoHash");
        usuario.setTipo("administrador");
        usuario.setFotoPerfil("C:/nuevaFoto.png");

        assertEquals(99, usuario.getIdUsuario());
        assertEquals("nuevoNombre", usuario.getUsuario());
        assertEquals("nuevoHash", usuario.getContrasena());
        assertEquals("administrador", usuario.getTipo());
        assertEquals("C:/nuevaFoto.png", usuario.getFotoPerfil());
    }

    @Test
    @DisplayName("Un usuario tipo 'usuario' se guarda con ese tipo")
    public void usuarioDeTipoUsuarioSeGuardaBien() {
        UsuarioModelo usuario = new UsuarioModelo(2, "prueba", "1234", "usuario", null);
        assertEquals("usuario", usuario.getTipo());
    }

    @Test
    @DisplayName("Un usuario tipo 'administrador' se guarda con ese tipo")
    public void usuarioDeTipoAdministradorSeGuardaBien() {
        UsuarioModelo usuario = new UsuarioModelo(1, "admin", "1234", "administrador", null);
        assertEquals("administrador", usuario.getTipo());
    }
}
