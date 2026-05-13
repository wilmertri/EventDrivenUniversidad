package com.universidad.eventos.consumer;

import com.universidad.eventos.config.KafkaTopicConfig;
import com.universidad.eventos.event.NotaRegistradaEvento;
import com.universidad.eventos.producer.repository.NotaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AlertaConsumer {

    // EVENT-DRIVEN: Un tercer Consumer Group independiente.
    // Si este consumidor se cae y luego se reinicia, Kafka retoma
    // desde el offset guardado → no pierde eventos (a diferencia de RabbitMQ sin persistencia).
    private final NotaRepository notaRepository;

    @KafkaListener(topics = KafkaTopicConfig.TOPIC_NOTAS, groupId = "alerta-group")
    public void onNotaRegistrada(NotaRegistradaEvento evento) {
        log.info("[AlertaConsumer] Verificando riesgo académico para estudianteId={}", evento.getEstudianteId());

        double promedio = calcularPromedio(evento.getEstudianteId(), evento.getMateriaId());

        if (promedio < 3.0) {
            System.out.printf("%n⚠️  ALERTA ACADÉMICA%n   Estudiante : %s (ID=%d)%n   Materia    : %s%n   Promedio   : %.2f — RIESGO DE PÉRDIDA%n   Acción     : Notificar al director del programa.%n",
                evento.getEstudianteNombre(),
                evento.getEstudianteId(),
                evento.getMateriaNombre(),
                promedio);
        } else {
            System.out.printf("%n✅ Estudiante %s está en buen rendimiento. Promedio: %.2f%n",
                evento.getEstudianteNombre(), promedio);
        }
    }

    private double calcularPromedio(Long estudianteId, Long materiaId) {
        return notaRepository.findByEstudianteIdAndMateriaId(estudianteId, materiaId)
            .stream()
            .mapToDouble(n -> n.getValor())
            .average()
            .orElse(0.0);
    }
}
