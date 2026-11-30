package com.latinburger.service;

import com.latinburger.entity.Disponibilidad;
import com.latinburger.repository.DisponibilidadRepository;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class DisponibilidadService {

    public static final String DISPONIBLE = "Disponible";
    public static final String INACTIVO = "Inactivo";

    private static final DateTimeFormatter FECHA_LARGA =
            DateTimeFormatter.ofPattern("EEEE d 'de' MMMM 'de' yyyy", new Locale("es", "CO"));

    private final DisponibilidadRepository disponibilidadRepository;

    public DisponibilidadService(DisponibilidadRepository disponibilidadRepository) {
        this.disponibilidadRepository = disponibilidadRepository;
    }

    public List<Disponibilidad> listarDisponibles(LocalDate fechaFiltro) {
        return fechaFiltro != null
                ? disponibilidadRepository.listarDisponiblesPorFecha(fechaFiltro)
                : disponibilidadRepository.listarDisponibles();
    }

    public List<Disponibilidad> listarTodas() {
        return disponibilidadRepository.findAllByOrderByFechaDescIdDisponibilidadAsc();
    }

    public Disponibilidad consultarLibrePorId(int id) {
        return disponibilidadRepository.buscarLibrePorId(id).orElse(null);
    }

    public static boolean esLibre(String estado) {
        if (estado == null) {
            return false;
        }
        String e = estado.trim();
        return e.equalsIgnoreCase(DISPONIBLE) || e.equalsIgnoreCase("Activo");
    }

    /** Lee el día bloqueándolo hasta que termine la transacción que crea la reserva. */
    @Transactional
    public Disponibilidad consultarDiaConBloqueo(int id) {
        return disponibilidadRepository.buscarConBloqueo(id).orElse(null);
    }

    public boolean existeDia(LocalDate fecha) {
        return disponibilidadRepository.existsByFecha(fecha);
    }

    public boolean tieneReservas(int id) {
        return disponibilidadRepository.contarReservasDelDia(id) > 0;
    }

    public Disponibilidad consultarDisponibilidad(int id) {
        return disponibilidadRepository.findById(id).orElse(null);
    }

    @Transactional
    public boolean insertarDisponibilidad(Disponibilidad disp) {
        disp.setIdDisponibilidad(0);
        disp.setHora(null);
        disponibilidadRepository.save(disp);
        return true;
    }

    @Transactional
    public boolean actualizarDisponibilidad(Disponibilidad disp) {
        if (!disponibilidadRepository.existsById(disp.getIdDisponibilidad())) {
            return false;
        }
        disponibilidadRepository.save(disp);
        return true;
    }

    @Transactional
    public boolean inactivarDisponibilidad(int id) {
        return disponibilidadRepository.inactivar(id) > 0;
    }

    @Transactional
    public boolean activarDisponibilidad(int id) {
        return disponibilidadRepository.activar(id) > 0;
    }

    @Transactional
    public boolean eliminarDisponibilidad(int id) {
        if (!disponibilidadRepository.existsById(id)) {
            return false;
        }
        disponibilidadRepository.deleteById(id);
        return true;
    }

    /** Solo se quita un día sin reservas. */
    @Transactional
    public boolean eliminarSiNoTieneReservas(int id) {
        if (!disponibilidadRepository.existsById(id) || tieneReservas(id)) {
            return false;
        }
        disponibilidadRepository.deleteById(id);
        return true;
    }

    public List<Map<String, String>> convertirAMapa(List<Disponibilidad> lista) {
        List<Map<String, String>> resultado = new ArrayList<>();
        for (Disponibilidad d : lista) {
            Map<String, String> item = new HashMap<>();
            item.put("id", String.valueOf(d.getIdDisponibilidad()));
            item.put("fecha", d.getFechaTexto());
            item.put("fechaLarga", fechaLarga(d.getFecha()));
            item.put("estado", d.getEstado());
            resultado.add(item);
        }
        return resultado;
    }

    /** "Viernes 4 de diciembre de 2026". */
    public static String fechaLarga(LocalDate fecha) {
        if (fecha == null) {
            return "";
        }
        String texto = fecha.format(FECHA_LARGA);
        return Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
    }
}
