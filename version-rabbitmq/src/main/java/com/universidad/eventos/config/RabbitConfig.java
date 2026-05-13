package com.universidad.eventos.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    // ─── Nombres de Exchange y Queues ──────────────────────────────────────────

    public static final String EXCHANGE    = "notas.exchange";
    public static final String ROUTING_KEY = "nota.registrada";

    public static final String QUEUE_EMAIL    = "notas.email.queue";
    public static final String QUEUE_PROMEDIO = "notas.promedio.queue";
    public static final String QUEUE_ALERTA   = "notas.alerta.queue";

    // ─── Exchange ──────────────────────────────────────────────────────────────

    // EVENT-DRIVEN: El TopicExchange recibe eventos del productor y los enruta
    // a las colas según la routing key. El productor solo conoce el exchange y
    // la routing key; no sabe cuántas colas están escuchando.
    @Bean
    public TopicExchange notasExchange() {
        return new TopicExchange(EXCHANGE);
    }

    // ─── Queues (durables: sobreviven reinicios de RabbitMQ) ──────────────────

    @Bean
    public Queue emailQueue() {
        return new Queue(QUEUE_EMAIL, true);
    }

    @Bean
    public Queue promedioQueue() {
        return new Queue(QUEUE_PROMEDIO, true);
    }

    @Bean
    public Queue alertaQueue() {
        return new Queue(QUEUE_ALERTA, true);
    }

    // ─── Bindings: conectan Exchange → Queues ─────────────────────────────────

    // EVENT-DRIVEN: Agregar un 4to consumidor = agregar 1 queue + 1 binding aquí.
    // El productor no se modifica.

    @Bean
    public Binding emailBinding(Queue emailQueue, TopicExchange notasExchange) {
        return BindingBuilder.bind(emailQueue).to(notasExchange).with(ROUTING_KEY);
    }

    @Bean
    public Binding promedioBinding(Queue promedioQueue, TopicExchange notasExchange) {
        return BindingBuilder.bind(promedioQueue).to(notasExchange).with(ROUTING_KEY);
    }

    @Bean
    public Binding alertaBinding(Queue alertaQueue, TopicExchange notasExchange) {
        return BindingBuilder.bind(alertaQueue).to(notasExchange).with(ROUTING_KEY);
    }

    // ─── Serialización JSON ────────────────────────────────────────────────────

    @Bean
    public MessageConverter messageConverter() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return new Jackson2JsonMessageConverter(mapper);
    }

    // EVENT-DRIVEN: El RabbitTemplate usa el converter JSON para serializar
    // el evento POJO antes de enviarlo al exchange.
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                         MessageConverter messageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter);
        return template;
    }
}
