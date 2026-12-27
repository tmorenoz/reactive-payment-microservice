package com.banca.pagos.repository;

import com.banca.pagos.model.PagoDocument;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;

public interface PagoRepository extends ReactiveMongoRepository<PagoDocument, String> {
    Flux<PagoDocument> findByClienteId(String clienteId);
}
