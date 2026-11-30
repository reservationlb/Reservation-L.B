package com.latinburger.repository;

import com.latinburger.entity.Reserva;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Integer> {


    @Query("SELECT r, te.nombreEvento, td.nombreDecoracion "
            + "FROM Reserva r, TipoEvento te, TipoDecoracion td "
            + "WHERE r.tipoEventoIdTipoEvento = te.idTipoEvento "
            + "AND r.tipoDecoracionIdTipoDecoracion = td.idTipoDecoracion "
            + "AND r.usuarioIdUsuario = :idUsuario ORDER BY r.fecha DESC, r.hora DESC")
    List<Object[]> listarPorUsuarioConDetalle(@Param("idUsuario") int idUsuario);


    @Query("SELECT r, te.nombreEvento, td.nombreDecoracion, u.nombre, u.apellido "
            + "FROM Reserva r, TipoEvento te, TipoDecoracion td, Usuario u "
            + "WHERE r.tipoEventoIdTipoEvento = te.idTipoEvento "
            + "AND r.tipoDecoracionIdTipoDecoracion = td.idTipoDecoracion "
            + "AND r.usuarioIdUsuario = u.idUsuario "
            + "ORDER BY r.fecha DESC, r.hora DESC")
    List<Object[]> listarTodasConDetalle();

    List<Reserva> findByUsuarioIdUsuarioOrderByFechaDescHoraDesc(int usuarioIdUsuario);

    /** Horas tomadas en una fecha por reservas vigentes (las canceladas liberan la hora). */
    @Query("SELECT r.hora FROM Reserva r WHERE r.fecha = :fecha AND r.estado <> 'Cancelada' ORDER BY r.hora")
    List<LocalTime> horasOcupadas(@Param("fecha") LocalDate fecha);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE Reserva r SET r.estado = :estado WHERE r.idReserva = :id")
    int actualizarEstado(@Param("id") int idReserva, @Param("estado") String nuevoEstado);

    @Query(value = "SELECT COUNT(*) AS total FROM reserva WHERE fecha = CURDATE() AND estado <> 'Cancelada'",
            nativeQuery = true)
    Number contarReservasHoy();

    @Query(value = "SELECT COALESCE(SUM(valor_reserva), 0) AS total FROM reserva "
            + "WHERE fecha = CURDATE() AND estado <> 'Cancelada'", nativeQuery = true)
    Number sumarValorHoy();

    @Query(value = "SELECT COUNT(*) AS total FROM reserva WHERE estado = 'Pendiente'", nativeQuery = true)
    Number contarReservasPendientes();

    @Query(value = "SELECT COUNT(*) AS total FROM reserva WHERE YEAR(fecha) = :anio "
            + "AND MONTH(fecha) = :mes AND estado <> 'Cancelada'", nativeQuery = true)
    Number contarReservasMes(@Param("anio") int anio, @Param("mes") int mes);

    @Query(value = "SELECT COALESCE(SUM(valor_reserva), 0) AS total FROM reserva "
            + "WHERE YEAR(fecha) = :anio AND MONTH(fecha) = :mes AND estado <> 'Cancelada'", nativeQuery = true)
    Number sumarValorMes(@Param("anio") int anio, @Param("mes") int mes);
}
