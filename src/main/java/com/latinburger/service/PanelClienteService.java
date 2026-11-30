package com.latinburger.service;

import com.latinburger.entity.Abono;
import com.latinburger.entity.Color;
import com.latinburger.entity.Reserva;
import com.latinburger.util.Colores;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class PanelClienteService {

    private final ReservaService reservaService;
    private final CatalogoService catalogoService;
    private final TipoMenuService tipoMenuService;
    private final ReservaProductoService reservaProductoService;
    private final AbonoService abonoService;

    public PanelClienteService(ReservaService reservaService, CatalogoService catalogoService,
                               TipoMenuService tipoMenuService, ReservaProductoService reservaProductoService,
                               AbonoService abonoService) {
        this.reservaService = reservaService;
        this.catalogoService = catalogoService;
        this.tipoMenuService = tipoMenuService;
        this.reservaProductoService = reservaProductoService;
        this.abonoService = abonoService;
    }


    public List<Map<String, Object>> tarjetas(int idUsuario) {
        List<Map<String, Object>> tarjetas = new ArrayList<>();
        for (Reserva r : reservaService.listarPorUsuarioCompleta(idUsuario)) {
            List<Abono> abonos = abonoService.listarPorReserva(r.getIdReserva());
            BigDecimal totalAbonado = abonoService.totalAbonado(abonos);
            BigDecimal valorReserva = r.getValorReserva() != null ? r.getValorReserva() : BigDecimal.ZERO;
            BigDecimal saldoPendiente = valorReserva.subtract(totalAbonado);
            if (saldoPendiente.compareTo(BigDecimal.ZERO) < 0) {
                saldoPendiente = BigDecimal.ZERO;
            }

            Map<String, Object> tarjeta = new HashMap<>();
            tarjeta.put("reserva", r);
            tarjeta.put("evento", catalogoService.consultarTipoEvento(r.getTipoEventoIdTipoEvento()));
            tarjeta.put("decoracion", catalogoService.consultarTipoDecoracion(r.getTipoDecoracionIdTipoDecoracion()));
            tarjeta.put("tipoMenu", tipoMenuService.consultarTipoMenu(r.getTipoMenuIdTipoMenu()));
            tarjeta.put("colores", coloresDeLaReserva(r.getColorEvento()));
            tarjeta.put("productos", reservaProductoService.listarPorReserva(r.getIdReserva()));
            tarjeta.put("abonos", abonos);
            tarjeta.put("totalAbonado", totalAbonado);
            tarjeta.put("saldoPendiente", saldoPendiente);
            tarjetas.add(tarjeta);
        }
        return tarjetas;
    }

    private List<Color> coloresDeLaReserva(String colorEvento) {
        List<Color> colores = new ArrayList<>();
        for (String nombre : Colores.separar(colorEvento)) {
            Color color = catalogoService.consultarColorPorNombre(nombre);
            if (color == null) {
                color = new Color();
                color.setNombre(nombre);
            }
            colores.add(color);
        }
        return colores;
    }
}
