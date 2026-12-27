package com.banca.pagos.service;

import com.banca.pagos.model.PagoDocument;
import com.banca.pagos.model.PagoEvent;
import com.banca.pagos.model.PagoRequest;
import com.banca.pagos.model.PagoResponse;
import com.banca.pagos.repository.PagoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PagoServiceTest {
    @Mock
    private WebClient webClient;

    @Mock
    private PagoRepository pagoRepository;

    @Mock
    private KafkaTemplate<String, PagoEvent> kafkaTemplate;

    @InjectMocks
    private PagoService pagoService;

    @Test
    void procesarPagoEnSoles_debeGuardarYPublicarEnKafka() {
        // Arrange
        PagoRequest request = new PagoRequest();
        request.setClienteId("CLI-001");
        request.setMonto(250.0);
        request.setMoneda("PEN");

        PagoDocument documentoGuardado = PagoDocument.builder()
                .id("TX-12345")
                .clienteId("CLI-001")
                .montoOriginal(250.0)
                .moneda("PEN")
                .tipoCambio(1.0)
                .montoEnSoles(250.0)
                .estado("COMPLETADO")
                .fechaCreacion(LocalDateTime.now())
                .build();

        when(pagoRepository.save(any(PagoDocument.class))).thenReturn(Mono.just(documentoGuardado));

        // Act
        Mono<PagoResponse> resultado = pagoService.procesarPago(Mono.just(request));

        // Assert con StepVerifier
        StepVerifier.create(resultado)
                .expectNextMatches(resp ->
                        resp.getTransaccionId().equals("TX-12345") &&
                                resp.getMontoEnSoles().equals(250.0) &&
                                resp.getEstado().equals("COMPLETADO")
                )
                .verifyComplete();

        verify(kafkaTemplate).send(eq("pagos-procesados"), eq("TX-12345"), any(PagoEvent.class));
    }
}
