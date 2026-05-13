package com.universidad.eventos.producer.dto;

// EVENT-DRIVEN: El request contiene los datos del estudiante y la materia
// para que el evento pueda llevar toda la información necesaria sin que
// los consumidores tengan que hacer consultas adicionales.
public record NotaRequest(
    Long   estudianteId,
    String estudianteNombre,
    String estudianteEmail,
    Long   materiaId,
    String materiaNombre,
    Integer corte,
    Double  valor
) {}
