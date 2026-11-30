package com.latinburger.util;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.sql.Timestamp;
import org.springframework.stereotype.Component;


@Component("formato")
public class Formato {

    public String moneda(Object valor) {
        if (valor == null) {
            return "0";
        }
        if (valor instanceof BigDecimal) {
            return String.format("%,.0f", (BigDecimal) valor);
        }
        if (valor instanceof Number) {
            return String.format("%,.0f", ((Number) valor).doubleValue());
        }
        return String.valueOf(valor);
    }

    public String sinSeparador(double valor) {
        return String.format("%.0f", valor);
    }

    public long entero(double valor) {
        return (long) valor;
    }

    public String fechaHora(LocalDateTime valor) {
        return valor != null ? Timestamp.valueOf(valor).toString() : "";
    }

    public String claseBadge(String estado) {
        if (estado == null) {
            return "badge-pendiente";
        }
        switch (estado) {
            case "Confirmada":
                return "badge-confirmada";
            case "En preparación":
                return "badge-preparacion";
            case "Entregada":
                return "badge-entregada";
            case "Cancelada":
                return "badge-cancelada";
            default:
                return "badge-pendiente";
        }
    }

    public String claseEstadoCliente(String estado) {
        if (estado == null) {
            return "badge-Pendiente";
        }
        return "badge-" + estado.trim().replace(" ", "_").replace("ó", "o").replace("í", "i");
    }
}
