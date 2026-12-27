package com.banca.pagos.service;

import com.banca.pagos.model.*;
import com.banca.pagos.repository.PagoRepository;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class PagoService {

    private final WebClient webClient;
    private final PagoRepository pagoRepository;
    private final KafkaTemplate<String, PagoEvent> kafkaTemplate;

    private static final String TOPIC_PAGOS = "pagos-procesados";

    public Mono<PagoResponse> procesarPago(Mono<PagoRequest> requestMono) {
        return requestMono
                .flatMap(req -> obtenerTipoCambio(req.getMoneda())
                        .map(tasa -> PagoDocument.builder()
                                .clienteId(req.getClienteId())
                                .montoOriginal(req.getMonto())
                                .moneda(req.getMoneda().toUpperCase())
                                .tipoCambio(tasa)
                                .montoEnSoles(Math.round(req.getMonto() * tasa * 100.0) / 100.0)
                                .estado("COMPLETADO")
                                .fechaCreacion(LocalDateTime.now())
                                .build()))
                .flatMap(pagoRepository::save)
                .doOnSuccess(guardado -> {
                    PagoEvent evento = PagoEvent.builder()
                            .transaccionId(guardado.getId())
                            .clienteId(guardado.getClienteId())
                            .montoEnSoles(guardado.getMontoEnSoles())
                            .estado(guardado.getEstado())
                            .build();
                    kafkaTemplate.send(TOPIC_PAGOS, guardado.getId(), evento);
                    log.info("Evento enviado a Kafka [{}]: {}", TOPIC_PAGOS, evento);
                })
                .map(this::toResponse);
    }

    public Flux<PagoResponse> listarPagos() {
        return pagoRepository.findAll().map(this::toResponse);
    }

    private Mono<Double> obtenerTipoCambio(String moneda) {
        if ("PEN".equalsIgnoreCase(moneda)) {
            return Mono.just(1.0);
        }
        return webClient.get()
                .uri("https://er-api.com" + moneda.toUpperCase())
                .retrieve()
                .bodyToMono(JsonNode.class)
                .map(json -> json.path("rates").path("PEN").asDouble(3.75))
                .onErrorReturn(3.75); // Fallback reactivo si falla la API externa
    }

    private PagoResponse toResponse(PagoDocument doc) {
        return PagoResponse.builder()
                .transaccionId(doc.getId())
                .clienteId(doc.getClienteId())
                .montoOriginal(doc.getMontoOriginal())
                .moneda(doc.getMoneda())
                .tipoCambio(doc.getTipoCambio())
                .montoEnSoles(doc.getMontoEnSoles())
                .estado(doc.getEstado())
                .fechaCreacion(doc.getFechaCreacion())
                .build();
    }
}
