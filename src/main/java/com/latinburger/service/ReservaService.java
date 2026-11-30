package com.latinburger.service;

import com.latinburger.entity.Abono;
import com.latinburger.entity.Disponibilidad;
import com.latinburger.entity.Reserva;
import com.latinburger.entity.ReservaProducto;
import com.latinburger.entity.TipoDecoracion;
import com.latinburger.entity.TipoEvento;
import com.latinburger.repository.ReservaRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@Transactional(readOnly = true)
public class ReservaService {

    public static final int HORARIO_NO_DISPONIBLE = -1;

    public static final int ERROR_INESPERADO = -2;

    /** Ya hay otra reserva vigente a esa hora ese día. */
    public static final int HORA_OCUPADA = -3;

    public static final String PENDIENTE = "Pendiente";
    public static final String CANCELADA = "Cancelada";

    private final ReservaRepository reservaRepository;
    private final DisponibilidadService disponibilidadService;
    private final ReservaProductoService reservaProductoService;
    private final AbonoService abonoService;

    public ReservaService(ReservaRepository reservaRepository,
                          DisponibilidadService disponibilidadService,
                          ReservaProductoService reservaProductoService,
                          AbonoService abonoService) {
        this.reservaRepository = reservaRepository;
        this.disponibilidadService = disponibilidadService;
        this.reservaProductoService = reservaProductoService;
        this.abonoService = abonoService;
    }

    @Transactional
    public int insertarReservaCompleta(Reserva reserva, List<ReservaProducto> items, Abono abono) {
        // El día se bloquea mientras se guarda: dos clientes no toman la misma hora a la vez
        Disponibilidad dia = disponibilidadService.consultarDiaConBloqueo(reserva.getDisponibilidadIdDisponibilidad());
        if (dia == null || !DisponibilidadService.esLibre(dia.getEstado())) {
            return HORARIO_NO_DISPONIBLE;
        }
        if (dia.getFecha() != null) {
            reserva.setFecha(dia.getFecha());
        }
        if (horaOcupada(reserva.getFecha(), reserva.getHora())) {
            return HORA_OCUPADA;
        }

        reserva.setIdReserva(0);
        reserva.setEstado(PENDIENTE);
        Reserva guardada = reservaRepository.saveAndFlush(reserva);
        int idReservaGenerado = guardada.getIdReserva();

        if (items != null) {
            for (ReservaProducto item : items) {
                item.setReservaIdReserva(idReservaGenerado);
                reservaProductoService.insertar(item);
            }
        }
        if (abono != null) {
            abono.setReservaIdReserva(idReservaGenerado);
            abonoService.insertar(abono);
        }
        return idReservaGenerado;
    }

    public List<String> horasOcupadas(LocalDate fecha) {
        List<String> horas = new ArrayList<>();
        if (fecha == null) {
            return horas;
        }
        for (LocalTime hora : reservaRepository.horasOcupadas(fecha)) {
            horas.add(hora.format(DateTimeFormatter.ofPattern("HH:mm")));
        }
        return horas;
    }

    public boolean horaOcupada(LocalDate fecha, LocalTime hora) {
        if (fecha == null || hora == null) {
            return false;
        }
        return reservaRepository.horasOcupadas(fecha).contains(hora);
    }

    public BigDecimal calcularTotal(TipoEvento evento, TipoDecoracion decoracion, BigDecimal totalPlatos) {
        BigDecimal valorEvento = evento != null && evento.getValorEvento() != null ? evento.getValorEvento() : BigDecimal.ZERO;
        BigDecimal valorDecoracion = decoracion != null && decoracion.getValorDecoracion() != null
                ? decoracion.getValorDecoracion() : BigDecimal.ZERO;
        return valorEvento.add(valorDecoracion).add(totalPlatos != null ? totalPlatos : BigDecimal.ZERO);
    }

    public List<Map<String, String>> listarPorUsuario(int idUsuario) {
        List<Map<String, String>> lista = new ArrayList<>();
        for (Object[] fila : reservaRepository.listarPorUsuarioConDetalle(idUsuario)) {
            Reserva r = (Reserva) fila[0];
            Map<String, String> m = new HashMap<>();
            m.put("id_pedido", String.valueOf(r.getIdReserva()));
            m.put("fecha", r.getFechaTexto() + " " + r.getHoraTexto());
            m.put("total", formatoMiles(r.getValorReserva()));
            m.put("estado", r.getEstado());
            m.put("evento", (String) fila[1]);
            m.put("decoracion", (String) fila[2]);
            lista.add(m);
        }
        return lista;
    }

    public List<Map<String, String>> listarTodasConDetalle() {
        List<Map<String, String>> lista = new ArrayList<>();
        for (Object[] fila : reservaRepository.listarTodasConDetalle()) {
            Reserva r = (Reserva) fila[0];
            Map<String, String> m = new HashMap<>();
            m.put("id_reserva", String.valueOf(r.getIdReserva()));
            m.put("fecha", r.getFechaTexto());
            m.put("hora", r.getHoraTexto());
            m.put("numero_persona", String.valueOf(r.getNumeroPersona()));
            m.put("total", formatoMiles(r.getValorReserva()));
            m.put("estado", r.getEstado());
            m.put("evento", (String) fila[1]);
            m.put("decoracion", (String) fila[2]);
            m.put("cliente", fila[3] + " " + fila[4]);
            lista.add(m);
        }
        return lista;
    }

    public List<Reserva> listarPorUsuarioCompleta(int idUsuario) {
        return reservaRepository.findByUsuarioIdUsuarioOrderByFechaDescHoraDesc(idUsuario);
    }

    public Reserva consultarReserva(int idReserva) {
        return reservaRepository.findById(idReserva).orElse(null);
    }

    @Transactional
    public boolean actualizarEstado(int idReserva, String nuevoEstado) {
        return reservaRepository.actualizarEstado(idReserva, nuevoEstado) > 0;
    }

    @Transactional
    public boolean cancelarReserva(int idReserva) {
        Reserva r = consultarReserva(idReserva);
        if (r == null) {
            return false;
        }
        // Al cancelar la hora queda libre sola: las canceladas no cuentan como ocupadas
        return actualizarEstado(idReserva, CANCELADA);
    }

    @Transactional
    public boolean insertarReserva(Reserva reserva) {
        reserva.setIdReserva(0);
        reservaRepository.save(reserva);
        return true;
    }

    @Transactional
    public boolean actualizarReserva(Reserva reserva) {
        if (!reservaRepository.existsById(reserva.getIdReserva())) {
            return false;
        }
        reservaRepository.save(reserva);
        return true;
    }

    @Transactional
    public boolean eliminarReserva(int idReserva) {
        if (!reservaRepository.existsById(idReserva)) {
            return false;
        }
        reservaRepository.deleteById(idReserva);
        return true;
    }


    public int contarReservasHoy() {
        return entero(reservaRepository.contarReservasHoy());
    }

    public double sumarValorHoy() {
        return decimal(reservaRepository.sumarValorHoy());
    }

    public int contarReservasPendientes() {
        return entero(reservaRepository.contarReservasPendientes());
    }

    public int contarReservasMes(int anio, int mes) {
        return entero(reservaRepository.contarReservasMes(anio, mes));
    }

    public double sumarValorMes(int anio, int mes) {
        return decimal(reservaRepository.sumarValorMes(anio, mes));
    }

    private static int entero(Number n) {
        return n != null ? n.intValue() : 0;
    }

    private static double decimal(Number n) {
        return n != null ? n.doubleValue() : 0d;
    }

    private static String formatoMiles(BigDecimal valor) {
        return String.format("%,.0f", valor != null ? valor.doubleValue() : 0d);
    }
}
