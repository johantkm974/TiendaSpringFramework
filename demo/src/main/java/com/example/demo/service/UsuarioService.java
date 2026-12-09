package com.example.demo.service;

import com.example.demo.model.Usuario;
import com.example.demo.model.Autenticacion;
import com.example.demo.model.Rol;
import com.example.demo.repository.AutenticacionRepository;
import com.example.demo.repository.RolRepository;
import com.example.demo.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final AutenticacionRepository autenticacionRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            AutenticacionRepository autenticacionRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.autenticacionRepository = autenticacionRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Usuario> listarTodosLosUsuarios() {
        return usuarioRepository.findAll().stream()
                .map(this::adjuntarCorreo)
                .toList();
    }

    public List<Usuario> listarUsuariosActivos() {
        return usuarioRepository.findByEstado("ACTIVO").stream()
                .map(this::adjuntarCorreo)
                .toList();
    }

    public Optional<Usuario> obtenerUsuarioPorId(Integer id) {
        return usuarioRepository.findById(id).map(this::adjuntarCorreo);
    }

    public Optional<Usuario> obtenerUsuarioPorCorreo(String correo) {
        return autenticacionRepository.findByCorreo(correo).map(auth -> auth.getUsuario());
    }

    public Usuario guardarUsuario(Map<String, Object> datos) {
        Usuario usuario = new Usuario();
        usuario.setRol(obtenerRolValido(extraerIdRol(datos)));
        usuario.setNombres((String) datos.get("nombres"));
        usuario.setApellidos((String) datos.get("apellidos"));
        usuario.setTelefono((String) datos.get("telefono"));
        usuario.setEstado((String) datos.getOrDefault("estado", "ACTIVO"));

        Usuario usuarioGuardado = usuarioRepository.save(usuario);
        String correo = (String) datos.get("correo");
        String contrasena = (String) datos.get("contrasena");
        if (correo != null && !correo.isBlank() && contrasena != null && !contrasena.isBlank()) {
            Autenticacion autenticacion = new Autenticacion();
            autenticacion.setUsuario(usuarioGuardado);
            autenticacion.setCorreo(correo);
            autenticacion.setPasswordHash(passwordEncoder.encode(contrasena));
            autenticacionRepository.save(autenticacion);
        }
        return adjuntarCorreo(usuarioGuardado);
    }

    public Usuario actualizarUsuario(Integer id, Usuario usuarioDetalles) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + id));
        usuario.setRol(usuarioDetalles.getRol());
        usuario.setNombres(usuarioDetalles.getNombres());
        usuario.setApellidos(usuarioDetalles.getApellidos());
        usuario.setTelefono(usuarioDetalles.getTelefono());
        usuario.setEstado(usuarioDetalles.getEstado());
        return adjuntarCorreo(usuarioRepository.save(usuario));
    }

    public Usuario desactivarUsuario(Integer id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + id));
        usuario.setEstado("INACTIVO");
        return adjuntarCorreo(usuarioRepository.save(usuario));
    }

    private Rol obtenerRolValido(Integer idRol) {
        if (idRol == null) {
            throw new RuntimeException("Debe seleccionar un rol valido");
        }
        return rolRepository.findById(idRol)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado con id: " + idRol));
    }

    @SuppressWarnings("unchecked")
    private Integer extraerIdRol(Map<String, Object> datos) {
        Object rol = datos.get("rol");
        if (rol instanceof Map<?, ?> rolMap) {
            return (Integer) rolMap.get("idRol");
        }
        Object idRol = datos.get("idRol");
        return idRol instanceof Number number ? number.intValue() : null;
    }

    private Usuario adjuntarCorreo(Usuario usuario) {
        autenticacionRepository.findByUsuario_IdUsuario(usuario.getIdUsuario())
                .ifPresent(auth -> usuario.setCorreo(auth.getCorreo()));
        return usuario;
    }
}
