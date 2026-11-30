package com.latinburger.util;

import java.util.ArrayList;
import java.util.List;

/** Paleta del evento: hasta {@value #MAXIMO} colores en reserva.color_evento, separados por coma. */
public final class Colores {
    public static final int MAXIMO = 2;
    public static final String SEPARADOR = ", ";
    public static final int LARGO_COLUMNA = 45;
    public static final String MENSAJE_MAXIMO =
            "La paleta principal admite máximo dos colores. "
                    + "Si quieres más colores adicionales, indícalos en la descripción adicional.";

    private Colores() {
    }

    public static List<String> separar(String texto) {
        List<String> colores = new ArrayList<>();
        if (texto == null) {
            return colores;
        }
        for (String parte : texto.split(",")) {
            agregarSinRepetir(colores, parte);
        }
        return colores;
    }

    public static List<String> limpiar(List<String> crudos) {
        List<String> colores = new ArrayList<>();
        if (crudos == null) {
            return colores;
        }
        for (String crudo : crudos) {
            agregarSinRepetir(colores, crudo);
        }
        return colores;
    }

    public static String unir(List<String> colores) {
        return String.join(SEPARADOR, colores);
    }

    private static void agregarSinRepetir(List<String> colores, String crudo) {
        if (crudo == null) {
            return;
        }
        String color = crudo.trim();
        if (color.isEmpty()) {
            return;
        }
        for (String existente : colores) {
            if (existente.equalsIgnoreCase(color)) {
                return;
            }
        }
        colores.add(color);
    }
}
