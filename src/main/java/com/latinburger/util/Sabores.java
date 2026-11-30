package com.latinburger.util;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Platos con varias opciones traen la lista en la descripción ("Sabores: fresa, lulo y mora").
 * Se usa en Thymeleaf como {@code @sabores.deDescripcion(plato.descripcion)}.
 */
@Component("sabores")
public class Sabores {

    private static final String PREFIJO = "sabores:";

    public List<String> deDescripcion(String descripcion) {
        return parsear(descripcion);
    }

    public static List<String> parsear(String descripcion) {
        List<String> opciones = new ArrayList<>();
        if (descripcion == null) {
            return opciones;
        }
        String texto = descripcion.trim();
        if (!texto.toLowerCase().startsWith(PREFIJO)) {
            return opciones;
        }
        for (String parte : texto.substring(PREFIJO.length()).split(",|\\s+y\\s+")) {
            String sabor = parte.trim();
            if (sabor.isEmpty()) {
                continue;
            }
            sabor = Character.toUpperCase(sabor.charAt(0)) + sabor.substring(1);
            final String s = sabor;
            if (opciones.stream().noneMatch(o -> o.equalsIgnoreCase(s))) {
                opciones.add(sabor);
            }
        }
        return opciones;
    }

    /** Sabor oficial de la descripción si el pedido trae uno válido; null si no. */
    public static String validar(String descripcion, String saborPedido) {
        if (saborPedido == null) {
            return null;
        }
        String buscado = normalizar(saborPedido);
        for (String opcion : parsear(descripcion)) {
            if (normalizar(opcion).equals(buscado)) {
                return opcion;
            }
        }
        return null;
    }

    private static String normalizar(String texto) {
        String sinTildes = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sinTildes.trim().replaceAll("\\s+", " ").toLowerCase();
    }
}
