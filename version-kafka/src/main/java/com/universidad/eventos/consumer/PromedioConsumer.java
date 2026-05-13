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
public class PromedioConsumer {

    // EVENT-DRIVEN: groupId diferente al de EmailConsumer.
    // Kafka mantiene el offset de este grupo de forma independiente.
    private final NotaRepository notaRepository;

    @KafkaListener(topics = KafkaTopicConfig.TOPIC_NOTAS, groupId = "promedio-group")
    public void onNotaRegistrada(NotaRegistradaEvento evento) {
        log.info("[PromedioConsumer] Recalculando promedio para estudianteId={}", evento.getEstudianteId());

        double promedio = calcularPromedio(evento.getEstudianteId(), evento.getMateriaId());
        String estado = promedio >= 3.0 ? "APROBADO" : "EN RIESGO";

        System.out.printf("%n📊 Promedio actualizado%n   Estudiante : %s (ID=%d)%n   Materia    : %s%n   Promedio   : %.2f → %s%n",
            evento.getEstudianteNombre(),
            evento.getEstudianteId(),
            evento.getMateriaNombre(),
            promedio,
            estado);
    }

    private double calcularPromedio(Long estudianteId, Long materiaId) {
        return notaRepository.findByEstudianteIdAndMateriaId(estudianteId, materiaId)
            .stream()
            .mapToDouble(n -> n.getValor())
            .average()
            .orElse(0.0);
    }
}
