package com.latinburger.controller.vista;

import com.latinburger.config.AutenticacionInterceptor;
import com.latinburger.config.SesionKeys;
import com.latinburger.dto.ItemCarrito;
import com.latinburger.dto.MetodoPago;
import com.latinburger.entity.Abono;
import com.latinburger.entity.Color;
import com.latinburger.entity.Disponibilidad;
import com.latinburger.entity.Reserva;
import com.latinburger.entity.TipoDecoracion;
import com.latinburger.entity.TipoEvento;
import com.latinburger.entity.Usuario;
import com.latinburger.service.CarritoService;
import com.latinburger.service.CatalogoService;
import com.latinburger.service.DisponibilidadService;
import com.latinburger.service.MenuInicioService;
import com.latinburger.service.ProductoService;
import com.latinburger.service.ReservaService;
import com.latinburger.service.TipoMenuService;
import com.latinburger.util.Colores;
import com.latinburger.util.HorarioAtencion;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ReservaClienteController {

    private static final Logger log = LoggerFactory.getLogger(ReservaClienteController.class);

    private static final String MSG_CARRITO_VACIO =
            "Tu pedido está vacío. Agrega al menos un plato antes de continuar.";

    @Value("${pago.nequi:}")
    private String pagoNequi;

    @Value("${pago.daviplata:}")
    private String pagoDaviplata;

    @Value("${pago.transferencia:}")
    private String pagoTransferencia;

    private final DisponibilidadService disponibilidadService;
    private final CatalogoService catalogoService;
    private final ProductoService productoService;
    private final CarritoService carritoService;
    private final TipoMenuService tipoMenuService;
    private final ReservaService reservaService;
    private final MenuInicioService menuInicioService;

    public ReservaClienteController(DisponibilidadService disponibilidadService, CatalogoService catalogoService,
                                    ProductoService productoService, CarritoService carritoService,
                                    TipoMenuService tipoMenuService, ReservaService reservaService,
                                    MenuInicioService menuInicioService) {
        this.menuInicioService = menuInicioService;
        this.disponibilidadService = disponibilidadService;
        this.catalogoService = catalogoService;
        this.productoService = productoService;
        this.carritoService = carritoService;
        this.tipoMenuService = tipoMenuService;
        this.reservaService = reservaService;
    }

    @GetMapping("/Reservar")
    public String reservar(HttpServletRequest request) {
        return AutenticacionInterceptor.haySesion(request) ? "redirect:/DisponibilidadServlet" : "redirect:/LoginServlet";
    }

    // --------------------------- 1. Disponibilidad --------------------------
    // El administrador habilita solo DÍAS; el cliente elige el día y escribe la hora.

    @GetMapping("/DisponibilidadServlet")
    public String disponibilidad(Model model) {
        cargarDiasDisponibles(model);
        return "cliente/Disponibilidad";
    }

    @PostMapping("/DisponibilidadServlet")
    public String disponibilidadPost(@RequestParam(value = "idDisponibilidad", required = false) String idDisponibilidadStr,
                                     @RequestParam(value = "hora", required = false) String horaStr,
                                     HttpSession session, Model model) {
        Disponibilidad dia = null;
        try {
            dia = disponibilidadService.consultarLibrePorId(Integer.parseInt(idDisponibilidadStr.trim()));
        } catch (NumberFormatException | NullPointerException e) {
            // no eligió ningún día
        }

        LocalTime hora = null;
        String error = null;
        if (dia == null || !fechaPermitida(dia.getFecha())) {
            error = "Elige uno de los días disponibles de la lista.";
        } else {
            try {
                String limpia = horaStr.trim();
                hora = LocalTime.parse(limpia.length() == 5 ? limpia + ":00" : limpia);
            } catch (DateTimeParseException | NullPointerException e) {
                error = "Indica la hora de tu evento.";
            }
        }
        if (error == null) {
            error = validarFechaHora(dia.getFecha(), hora);
        }
        if (error == null && reservaService.horaOcupada(dia.getFecha(), hora)) {
            error = mensajeHoraOcupada(dia.getFecha());
        }

        if (error != null) {
            model.addAttribute("mensajeErrorBD", error);
            model.addAttribute("diaElegido", idDisponibilidadStr);
            model.addAttribute("horaElegida", horaStr);
            cargarDiasDisponibles(model);
            return "cliente/Disponibilidad";
        }

        session.setAttribute(SesionKeys.RESERVA_FECHA, dia.getFecha().toString());
        session.setAttribute(SesionKeys.RESERVA_HORA, hora.format(HORA_CORTA));
        session.setAttribute(SesionKeys.RESERVA_ID_DISPONIBILIDAD, dia.getIdDisponibilidad());
        return "redirect:/EventoServlet";
    }

    private void cargarDiasDisponibles(Model model) {
        List<Disponibilidad> lista = new ArrayList<>();
        for (Disponibilidad d : disponibilidadService.listarDisponibles(null)) {
            if (fechaPermitida(d.getFecha())) {
                lista.add(d);
            }
        }
        model.addAttribute("diasDisponibles", disponibilidadService.convertirAMapa(lista));
        model.addAttribute("horaMinima", HorarioAtencion.APERTURA.format(HORA_CORTA));
        model.addAttribute("horaMaxima", HorarioAtencion.CIERRE.format(HORA_CORTA));
    }

    private String mensajeHoraOcupada(LocalDate fecha) {
        List<String> ocupadas = reservaService.horasOcupadas(fecha);
        String detalle = ocupadas.isEmpty() ? "" : " Horas ya tomadas ese día: " + String.join(", ", ocupadas) + ".";
        return "Esa hora ya está reservada para ese día." + detalle + " Elige otra hora.";
    }

    private static final int MAXIMO_PERSONAS = 80;
    private static final DateTimeFormatter HORA_CORTA = DateTimeFormatter.ofPattern("HH:mm");

    private static LocalDate fechaMinima() {
        return LocalDate.now();
    }

    private static LocalDate fechaMaxima() {
        return LocalDate.of(LocalDate.now().getYear(), 12, 31);
    }

    private static boolean fechaPermitida(LocalDate fecha) {
        return fecha != null && !fecha.isBefore(fechaMinima()) && !fecha.isAfter(fechaMaxima());
    }

    private static String validarFechaHora(LocalDate fecha, LocalTime hora) {
        if (!fechaPermitida(fecha)) {
            return mensajeRangoFechas();
        }
        if (!HorarioAtencion.contiene(hora)) {
            return HorarioAtencion.MENSAJE;
        }
        if (fecha.equals(LocalDate.now()) && !hora.isAfter(LocalTime.now())) {
            return "Esa hora ya pasó. Por favor elige una hora posterior.";
        }
        return null;
    }

    private static String mensajeRangoFechas() {
        return "Solo puedes reservar desde hoy hasta el 31 de diciembre de " + fechaMaxima().getYear() + ".";
    }


    @GetMapping("/EventoServlet")
    public String evento(HttpSession session, Model model) {
        if (session.getAttribute(SesionKeys.RESERVA_FECHA) == null) {
            return "redirect:/DisponibilidadServlet";
        }
        model.addAttribute("listaEventos", catalogoService.listarEventos());
        return "cliente/Evento";
    }

    @PostMapping("/EventoServlet")
    public String eventoPost(@RequestParam(value = "idTipoEvento", required = false) String idTipoEventoStr,
                             @RequestParam(value = "numeroPersonas", required = false) String numeroPersonasStr,
                             HttpSession session, Model model) {
        try {
            int idTipoEvento = Integer.parseInt(idTipoEventoStr);
            int numeroPersonas = Integer.parseInt(numeroPersonasStr);
            if (numeroPersonas <= 0) {
                throw new IllegalArgumentException("El número de personas debe ser mayor a cero.");
            }
            if (numeroPersonas > MAXIMO_PERSONAS) {
                model.addAttribute("error", "El máximo de personas que se pueden reservar es " + MAXIMO_PERSONAS + ".");
                model.addAttribute("listaEventos", catalogoService.listarEventos());
                return "cliente/Evento";
            }
            session.setAttribute(SesionKeys.RESERVA_ID_TIPO_EVENTO, idTipoEvento);
            session.setAttribute(SesionKeys.RESERVA_NUMERO_PERSONAS, numeroPersonas);
            return "redirect:/DecoracionServlet";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", "Selecciona un tipo de evento e indica un número de personas válido.");
            model.addAttribute("listaEventos", catalogoService.listarEventos());
            return "cliente/Evento";
        }
    }


    @GetMapping("/DecoracionServlet")
    public String decoracion(HttpSession session, Model model) {
        if (session.getAttribute(SesionKeys.RESERVA_ID_TIPO_EVENTO) == null) {
            return "redirect:/EventoServlet";
        }
        model.addAttribute("listaDecoraciones", catalogoService.listarDecoraciones());
        return "cliente/Decoracion";
    }

    @PostMapping("/DecoracionServlet")
    public String decoracionPost(@RequestParam(value = "idTipoDecoracion", required = false) String idTipoDecoracionStr,
                                 HttpSession session, Model model) {
        try {
            int idTipoDecoracion = Integer.parseInt(idTipoDecoracionStr);
            session.setAttribute(SesionKeys.RESERVA_ID_TIPO_DECORACION, idTipoDecoracion);
            return "redirect:/ColorServlet";
        } catch (NumberFormatException e) {
            model.addAttribute("error", "Selecciona una decoración para continuar.");
            model.addAttribute("listaDecoraciones", catalogoService.listarDecoraciones());
            return "cliente/Decoracion";
        }
    }


    @GetMapping("/ColorServlet")
    public String color(HttpSession session, Model model) {
        if (session.getAttribute(SesionKeys.RESERVA_ID_TIPO_DECORACION) == null) {
            return "redirect:/DecoracionServlet";
        }
        cargarColores(model, Colores.separar((String) session.getAttribute(SesionKeys.RESERVA_COLOR)));
        return "cliente/Color";
    }

    @PostMapping("/ColorServlet")
    public String colorPost(@RequestParam(value = "color", required = false) List<String> coloresPedidos,
                            @RequestParam(value = "comentarios", required = false) String comentarios,
                            HttpSession session, Model model) {
        session.setAttribute(SesionKeys.RESERVA_COMENTARIOS, comentarios != null ? comentarios : "");

        List<String> pedidos = Colores.limpiar(coloresPedidos);
        List<String> elegidos = new ArrayList<>();
        String error = validarColores(pedidos, elegidos);
        if (error != null) {
            model.addAttribute("error", error);
            cargarColores(model, pedidos);
            return "cliente/Color";
        }
        session.setAttribute(SesionKeys.RESERVA_COLOR, Colores.unir(elegidos));
        return "redirect:/MenuServlet";
    }

    /** Valida la paleta (1 a 2 colores del catálogo) y deja en elegidos los nombres oficiales. */
    private String validarColores(List<String> pedidos, List<String> elegidos) {
        if (pedidos.isEmpty()) {
            return "Selecciona al menos un color para el evento.";
        }
        if (pedidos.size() > Colores.MAXIMO) {
            return Colores.MENSAJE_MAXIMO;
        }
        List<Color> catalogo = catalogoService.listarColores();
        for (String pedido : pedidos) {
            Color encontrado = null;
            for (Color c : catalogo) {
                if (c.getNombre().equalsIgnoreCase(pedido)) {
                    encontrado = c;
                    break;
                }
            }
            if (encontrado == null) {
                return "El color \"" + pedido + "\" no está disponible.";
            }
            elegidos.add(encontrado.getNombre());
        }
        if (Colores.unir(elegidos).length() > Colores.LARGO_COLUMNA) {
            return "Los nombres de los colores elegidos son demasiado largos.";
        }
        return null;
    }

    private void cargarColores(Model model, List<String> seleccionados) {
        model.addAttribute("listaColores", catalogoService.listarColores());
        model.addAttribute("coloresSeleccionados", seleccionados);
        model.addAttribute("maximoColores", Colores.MAXIMO);
        model.addAttribute("mensajeMaximoColores", Colores.MENSAJE_MAXIMO);
    }


    @GetMapping("/MenuServlet")
    public String menu(HttpSession session, Model model) {
        if (session.getAttribute(SesionKeys.RESERVA_COLOR) == null) {
            // Todavía no completó los pasos previos del asistente
            return "redirect:/DisponibilidadServlet";
        }
        cargarMenu(model);
        model.addAttribute("carritoInicial", carritoParaVista(carrito(session)));
        return "cliente/Menu";
    }

    @PostMapping("/MenuServlet")
    public String menuPost(@RequestParam(value = "carritoData", required = false) String carritoData,
                           HttpSession session, Model model) {
        List<ItemCarrito> carrito = carritoService.parsearCarritoCliente(carritoData);
        if (carrito.isEmpty()) {
            model.addAttribute("errorMenu", MSG_CARRITO_VACIO);
            cargarMenu(model);
            model.addAttribute("carritoInicial", new ArrayList<Map<String, Object>>());
            return "cliente/Menu";
        }
        session.setAttribute(SesionKeys.CARRITO_PRODUCTOS, new ArrayList<>(carrito));
        return "redirect:/ResumenServlet";
    }

    private static List<Map<String, Object>> carritoParaVista(List<ItemCarrito> carrito) {
        List<Map<String, Object>> items = new ArrayList<>();
        if (carrito != null) {
            for (ItemCarrito item : carrito) {
                Map<String, Object> m = new HashMap<>();
                m.put("id", String.valueOf(item.getIdProducto()));
                m.put("nombre", item.getNombre());
                m.put("precio", item.getPrecioUnitario());
                m.put("cantidad", item.getCantidad());
                m.put("sabor", item.getSabor());
                items.add(m);
            }
        }
        return items;
    }

    private void cargarMenu(Model model) {
        model.addAttribute("menuAgrupado", menuInicioService.menuAgrupado());
    }


    @GetMapping("/ResumenServlet")
    public String resumen(HttpSession session, Model model) {
        List<ItemCarrito> carrito = carrito(session);
        if (carrito == null || carrito.isEmpty()) {
            return "redirect:/MenuServlet";
        }
        Integer idTipoEvento = (Integer) session.getAttribute(SesionKeys.RESERVA_ID_TIPO_EVENTO);
        Integer idTipoDecoracion = (Integer) session.getAttribute(SesionKeys.RESERVA_ID_TIPO_DECORACION);
        if (idTipoEvento == null || idTipoDecoracion == null) {
            return "redirect:/DisponibilidadServlet";
        }
        cargarResumen(session, model, carrito, idTipoEvento, idTipoDecoracion);
        return "cliente/Resumen";
    }

    private void cargarResumen(HttpSession session, Model model, List<ItemCarrito> carrito,
                               int idTipoEvento, int idTipoDecoracion) {
        TipoEvento evento = catalogoService.consultarTipoEvento(idTipoEvento);
        TipoDecoracion decoracion = catalogoService.consultarTipoDecoracion(idTipoDecoracion);
        BigDecimal totalPlatos = carritoService.totalCarrito(carrito);

        model.addAttribute("carrito", carrito);
        model.addAttribute("evento", evento);
        model.addAttribute("decoracion", decoracion);
        model.addAttribute("totalPlatos", totalPlatos);
        BigDecimal totalGeneral = reservaService.calcularTotal(evento, decoracion, totalPlatos);
        model.addAttribute("totalGeneral", totalGeneral);
        model.addAttribute("reservaFecha", session.getAttribute(SesionKeys.RESERVA_FECHA));
        model.addAttribute("reservaHora", session.getAttribute(SesionKeys.RESERVA_HORA));
        model.addAttribute("reservaNumeroPersonas", session.getAttribute(SesionKeys.RESERVA_NUMERO_PERSONAS));
        model.addAttribute("reservaColor", session.getAttribute(SesionKeys.RESERVA_COLOR));
        model.addAttribute("reservaComentarios", session.getAttribute(SesionKeys.RESERVA_COMENTARIOS));
        model.addAttribute("metodosPago", MetodoPago.values());
        model.addAttribute("datosPago", datosPago());
        model.addAttribute("totalNumerico", totalGeneral.setScale(0, RoundingMode.HALF_UP).toPlainString());
    }

    /** Celular o cuenta de cada método, si el administrador lo configuró. */
    private Map<String, String> datosPago() {
        Map<String, String> datos = new HashMap<>();
        agregarDato(datos, MetodoPago.NEQUI, pagoNequi);
        agregarDato(datos, MetodoPago.DAVIPLATA, pagoDaviplata);
        agregarDato(datos, MetodoPago.TRANSFERENCIA, pagoTransferencia);
        return datos;
    }

    private static void agregarDato(Map<String, String> datos, MetodoPago metodo, String valor) {
        if (valor != null && !valor.trim().isEmpty()) {
            datos.put(metodo.name(), valor.trim());
        }
    }

    @PostMapping("/ResumenServlet")
    public String confirmar(@RequestParam(value = "metodoPago", required = false) String metodoPago,
                            @RequestParam(value = "montoAbono", required = false) String montoAbonoStr,
                            @RequestParam(value = "referenciaPago", required = false) String referenciaPago,
                            HttpSession session, Model model, RedirectAttributes redirect) {
        List<ItemCarrito> carrito = carrito(session);
        Integer idDisponibilidad = (Integer) session.getAttribute(SesionKeys.RESERVA_ID_DISPONIBILIDAD);
        Integer idTipoEvento = (Integer) session.getAttribute(SesionKeys.RESERVA_ID_TIPO_EVENTO);
        Integer idTipoDecoracion = (Integer) session.getAttribute(SesionKeys.RESERVA_ID_TIPO_DECORACION);
        String fechaStr = (String) session.getAttribute(SesionKeys.RESERVA_FECHA);
        String horaStr = (String) session.getAttribute(SesionKeys.RESERVA_HORA);
        Integer numeroPersonas = (Integer) session.getAttribute(SesionKeys.RESERVA_NUMERO_PERSONAS);
        String color = (String) session.getAttribute(SesionKeys.RESERVA_COLOR);
        String comentarios = (String) session.getAttribute(SesionKeys.RESERVA_COMENTARIOS);
        Usuario usuario = (Usuario) session.getAttribute(SesionKeys.USUARIO_LOGUEADO);

        if (carrito == null || carrito.isEmpty() || idTipoEvento == null || idDisponibilidad == null
                || idTipoDecoracion == null || fechaStr == null || horaStr == null) {
            return "redirect:/DisponibilidadServlet";
        }

        TipoEvento evento = catalogoService.consultarTipoEvento(idTipoEvento);
        TipoDecoracion decoracion = catalogoService.consultarTipoDecoracion(idTipoDecoracion);
        BigDecimal totalGeneral = reservaService.calcularTotal(evento, decoracion, carritoService.totalCarrito(carrito));

        // El abono se valida ANTES de crear la reserva: si algo falla se vuelve al resumen sin guardar nada
        Abono abono = null;
        MetodoPago metodo = MetodoPago.desdeValor(metodoPago);
        String errorPago = null;
        if (metodo == null) {
            errorPago = "Elige un método de pago en el carrusel.";
        } else if (metodo.isRegistraAbono()) {
            BigDecimal montoAbono = parsearMonto(montoAbonoStr);
            String referencia = referenciaPago != null ? referenciaPago.trim() : "";
            if (montoAbono == null || montoAbono.signum() <= 0) {
                errorPago = "Indica cuánto vas a abonar ahora.";
            } else if (montoAbono.compareTo(totalGeneral) > 0) {
                errorPago = "El abono no puede ser mayor al total del evento ($" + String.format("%,.0f", totalGeneral) + ").";
            } else if (metodo.isRequiereReferencia() && referencia.isEmpty()) {
                errorPago = "Escribe el número de referencia o comprobante de tu pago.";
            } else if (referencia.length() > 60) {
                errorPago = "La referencia es demasiado larga (máximo 60 caracteres).";
            } else {
                abono = new Abono();
                abono.setMedioPago(metodo.getValor());
                abono.setValorAbono(montoAbono);
                abono.setReferencia(referencia.isEmpty() ? null : referencia);
                abono.setEstado("Registrado");
            }
        }
        if (errorPago != null) {
            model.addAttribute("error", errorPago);
            model.addAttribute("metodoSel", metodoPago);
            model.addAttribute("montoSel", montoAbonoStr);
            model.addAttribute("referenciaSel", referenciaPago);
            cargarResumen(session, model, carrito, idTipoEvento, idTipoDecoracion);
            return "cliente/Resumen";
        }

        Reserva reserva = new Reserva();
        reserva.setFecha(LocalDate.parse(fechaStr));
        reserva.setHora(LocalTime.parse(horaStr.length() == 5 ? horaStr + ":00" : horaStr));
        reserva.setNumeroPersona(numeroPersonas != null ? numeroPersonas : 1);
        reserva.setValorReserva(totalGeneral);
        reserva.setDisponibilidadIdDisponibilidad(idDisponibilidad);
        reserva.setTipoMenuIdTipoMenu(tipoMenuService.idMenuParaReserva());
        reserva.setTipoDecoracionIdTipoDecoracion(idTipoDecoracion);
        reserva.setTipoEventoIdTipoEvento(idTipoEvento);
        reserva.setUsuarioIdUsuario(usuario.getIdUsuario());
        reserva.setColorEvento(color);
        reserva.setComentarios(comentarios);

        int idReservaGenerado;
        try {
            idReservaGenerado = reservaService.insertarReservaCompleta(reserva, carritoService.aDetalle(carrito), abono);
        } catch (RuntimeException e) {
            log.error("Error al confirmar la reserva: {}", e.getMessage(), e);
            idReservaGenerado = ReservaService.ERROR_INESPERADO;
        }

        if (idReservaGenerado == ReservaService.HORARIO_NO_DISPONIBLE) {
            redirect.addFlashAttribute("mensajeErrorBD", "Ese día ya no está disponible. Elige otro día de la lista.");
            return "redirect:/DisponibilidadServlet";
        } else if (idReservaGenerado == ReservaService.HORA_OCUPADA) {
            redirect.addFlashAttribute("mensajeErrorBD", mensajeHoraOcupada(reserva.getFecha()));
            return "redirect:/DisponibilidadServlet";
        } else if (idReservaGenerado < 0) {
            model.addAttribute("error", "Ocurrió un error al confirmar tu reserva. Intenta nuevamente.");
            cargarResumen(session, model, carrito, idTipoEvento, idTipoDecoracion);
            return "cliente/Resumen";
        }

        session.removeAttribute(SesionKeys.RESERVA_FECHA);
        session.removeAttribute(SesionKeys.RESERVA_HORA);
        session.removeAttribute(SesionKeys.RESERVA_ID_DISPONIBILIDAD);
        session.removeAttribute(SesionKeys.RESERVA_ID_TIPO_EVENTO);
        session.removeAttribute(SesionKeys.RESERVA_NUMERO_PERSONAS);
        session.removeAttribute(SesionKeys.RESERVA_ID_TIPO_DECORACION);
        session.removeAttribute(SesionKeys.RESERVA_COLOR);
        session.removeAttribute(SesionKeys.RESERVA_COMENTARIOS);
        session.removeAttribute(SesionKeys.CARRITO_PRODUCTOS);
        session.setAttribute(SesionKeys.ULTIMA_RESERVA_ID, idReservaGenerado);
        return "redirect:/FacturaServlet?id=" + idReservaGenerado;
    }

    private static BigDecimal parsearMonto(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(texto.trim()).setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private static List<ItemCarrito> carrito(HttpSession session) {
        return (List<ItemCarrito>) session.getAttribute(SesionKeys.CARRITO_PRODUCTOS);
    }
}
