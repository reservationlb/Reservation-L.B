package com.latinburger.repository;

import com.latinburger.entity.Producto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    List<Producto> findByActivoTrue();

    List<Producto> findByIdCategoriaAndActivoTrue(int idCategoria);

    List<Producto> findAllByOrderByIdCategoriaAscNombreAsc();

    @Query("SELECT p, c.nombre FROM Producto p, Categoria c "
            + "WHERE p.idCategoria = c.idCategoria AND p.activo = true "
            + "ORDER BY p.idCategoria, p.idProducto")
    List<Object[]> listarMenuConCategoria();

    @Modifying
    @Query("UPDATE Producto p SET p.activo = :activo WHERE p.idProducto = :id")
    int cambiarActivo(@Param("id") int idProducto, @Param("activo") boolean activo);
}
