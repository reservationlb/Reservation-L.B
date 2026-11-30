package com.latinburger.service;

import com.latinburger.dto.GrupoMenu;
import com.latinburger.dto.SeccionMenu;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@Transactional(readOnly = true)
public class MenuInicioService {

    private static final Map<String, List<String>> GRUPOS = new LinkedHashMap<>();

    static {
        GRUPOS.put("Carnes y Pollos", Arrays.asList(
                "Cortes de Carne", "Cortes de Cerdo", "Cortes de Pollo",
                "Pollo a la Broaster", "Pollo al Horno"));
        GRUPOS.put("Platos Fuertes", Arrays.asList(
                "Pescados y Mariscos", "Arroces", "Pastas y Lasagnas",
                "Especiales", "Platos Medias Porciones"));
        GRUPOS.put("Sopas y Entradas", Arrays.asList(
                "Sopas Especiales", "Entradas"));
        GRUPOS.put("Comida Rápida", Arrays.asList(
                "Hamburguesas", "Perros Calientes", "Salchipapa",
                "Mazorcadas", "Porciones", "Crepes"));
        GRUPOS.put("Bebidas", Arrays.asList(
                "Bebidas", "Jugos Naturales", "Malteadas", "Granizados"));
        GRUPOS.put("Frutería", Arrays.asList(
                "Frutería"));
        GRUPOS.put("Menú Infantil", Arrays.asList(
                "Menú Latin Kids"));
    }

    private static final String OTROS = "Otros";

    private final ProductoService productoService;
    private final CatalogoService catalogoService;

    public MenuInicioService(ProductoService productoService, CatalogoService catalogoService) {
        this.productoService = productoService;
        this.catalogoService = catalogoService;
    }

    public List<GrupoMenu> menuAgrupado() {
        List<SeccionMenu> secciones =
                productoService.menuPorCategoria(catalogoService.listarCategoriasOrdenadas());

        Map<String, String> grupoDeCategoria = new LinkedHashMap<>();
        for (Map.Entry<String, List<String>> g : GRUPOS.entrySet()) {
            for (String categoria : g.getValue()) {
                grupoDeCategoria.put(normalizar(categoria), g.getKey());
            }
        }

        Map<String, GrupoMenu> grupos = new LinkedHashMap<>();
        for (String nombre : GRUPOS.keySet()) {
            grupos.put(nombre, new GrupoMenu(nombre, "grupo-" + slug(nombre)));
        }
        grupos.put(OTROS, new GrupoMenu(OTROS, "grupo-otros"));

        for (SeccionMenu s : secciones) {
            String grupo = grupoDeCategoria.getOrDefault(normalizar(s.getCategoria().getNombre()), OTROS);
            grupos.get(grupo).getSecciones().add(s);
        }

        List<GrupoMenu> resultado = new ArrayList<>();
        for (GrupoMenu g : grupos.values()) {
            List<String> orden = GRUPOS.get(g.getNombre());
            if (orden != null) {
                List<String> ordenNormalizado = new ArrayList<>();
                orden.forEach(c -> ordenNormalizado.add(normalizar(c)));
                g.getSecciones().sort((a, b) -> Integer.compare(
                        ordenNormalizado.indexOf(normalizar(a.getCategoria().getNombre())),
                        ordenNormalizado.indexOf(normalizar(b.getCategoria().getNombre()))));
            }
            if (!g.getSecciones().isEmpty()) {
                resultado.add(g);
            }
        }
        return resultado;
    }

    static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String sinTildes = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sinTildes.trim().replaceAll("\\s+", " ").toLowerCase();
    }

    private static String slug(String texto) {
        return normalizar(texto).replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
    }
}
