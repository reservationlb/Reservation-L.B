package com.latinburger.repository;

import com.latinburger.entity.Color;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


@Repository
public interface ColorRepository extends JpaRepository<Color, Integer> {


    List<Color> findByActivoTrueOrderByNombreAsc();


    List<Color> findAllByOrderByNombreAsc();


    Optional<Color> findFirstByNombre(String nombre);

    @Modifying
    @Query("UPDATE Color c SET c.activo = :activo WHERE c.idColor = :id")
    int cambiarActivo(@Param("id") int idColor, @Param("activo") boolean activo);
}
