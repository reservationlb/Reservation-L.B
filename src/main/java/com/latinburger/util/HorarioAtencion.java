package com.latinburger.util;

import java.time.LocalTime;

/** Horario en el que el restaurante recibe eventos. */
public final class HorarioAtencion {
    public static final LocalTime APERTURA = LocalTime.of(8, 0);
    public static final LocalTime CIERRE = LocalTime.of(22, 0);
    public static final String MENSAJE =
            "El horario de atención es de 8:00 a.m. a 10:00 p.m. Por favor elige una hora dentro de ese rango.";

    private HorarioAtencion() {
    }

    public static boolean contiene(LocalTime hora) {
        return hora != null && !hora.isBefore(APERTURA) && !hora.isAfter(CIERRE);
    }
}
