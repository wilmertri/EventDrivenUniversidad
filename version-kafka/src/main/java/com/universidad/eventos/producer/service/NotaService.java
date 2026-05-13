package com.universidad.eventos.producer.service;

import com.universidad.eventos.config.KafkaTopicConfig;
import com.universidad.eventos.event.NotaRegistradaEvento;
import com.universidad.eventos.producer.dto.NotaRequest;
import com.universidad.eventos.producer.dto.NotaResponse;
import com.universidad.eventos.producer.model.Nota;
import com.universidad.eventos.producer.repository.NotaRepository;
import com.universidad.eventos.shared.exception.NegocioException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotaService {

    private final NotaRepository notaRepository;

    // EVENT-DRIVEN: El productor solo conoce el broker (Kafka), no a los consumidores.
    // Comparar con RabbitMQ: allá era RabbitTemplate; aquí es KafkaTemplate.
    private final KafkaTemplate<String, NotaRegistradaEvento> kafkaTemplate;

    @Transactional
    public NotaResponse registrarNota(NotaRequest request) {
        validarRangoNota(request.valor());

        // 1. Lógica de negocio: guardar la nota en la BD
        Nota nota = Nota.builder()
            .estudianteId(request.estudianteId())
            .materiaId(request.materiaId())
            .corte(request.corte())
            .valor(request.valor())
            .fechaRegistro(LocalDateTime.now())
            .build();

        nota = notaRepository.save(nota);

        // 2. EVENT-DRIVEN: construir el evento con TODA la información necesaria.
        NotaRegistradaEvento evento = NotaRegistradaEvento.builder()
            .notaId(nota.getId())
            .estudianteId(nota.getEstudianteId())
            .estudianteNombre(request.estudianteNombre())
            .estudianteEmail(request.estudianteEmail())
            .materiaId(nota.getMateriaId())
            .materiaNombre(request.materiaNombre())
            .corte(nota.getCorte())
            .valor(nota.getValor())
            .timestamp(LocalDateTime.now())
            .build();

        // 3. Publicar al Topic de Kafka.
        // Key = estudianteId: garantiza que todas las notas del mismo estudiante
        // van a la misma partición → orden garantizado por estudiante.
        kafkaTemplate.send(
            KafkaTopicConfig.TOPIC_NOTAS,
            String.valueOf(nota.getEstudianteId()),
            evento
        );

        log.info("[NotaService] Evento NotaRegistrada publicado → topic={}, key={}, materia={}, valor={}",
            KafkaTopicConfig.TOPIC_NOTAS, nota.getEstudianteId(),
            request.materiaNombre(), nota.getValor());

        return NotaResponse.fromEntity(nota, request.estudianteNombre(), request.materiaNombre());
    }

    public List<Nota> listarNotas() {
        return notaRepository.findAll();
    }

    private void validarRangoNota(Double valor) {
        if (valor == null || valor < 0.0 || valor > 5.0) {
            throw new NegocioException("La nota debe estar entre 0.0 y 5.0. Valor recibido: " + valor);
        }
    }
}
