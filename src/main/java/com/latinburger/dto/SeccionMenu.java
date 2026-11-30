package com.latinburger.dto;

import com.latinburger.entity.Categoria;
import com.latinburger.entity.Producto;
import java.util.List;


public class SeccionMenu {

    private final Categoria categoria;
    private final List<Producto> productos;

    public SeccionMenu(Categoria categoria, List<Producto> productos) {
        this.categoria = categoria;
        this.productos = productos;
    }

    public Categoria getCategoria() { return categoria; }

    public List<Producto> getProductos() { return productos; }

    public String getAncla() { return "cat-" + categoria.getIdCategoria(); }

    public String getResumen() {
        int n = productos.size();
        return n + (n == 1 ? " plato" : " platos");
    }
}
