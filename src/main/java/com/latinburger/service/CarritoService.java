package com.latinburger.service;

import com.latinburger.dto.ItemCarrito;
import com.latinburger.entity.Producto;
import com.latinburger.entity.ReservaProducto;
import com.latinburger.util.Sabores;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@Transactional(readOnly = true)
public class CarritoService {

    private final ProductoService productoService;

    public CarritoService(ProductoService productoService) {
        this.productoService = productoService;
    }

    public List<ItemCarrito> parsearCarritoCliente(String carritoData) {
        List<ItemCarrito> carrito = new ArrayList<>();
        if (carritoData == null || carritoData.trim().isEmpty()) {
            return carrito;
        }
        Map<String, Map<String, String>> platosPorId = new HashMap<>();
        for (Map<String, String> plato : productoService.obtenerListaMenu()) {
            platosPorId.put(plato.get("id"), plato);
        }
        // Cada ítem: id:cantidad  o  id:cantidad:sabor (sabor con encodeURIComponent)
        for (String parItem : carritoData.split(",")) {
            String[] partes = parItem.split(":");
            if (partes.length < 2 || partes.length > 3) {
                continue;
            }
            String idProducto = partes[0].trim();
            int cantidad;
            try {
                cantidad = Integer.parseInt(partes[1].trim());
            } catch (NumberFormatException e) {
                continue;
            }
            if (cantidad <= 0 || !platosPorId.containsKey(idProducto)) {
                continue;
            }
            Map<String, String> plato = platosPorId.get(idProducto);
            String sabor = null;
            if (!Sabores.parsear(plato.get("descripcion")).isEmpty()) {
                sabor = Sabores.validar(plato.get("descripcion"), decodificar(partes.length == 3 ? partes[2] : null));
                if (sabor == null) {
                    continue;
                }
            }
            carrito.add(new ItemCarrito(Integer.parseInt(idProducto), plato.get("nombre"),
                    new BigDecimal(plato.get("precio")), cantidad, sabor));
        }
        return carrito;
    }

    private static String decodificar(String texto) {
        if (texto == null) {
            return null;
        }
        try {
            return URLDecoder.decode(texto, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public List<ReservaProducto> parsearCarritoAdmin(String carritoData) {
        List<ReservaProducto> items = new ArrayList<>();
        if (carritoData == null || carritoData.trim().isEmpty()) {
            return items;
        }
        for (String par : carritoData.split(",")) {
            String[] partes = par.split(":");
            if (partes.length < 2 || partes.length > 3) {
                continue;
            }
            int idProducto = Integer.parseInt(partes[0].trim());
            int cantidad = Integer.parseInt(partes[1].trim());
            if (cantidad <= 0) {
                continue;
            }
            Producto p = productoService.consultar(idProducto);
            if (p == null) {
                continue;
            }
            String sabor = null;
            if (!Sabores.parsear(p.getDescripcion()).isEmpty()) {
                sabor = Sabores.validar(p.getDescripcion(), decodificar(partes.length == 3 ? partes[2] : null));
                if (sabor == null) {
                    continue;
                }
            }
            ReservaProducto rp = new ReservaProducto();
            rp.setProductoIdProducto(idProducto);
            rp.setCantidad(cantidad);
            rp.setSabor(sabor);
            rp.setPrecioUnitario(BigDecimal.valueOf(p.getPrecio()));
            items.add(rp);
        }
        return items;
    }

    public List<ReservaProducto> aDetalle(List<ItemCarrito> carrito) {
        List<ReservaProducto> items = new ArrayList<>();
        for (ItemCarrito item : carrito) {
            ReservaProducto rp = new ReservaProducto();
            rp.setProductoIdProducto(item.getIdProducto());
            rp.setCantidad(item.getCantidad());
            rp.setPrecioUnitario(item.getPrecioUnitario());
            rp.setSabor(item.getSabor());
            items.add(rp);
        }
        return items;
    }

    public BigDecimal totalCarrito(List<ItemCarrito> carrito) {
        BigDecimal total = BigDecimal.ZERO;
        for (ItemCarrito item : carrito) {
            total = total.add(item.getSubtotal());
        }
        return total;
    }

    public BigDecimal totalDetalle(List<ReservaProducto> items) {
        BigDecimal total = BigDecimal.ZERO;
        for (ReservaProducto item : items) {
            total = total.add(item.getSubtotal());
        }
        return total;
    }
}
