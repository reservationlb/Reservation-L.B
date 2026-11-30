package com.latinburger.dto;

/** Métodos del carrusel del abono. {@code valor} se guarda en abono.medio_pago (igual que antes). */
public enum MetodoPago {

    NEQUI("Nequi", "Nequi", "📱", "Paga desde tu app Nequi al número del restaurante.", true, true),
    DAVIPLATA("Daviplata", "Daviplata", "📲", "Paga desde tu app Daviplata al número del restaurante.", true, true),
    TRANSFERENCIA("Transferencia bancaria", "Cuenta bancaria del restaurante", "🏦",
            "Transfiere a la cuenta del restaurante y guarda el comprobante.", true, true),
    TARJETA_DEBITO("Tarjeta débito", "Tarjeta débito", "💳",
            "El restaurante te confirmará el cobro con datáfono.", false, true),
    TARJETA_CREDITO("Tarjeta crédito", "Tarjeta crédito", "💳",
            "El restaurante te confirmará el cobro con datáfono.", false, true),
    AL_TERMINAR("Efectivo al terminar el evento", "Al terminar el evento (efectivo)", "💵",
            "No se registra abono ahora: pagas el total al terminar el evento.", false, false);

    private final String valor;
    private final String titulo;
    private final String icono;
    private final String detalle;
    private final boolean requiereReferencia;
    private final boolean registraAbono;

    MetodoPago(String valor, String titulo, String icono, String detalle,
               boolean requiereReferencia, boolean registraAbono) {
        this.valor = valor;
        this.titulo = titulo;
        this.icono = icono;
        this.detalle = detalle;
        this.requiereReferencia = requiereReferencia;
        this.registraAbono = registraAbono;
    }

    public String getValor() { return valor; }
    public String getTitulo() { return titulo; }
    public String getIcono() { return icono; }
    public String getDetalle() { return detalle; }
    public boolean isRequiereReferencia() { return requiereReferencia; }
    public boolean isRegistraAbono() { return registraAbono; }

    public static MetodoPago desdeValor(String valor) {
        if (valor == null) {
            return null;
        }
        for (MetodoPago m : values()) {
            if (m.valor.equals(valor.trim())) {
                return m;
            }
        }
        return null;
    }
}
