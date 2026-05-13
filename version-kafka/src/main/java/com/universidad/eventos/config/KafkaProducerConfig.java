package com.universidad.eventos.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.universidad.eventos.event.NotaRegistradaEvento;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaProducerConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    // EVENT-DRIVEN: El ProducerFactory configura cómo se serializa el evento.
    // Key = String (estudianteId para particionamiento)
    // Value = NotaRegistradaEvento → serializado a JSON
    @Bean
    public ProducerFactory<String, NotaRegistradaEvento> producerFactory() {
        Map<String, Object> props = new HashMap<>();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);

        // Jackson personalizado con soporte para LocalDateTime (java.time)
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        JsonSerializer<NotaRegistradaEvento> valueSerializer = new JsonSerializer<>(mapper);
        // Agrega tipo Java en el header para facilitar la deserialización
        valueSerializer.setAddTypeInfo(true);

        return new DefaultKafkaProducerFactory<>(props, new StringSerializer(), valueSerializer);
    }

    // EVENT-DRIVEN: KafkaTemplate es la abstracción del productor.
    // Es el equivalente al RabbitTemplate en el proyecto de RabbitMQ.
    @Bean
    public KafkaTemplate<String, NotaRegistradaEvento> kafkaTemplate() {
        return new KafkaTemplate<>(producerFactory());
    }
}
