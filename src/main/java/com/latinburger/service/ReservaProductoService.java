package com.latinburger.service;

import com.latinburger.entity.ReservaProducto;
import com.latinburger.repository.ReservaProductoRepository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ReservaProductoService {

    private final ReservaProductoRepository reservaProductoRepository;

    public ReservaProductoService(ReservaProductoRepository reservaProductoRepository) {
        this.reservaProductoRepository = reservaProductoRepository;
    }

    @Transactional
    public ReservaProducto insertar(ReservaProducto item) {
        return reservaProductoRepository.save(item);
    }

    public List<ReservaProducto> listarPorReserva(int idReserva) {
        List<ReservaProducto> lista = new ArrayList<>();
        for (Object[] fila : reservaProductoRepository.listarPorReservaConNombre(idReserva)) {
            ReservaProducto item = (ReservaProducto) fila[0];
            String nombre = (String) fila[1];
            String sabor = item.getSabor();
            item.setNombreProducto(sabor != null && !sabor.trim().isEmpty() ? nombre + " (" + sabor + ")" : nombre);
            lista.add(item);
        }
        return lista;
    }

    public List<Map<String, String>> popularidadPlatos(int limite) {
        List<Map<String, String>> lista = new ArrayList<>();
        for (Object[] fila : reservaProductoRepository.popularidadPlatos(PageRequest.of(0, limite))) {
            Map<String, String> m = new HashMap<>();
            m.put("nombre", (String) fila[0]);
            m.put("unidades", String.valueOf(fila[1] != null ? ((Number) fila[1]).intValue() : 0));
            m.put("ingresos", String.format("%,.0f", fila[2] != null ? ((Number) fila[2]).doubleValue() : 0d));
            lista.add(m);
        }
        return lista;
    }
}
