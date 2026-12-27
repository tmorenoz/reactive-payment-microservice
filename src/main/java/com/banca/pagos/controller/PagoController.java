package com.banca.pagos.controller;

import com.banca.pagos.model.PagoRequest;
import com.banca.pagos.model.PagoResponse;
import com.banca.pagos.service.PagoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/pagos")
@RequiredArgsConstructor
public class PagoController {

    private final PagoService pagoService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<PagoResponse> crearPago(@RequestBody Mono<PagoRequest> request) {
        return pagoService.procesarPago(request);
    }

    @GetMapping
    public Flux<PagoResponse> obtenerTodos() {
        return pagoService.listarPagos();
    }
}

