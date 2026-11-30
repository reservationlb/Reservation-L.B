package com.latinburger.controller.vista;

import com.latinburger.entity.Disponibilidad;
import com.latinburger.service.DisponibilidadService;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AdminDisponibilidadController {

    private final DisponibilidadService disponibilidadService;

    public AdminDisponibilidadController(DisponibilidadService disponibilidadService) {
        this.disponibilidadService = disponibilidadService;
    }

    @GetMapping("/AdminDisponibilidadServlet")
    public String listar(Model model) {
        cargar(model);
        return "administrador/Disponibilidad";
    }

    @PostMapping("/AdminDisponibilidadServlet")
    public String accion(@RequestParam(value = "accion", required = false) String accion,
                         @RequestParam(value = "fecha", required = false) String fecha,
                         @RequestParam(value = "idDisponibilidad", required = false) String idDisponibilidad,
                         Model model) {
        String error = null;
        if ("agregar".equals(accion)) {
            try {
                LocalDate dia = LocalDate.parse(fecha);
                if (dia.isBefore(LocalDate.now())) {
                    error = "No puedes habilitar un día que ya pasó.";
                } else if (disponibilidadService.existeDia(dia)) {
                    error = "Ese día ya está habilitado.";
                } else {
                    Disponibilidad nueva = new Disponibilidad();
                    nueva.setFecha(dia);
                    nueva.setEstado(DisponibilidadService.DISPONIBLE);
                    disponibilidadService.insertarDisponibilidad(nueva);
                }
            } catch (DateTimeParseException | NullPointerException e) {
                error = "Fecha inválida.";
            } catch (DataAccessException e) {
                error = "No se pudo agregar el día. Intenta nuevamente.";
            }
        } else if ("eliminar".equals(accion)) {
            try {
                if (!disponibilidadService.eliminarSiNoTieneReservas(Integer.parseInt(idDisponibilidad))) {
                    error = "Solo se pueden quitar días sin reservas. Si no quieres más reservas ese día, ciérralo.";
                }
            } catch (NumberFormatException ignored) {
            }
        } else if ("cerrar".equals(accion) || "abrir".equals(accion)) {
            try {
                int id = Integer.parseInt(idDisponibilidad);
                if ("cerrar".equals(accion)) {
                    disponibilidadService.inactivarDisponibilidad(id);
                } else {
                    disponibilidadService.activarDisponibilidad(id);
                }
            } catch (NumberFormatException ignored) {
            }
        }

        if (error != null) {
            model.addAttribute("error", error);
            cargar(model);
            return "administrador/Disponibilidad";
        }
        return "redirect:/AdminDisponibilidadServlet";
    }

    private void cargar(Model model) {
        model.addAttribute("disponibilidades", disponibilidadService.listarTodas());
        model.addAttribute("hoy", LocalDate.now().toString());
        model.addAttribute("seccionActiva", "disponibilidad");
    }
}
