package com.universidad.eventos.consumer;

import com.universidad.eventos.config.KafkaTopicConfig;
import com.universidad.eventos.event.NotaRegistradaEvento;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class EmailConsumer {

    // EVENT-DRIVEN: groupId "email-group" → este consumidor recibe TODOS los
    // mensajes del topic, independiente de los otros Consumer Groups.
    // Comparar con RabbitMQ: allá era @RabbitListener(queues = "notas.email.queue").
    @KafkaListener(topics = KafkaTopicConfig.TOPIC_NOTAS, groupId = "email-group")
    public void onNotaRegistrada(NotaRegistradaEvento evento) {
        log.info("[EmailConsumer] Procesando evento para estudiante={}", evento.getEstudianteNombre());

        // Simular envío de email (en producción: JavaMailSender, SendGrid, etc.)
        System.out.printf("%n📧 Email enviado a %s <%s>%n   Asunto: Nueva nota registrada%n   Mensaje: Estimado/a %s, se ha registrado una nota de %.1f " +
            "en %s (Corte %d).%n",
            evento.getEstudianteNombre(),
            evento.getEstudianteEmail(),
            evento.getEstudianteNombre(),
            evento.getValor(),
            evento.getMateriaNombre(),
            evento.getCorte());
    }
}
