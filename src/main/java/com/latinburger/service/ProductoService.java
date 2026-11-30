package com.latinburger.service;

import com.latinburger.dto.SeccionMenu;
import com.latinburger.entity.Categoria;
import com.latinburger.entity.Producto;
import com.latinburger.repository.ProductoRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProductoService {

    private final ProductoRepository productoRepository;

    public ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    public List<Producto> listar() {
        return productoRepository.findByActivoTrue();
    }


    public List<SeccionMenu> menuPorCategoria(List<Categoria> categorias) {
        Map<Integer, List<Producto>> porCategoria = new LinkedHashMap<>();
        for (Producto p : productoRepository.findByActivoTrue()) {
            porCategoria.computeIfAbsent(p.getIdCategoria(), k -> new ArrayList<>()).add(p);
        }
        List<SeccionMenu> secciones = new ArrayList<>();
        for (Categoria c : categorias) {
            List<Producto> productos = porCategoria.get(c.getIdCategoria());
            if (productos != null && !productos.isEmpty()) {
                productos.sort(Comparator.comparing(Producto::getNombre, String.CASE_INSENSITIVE_ORDER));
                secciones.add(new SeccionMenu(c, productos));
            }
        }
        return secciones;
    }

    public List<Producto> listarPorCategoria(int idCategoria) {
        return productoRepository.findByIdCategoriaAndActivoTrue(idCategoria);
    }

    public List<Producto> listarTodos() {
        return productoRepository.findAllByOrderByIdCategoriaAscNombreAsc();
    }

    public Producto consultar(int idProducto) {
        return productoRepository.findById(idProducto).orElse(null);
    }

    @Transactional
    public void guardar(Producto datos) {
        if (datos.getIdProducto() == 0) {
            datos.setActivo(true);
            productoRepository.save(datos);
            return;
        }
        productoRepository.findById(datos.getIdProducto()).ifPresent(p -> {
            p.setNombre(datos.getNombre());
            p.setDescripcion(datos.getDescripcion());
            p.setPrecio(datos.getPrecio());
            p.setIdCategoria(datos.getIdCategoria());
            p.setImagen(datos.getImagen());
        });
    }

    @Transactional
    public boolean cambiarActivo(int idProducto, boolean activo) {
        return productoRepository.cambiarActivo(idProducto, activo) > 0;
    }


    public List<Map<String, String>> obtenerListaMenu() {
        List<Map<String, String>> listaMenu = new ArrayList<>();
        for (Object[] fila : productoRepository.listarMenuConCategoria()) {
            Producto p = (Producto) fila[0];
            Map<String, String> plato = new HashMap<>();
            plato.put("id", String.valueOf(p.getIdProducto()));
            plato.put("nombre", p.getNombre());
            plato.put("descripcion", p.getDescripcion());
            plato.put("precio", String.format("%.0f", p.getPrecio()));
            plato.put("idCategoria", String.valueOf(p.getIdCategoria()));
            plato.put("categoria", (String) fila[1]);
            plato.put("imagen", p.getImagen());
            listaMenu.add(plato);
        }
        return listaMenu;
    }
}
