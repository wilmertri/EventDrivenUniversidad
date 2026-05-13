package com.universidad.eventos.consumer;

import com.universidad.eventos.config.RabbitConfig;
import com.universidad.eventos.event.NotaRegistradaEvento;
import com.universidad.eventos.producer.repository.NotaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AlertaConsumer {

    // EVENT-DRIVEN: Consumidor completamente independiente de EmailConsumer
    // y PromedioConsumer. Tiene su propia lógica de negocio (detección de riesgo).
    private final NotaRepository notaRepository;

    @RabbitListener(queues = RabbitConfig.QUEUE_ALERTA)
    public void onNotaRegistrada(NotaRegistradaEvento evento) {
        log.info("[AlertaConsumer] Verificando riesgo académico para estudianteId={}", evento.getEstudianteId());

        try {
            Thread.sleep(3000); // ← 3 segundos de delay artificial
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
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
