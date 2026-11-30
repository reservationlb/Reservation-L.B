package com.latinburger.service;

import com.latinburger.config.SesionKeys;
import com.latinburger.entity.Usuario;
import com.latinburger.repository.UsuarioRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UsuarioService {

    private static final Logger log = LoggerFactory.getLogger(UsuarioService.class);

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Usuario validarUsuario(String numeroDocumento, String contrasena) {
        if (numeroDocumento == null || contrasena == null) {
            return null;
        }
        return usuarioRepository.findFirstByNumeroDocumentoAndContrasena(numeroDocumento, contrasena).orElse(null);
    }

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public boolean insertarUsuario(Usuario usuario) {
        try {
            if (usuario.getNumeroDocumento() != null
                    && usuarioRepository.findFirstByNumeroDocumento(usuario.getNumeroDocumento()).isPresent()) {
                log.warn("Registro rechazado: el documento {} ya existe", usuario.getNumeroDocumento());
                return false;
            }
            usuario.setIdUsuario(0);
            if (usuario.getUserName() == null || usuario.getUserName().isBlank()) {
                usuario.setUserName(generarUserName(usuario));
            }
            usuario.setFechaDeVencimientoClave(LocalDate.now().plusYears(1));
            usuario.setAutorizacionDato(LocalDate.now());
            if (usuario.getEstado() == null) {
                usuario.setEstado("Activo");
            }
            if (usuario.getRolIdRol() <= 0) {
                usuario.setRolIdRol(SesionKeys.ROL_CLIENTE);
            }
            usuarioRepository.saveAndFlush(usuario);
            return true;
        } catch (DataAccessException e) {
            log.error("Error al insertar usuario en BD: {}", e.getMessage(), e);
            return false;
        }
    }

    public boolean existeDocumento(String documento) {
        return documento != null && usuarioRepository.findFirstByNumeroDocumento(documento.trim()).isPresent();
    }

    static String generarUserName(Usuario usuario) {
        String base = limpiar(usuario.getNombre()) + "." + limpiar(usuario.getApellido());
        if (base.equals(".")) {
            base = usuario.getNumeroDocumento() != null ? usuario.getNumeroDocumento() : "usuario";
        } else if (base.startsWith(".") || base.endsWith(".")) {
            base = base.replace(".", "");
        }
        return base.length() > 45 ? base.substring(0, 45) : base;
    }

    private static String limpiar(String texto) {
        if (texto == null) {
            return "";
        }
        String sinTildes = java.text.Normalizer.normalize(texto.trim().toLowerCase(), java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        String[] partes = sinTildes.replaceAll("[^a-z0-9 ]", "").trim().split("\\s+");
        return partes.length > 0 ? partes[0] : "";
    }

    public Usuario consultarUsuario(String documento) {
        return usuarioRepository.findFirstByNumeroDocumento(documento).orElse(null);
    }

    public Usuario consultarPorId(int idUsuario) {
        return usuarioRepository.findById(idUsuario).orElse(null);
    }

    public List<Usuario> listar() {
        List<Usuario> lista = new ArrayList<>();
        for (Object[] fila : usuarioRepository.listarConRol()) {
            Usuario u = (Usuario) fila[0];
            u.setRolDescripcion((String) fila[1]);
            lista.add(u);
        }
        return lista;
    }

    /** Edición completa desde el administrador. Contraseña vacía = se conserva la actual. */
    @Transactional
    public boolean actualizarUsuarioCompleto(Usuario datos, String nuevaContrasena) {
        Usuario u = usuarioRepository.findById(datos.getIdUsuario()).orElse(null);
        if (u == null) {
            return false;
        }
        u.setNombre(datos.getNombre());
        u.setApellido(datos.getApellido());
        u.setDireccion(datos.getDireccion());
        u.setTelefono(datos.getTelefono());
        u.setTipoDocumentoIdTipoDocumento(datos.getTipoDocumentoIdTipoDocumento());
        u.setNumeroDocumento(datos.getNumeroDocumento());
        u.setFechaNacimiento(datos.getFechaNacimiento());
        u.setRolIdRol(datos.getRolIdRol());
        u.setEstado(datos.getEstado());
        if (nuevaContrasena != null && !nuevaContrasena.isBlank()) {
            u.setContrasena(nuevaContrasena);
        }
        usuarioRepository.saveAndFlush(u);
        return true;
    }

    /** Verdadero si otro usuario (distinto de idUsuario) ya usa ese documento. */
    public boolean documentoUsadoPorOtro(String documento, int idUsuario) {
        return usuarioRepository.findFirstByNumeroDocumento(documento)
                .map(x -> x.getIdUsuario() != idUsuario).orElse(false);
    }

    @Transactional
    public boolean actualizarUsuario(Usuario usuario) {
        return usuarioRepository.actualizarDatos(usuario.getIdUsuario(), usuario.getNombre(),
                usuario.getApellido(), usuario.getDireccion(), usuario.getTelefono()) > 0;
    }

    @Transactional
    public boolean eliminarUsuario(int idUsuario) {
        Optional<Usuario> u = usuarioRepository.findById(idUsuario);
        if (u.isEmpty()) {
            return false;
        }
        usuarioRepository.delete(u.get());
        return true;
    }

    @Transactional
    public boolean activarUsuario(int idUsuario) {
        return usuarioRepository.cambiarEstado(idUsuario, "Activo") > 0;
    }

    @Transactional
    public boolean inactivarUsuario(int idUsuario) {
        return usuarioRepository.cambiarEstado(idUsuario, "Inactivo") > 0;
    }
}
