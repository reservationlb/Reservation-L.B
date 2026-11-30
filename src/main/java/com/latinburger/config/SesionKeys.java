package com.latinburger.config;

public final class SesionKeys {

    public static final String USUARIO_LOGUEADO = "usuarioLogueado";
    public static final String NOMBRE_CLIENTE = "nombreCliente";
    public static final String ROL_ID = "rolId";

    public static final String RESERVA_FECHA = "reservaFecha";
    public static final String RESERVA_HORA = "reservaHora";
    public static final String RESERVA_ID_DISPONIBILIDAD = "reservaIdDisponibilidad";
    public static final String RESERVA_ID_TIPO_EVENTO = "reservaIdTipoEvento";
    public static final String RESERVA_NUMERO_PERSONAS = "reservaNumeroPersonas";
    public static final String RESERVA_ID_TIPO_DECORACION = "reservaIdTipoDecoracion";
    public static final String RESERVA_COLOR = "reservaColor";
    public static final String RESERVA_COMENTARIOS = "reservaComentarios";
    public static final String CARRITO_PRODUCTOS = "carritoProductos";
    public static final String ULTIMA_RESERVA_ID = "ultimaReservaId";

    public static final int ROL_ADMINISTRADOR = 1;

    public static final int ROL_CLIENTE = 2;

    private SesionKeys() {
    }
}
