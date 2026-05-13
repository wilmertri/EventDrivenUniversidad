package com.universidad.eventos.producer.dto;

import com.universidad.eventos.producer.model.Nota;

import java.time.LocalDateTime;

public record NotaResponse(
    Long          id,
    Long          estudianteId,
    String        estudianteNombre,
    Long          materiaId,
    String        materiaNombre,
    Integer       corte,
    Double        valor,
    LocalDateTime fechaRegistro,
    String        mensaje
) {
    public static NotaResponse fromEntity(Nota nota, String estudianteNombre, String materiaNombre) {
        return new NotaResponse(
            nota.getId(),
            nota.getEstudianteId(),
            estudianteNombre,
            nota.getMateriaId(),
            materiaNombre,
            nota.getCorte(),
            nota.getValor(),
            nota.getFechaRegistro(),
            "Nota registrada. Evento NotaRegistrada publicado al topic de Kafka."
        );
    }
}
