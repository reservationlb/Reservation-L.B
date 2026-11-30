package com.latinburger.controller.vista;

import com.latinburger.service.MenuInicioService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

@Controller
public class InicioController {

    private static final Logger log = LoggerFactory.getLogger(InicioController.class);

    private final MenuInicioService menuInicioService;

    public InicioController(MenuInicioService menuInicioService) {
        this.menuInicioService = menuInicioService;
    }

    @RequestMapping(value = {"/", "/Inicio", "/InicioServlet"}, method = {RequestMethod.GET, RequestMethod.POST})
    public String inicio(Model model) {
        try {
            model.addAttribute("menuAgrupado", menuInicioService.menuAgrupado());
        } catch (RuntimeException e) {
            log.error("Error al cargar los datos en Inicio: {}", e.getMessage(), e);
        }
        model.addAttribute("ratingReal", "4.8");
        model.addAttribute("totalResenas", "150");
        return "cliente/Inicio";
    }
}
