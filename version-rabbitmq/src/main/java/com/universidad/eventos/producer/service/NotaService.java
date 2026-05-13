package com.universidad.eventos.producer.service;

import com.universidad.eventos.config.RabbitConfig;
import com.universidad.eventos.event.NotaRegistradaEvento;
import com.universidad.eventos.producer.dto.NotaRequest;
import com.universidad.eventos.producer.dto.NotaResponse;
import com.universidad.eventos.producer.model.Nota;
import com.universidad.eventos.producer.repository.NotaRepository;
import com.universidad.eventos.shared.exception.NegocioException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotaService {

    private final NotaRepository notaRepository;

    // EVENT-DRIVEN: El productor solo conoce el broker, no a los consumidores.
    private final RabbitTemplate rabbitTemplate;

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
        // Los consumidores recibirán este objeto y no necesitarán llamar de vuelta.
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

        // 3. Publicar al Exchange → se enruta a las 3 queues automáticamente.
        // El productor NO sabe quién recibirá este evento.
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.ROUTING_KEY, evento);

        log.info("[NotaService] Evento NotaRegistrada publicado → estudianteId={}, materia={}, valor={}",
            nota.getEstudianteId(), request.materiaNombre(), nota.getValor());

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
