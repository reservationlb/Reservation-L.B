package com.latinburger.repository;

import com.latinburger.entity.Disponibilidad;
import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface DisponibilidadRepository extends JpaRepository<Disponibilidad, Integer> {

    String ESTADO_LIBRE = "TRIM(estado) IN ('Disponible', 'Activo')";

    @Query(value = "SELECT * FROM disponibilidad WHERE fecha = :fecha AND " + ESTADO_LIBRE
            + " AND fecha >= CURDATE() ORDER BY id_disponibilidad ASC", nativeQuery = true)
    List<Disponibilidad> listarDisponiblesPorFecha(@Param("fecha") LocalDate fecha);

    @Query(value = "SELECT * FROM disponibilidad WHERE " + ESTADO_LIBRE
            + " AND fecha >= CURDATE() ORDER BY fecha ASC", nativeQuery = true)
    List<Disponibilidad> listarDisponibles();

    @Query(value = "SELECT * FROM disponibilidad WHERE id_disponibilidad = :id AND " + ESTADO_LIBRE
            + " AND fecha >= CURDATE()", nativeQuery = true)
    Optional<Disponibilidad> buscarLibrePorId(@Param("id") int idDisponibilidad);

    /** Lee el día bloqueando la fila: dos clientes que reservan el mismo día se atienden en orden. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM Disponibilidad d WHERE d.idDisponibilidad = :id")
    Optional<Disponibilidad> buscarConBloqueo(@Param("id") int idDisponibilidad);

    List<Disponibilidad> findAllByOrderByFechaDescIdDisponibilidadAsc();

    boolean existsByFecha(LocalDate fecha);

    @Query(value = "SELECT COUNT(*) FROM reserva WHERE disponibilidad_id_disponibilidad = :id", nativeQuery = true)
    long contarReservasDelDia(@Param("id") int idDisponibilidad);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE Disponibilidad d SET d.estado = 'Inactivo' WHERE d.idDisponibilidad = :id")
    int inactivar(@Param("id") int idDisponibilidad);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE Disponibilidad d SET d.estado = 'Disponible' WHERE d.idDisponibilidad = :id")
    int activar(@Param("id") int idDisponibilidad);
}
