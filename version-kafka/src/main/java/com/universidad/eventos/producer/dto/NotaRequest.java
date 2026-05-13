package com.universidad.eventos.producer.dto;

// EVENT-DRIVEN: Idéntico al NotaRequest de la versión RabbitMQ.
// La API del productor no cambia al cambiar de broker.
public record NotaRequest(
    Long   estudianteId,
    String estudianteNombre,
    String estudianteEmail,
    Long   materiaId,
    String materiaNombre,
    Integer corte,
    Double  valor
) {}
