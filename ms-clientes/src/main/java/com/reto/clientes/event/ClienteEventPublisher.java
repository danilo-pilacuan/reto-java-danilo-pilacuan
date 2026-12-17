package com.reto.clientes.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class ClienteEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(ClienteEventPublisher.class);
    public static final String TOPIC = "clientes-eventos";

    private final KafkaTemplate<String, ClienteEvent> kafkaTemplate;

    public ClienteEventPublisher(KafkaTemplate<String, ClienteEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publicar(ClienteEvent event) {
        kafkaTemplate.send(TOPIC, String.valueOf(event.clienteId()), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Fallo publicando evento {} para cliente {}",
                                event.tipo(), event.clienteId(), ex);
                    } else {
                        log.debug("Evento {} publicado para cliente {} en particion {}",
                                event.tipo(), event.clienteId(),
                                result.getRecordMetadata().partition());
                    }
                });
    }
}
