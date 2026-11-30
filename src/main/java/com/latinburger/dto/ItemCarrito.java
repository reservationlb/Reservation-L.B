package com.latinburger.dto;

import java.io.Serializable;
import java.math.BigDecimal;


public class ItemCarrito implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int idProducto;
    private final String nombre;
    private final BigDecimal precioUnitario;
    private final int cantidad;
    private final String sabor;

    public ItemCarrito(int idProducto, String nombre, BigDecimal precioUnitario, int cantidad) {
        this(idProducto, nombre, precioUnitario, cantidad, null);
    }

    public ItemCarrito(int idProducto, String nombre, BigDecimal precioUnitario, int cantidad, String sabor) {
        this.idProducto = idProducto;
        this.nombre = nombre;
        this.precioUnitario = precioUnitario;
        this.cantidad = cantidad;
        this.sabor = sabor;
    }

    public int getIdProducto() { return idProducto; }

    public String getNombre() { return nombre; }

    public BigDecimal getPrecioUnitario() { return precioUnitario; }

    public int getCantidad() { return cantidad; }

    public String getSabor() { return sabor; }

    public String getNombreConSabor() {
        return sabor == null || sabor.trim().isEmpty() ? nombre : nombre + " (" + sabor + ")";
    }

    public BigDecimal getSubtotal() {
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }
}
