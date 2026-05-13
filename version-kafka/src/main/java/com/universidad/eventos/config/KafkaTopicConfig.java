package com.universidad.eventos.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    public static final String TOPIC_NOTAS = "notas-eventos";

    // EVENT-DRIVEN: El topic es el canal central donde el productor publica.
    // Todos los Consumer Groups con @KafkaListener reciben TODOS los mensajes.
    // 3 particiones: permite que cada estudiante (mismo key=estudianteId)
    // siempre vaya a la misma partición → orden garantizado por estudiante.
    @Bean
    public NewTopic notasEventosTopic() {
        return TopicBuilder.name(TOPIC_NOTAS)
            .partitions(3)
            .replicas(1)
            .build();
    }
}
