package com.reto.cuentas.event;

import com.reto.cuentas.entity.ClienteProyeccion;
import com.reto.cuentas.repository.ClienteProyeccionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ClienteEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(ClienteEventConsumer.class);

    private final ClienteProyeccionRepository proyeccionRepository;

    public ClienteEventConsumer(ClienteProyeccionRepository proyeccionRepository) {
        this.proyeccionRepository = proyeccionRepository;
    }

    @KafkaListener(topics = "clientes-eventos", groupId = "ms-cuentas")
    @Transactional
    public void consumir(ClienteEvent event) {
        try {
            switch (event.tipo()) {
                case "CLIENTE_CREADO", "CLIENTE_ACTUALIZADO" -> proyeccionRepository.save(
                        ClienteProyeccion.builder()
                                .clienteId(event.clienteId())
                                .nombre(event.nombre())
                                .identificacion(event.identificacion())
                                .estado(event.estado())
                                .build());
                case "CLIENTE_ELIMINADO" -> proyeccionRepository.deleteById(event.clienteId());
                default -> log.warn("Tipo de evento desconocido: {}", event.tipo());
            }
            log.info("Evento {} procesado para cliente {}", event.tipo(), event.clienteId());
        } catch (Exception ex) {
            log.error("Error procesando evento {} para cliente {}", event.tipo(), event.clienteId(), ex);
            throw ex;
        }
    }
}
