package com.universidad.eventos.consumer;

import com.universidad.eventos.config.RabbitConfig;
import com.universidad.eventos.event.NotaRegistradaEvento;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class EmailConsumer {

    // EVENT-DRIVEN: Este consumidor no sabe quién publicó el evento,
    // ni qué otros consumidores también están recibiendo el mismo mensaje.
    @RabbitListener(queues = RabbitConfig.QUEUE_EMAIL)
    public void onNotaRegistrada(NotaRegistradaEvento evento) {
        log.info("[EmailConsumer] Procesando evento para estudiante={}", evento.getEstudianteNombre());

        try {
            Thread.sleep(3000); // ← 3 segundos de delay artificial
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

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
