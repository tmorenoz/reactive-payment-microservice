package com.banca.pagos.model;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class PagoResponse {
    private String transaccionId;
    private String clienteId;
    private Double montoOriginal;
    private String moneda;
    private Double tipoCambio;
    private Double montoEnSoles;
    private String estado;
    private LocalDateTime fechaCreacion;
}
