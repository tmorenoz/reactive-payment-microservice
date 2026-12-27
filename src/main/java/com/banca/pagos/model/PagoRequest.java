package com.banca.pagos.model;

import lombok.Data;

@Data
public class PagoRequest {
    private String clienteId;
    private Double monto;
    private String moneda; // Ej. "USD" o "PEN"
}
