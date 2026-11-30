package com.latinburger.repository;

import com.latinburger.entity.Rol;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RolRepository extends JpaRepository<Rol, Integer> {

    List<Rol> findByEstadoOrderByDescripcionAsc(String estado);

    @Modifying
    @Query("UPDATE Rol r SET r.estado = :estado WHERE r.idRol = :id")
    int cambiarEstado(@Param("id") int idRol, @Param("estado") String estado);
}
