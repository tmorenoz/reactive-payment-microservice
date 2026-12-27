package com.banca.pagos.model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PagoEvent {
    private String transaccionId;
    private String clienteId;
    private Double montoEnSoles;
    private String estado;
}
