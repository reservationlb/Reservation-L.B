package com.latinburger.repository;

import com.latinburger.entity.ReservaProducto;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ReservaProductoRepository extends JpaRepository<ReservaProducto, Integer> {

    @Query("SELECT rp, p.nombre FROM ReservaProducto rp, Producto p "
            + "WHERE rp.productoIdProducto = p.idProducto AND rp.reservaIdReserva = :idReserva")
    List<Object[]> listarPorReservaConNombre(@Param("idReserva") int idReserva);


    @Query("SELECT p.nombre, SUM(rp.cantidad), SUM(rp.cantidad * rp.precioUnitario) "
            + "FROM ReservaProducto rp, Producto p WHERE rp.productoIdProducto = p.idProducto "
            + "GROUP BY p.idProducto, p.nombre ORDER BY SUM(rp.cantidad) DESC")
    List<Object[]> popularidadPlatos(Pageable limite);
}
