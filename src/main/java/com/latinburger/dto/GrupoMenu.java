package com.latinburger.dto;

import java.util.ArrayList;
import java.util.List;


public class GrupoMenu {

    private final String nombre;
    private final String ancla;
    private final List<SeccionMenu> secciones = new ArrayList<>();

    public GrupoMenu(String nombre, String ancla) {
        this.nombre = nombre;
        this.ancla = ancla;
    }

    public String getNombre() { return nombre; }

    public String getAncla() { return ancla; }

    public List<SeccionMenu> getSecciones() { return secciones; }

    public int getTotalPlatos() {
        int total = 0;
        for (SeccionMenu s : secciones) {
            total += s.getProductos().size();
        }
        return total;
    }

    public String getResumen() {
        int n = getTotalPlatos();
        return n + (n == 1 ? " plato" : " platos");
    }
}
