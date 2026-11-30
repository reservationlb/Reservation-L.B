package com.latinburger.repository;

import com.latinburger.entity.TipoEvento;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TipoEventoRepository extends JpaRepository<TipoEvento, Integer> {

    List<TipoEvento> findByActivoTrueOrderByNombreEventoAsc();

    List<TipoEvento> findAllByOrderByNombreEventoAsc();

    @Modifying
    @Query("UPDATE TipoEvento t SET t.activo = :activo WHERE t.idTipoEvento = :id")
    int cambiarActivo(@Param("id") int id, @Param("activo") boolean activo);
}
