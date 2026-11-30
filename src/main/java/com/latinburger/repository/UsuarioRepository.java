package com.latinburger.repository;

import com.latinburger.entity.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findFirstByNumeroDocumentoAndContrasena(String numeroDocumento, String contrasena);

    Optional<Usuario> findFirstByNumeroDocumento(String numeroDocumento);


    @Query("SELECT u, r.descripcion FROM Usuario u, Rol r WHERE u.rolIdRol = r.idRol ORDER BY u.idUsuario")
    List<Object[]> listarConRol();

    @Modifying
    @Query("UPDATE Usuario u SET u.nombre = :nombre, u.apellido = :apellido, u.direccion = :direccion, "
            + "u.telefono = :telefono WHERE u.idUsuario = :id")
    int actualizarDatos(@Param("id") int idUsuario, @Param("nombre") String nombre,
                        @Param("apellido") String apellido, @Param("direccion") String direccion,
                        @Param("telefono") String telefono);

    @Modifying
    @Query("UPDATE Usuario u SET u.estado = :estado WHERE u.idUsuario = :id")
    int cambiarEstado(@Param("id") int idUsuario, @Param("estado") String estado);
}
