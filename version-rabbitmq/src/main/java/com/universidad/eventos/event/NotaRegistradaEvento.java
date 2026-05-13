package com.universidad.eventos.event;

import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;

// EVENT-DRIVEN: El evento es un POJO inmutable que viaja por el broker.
// Lleva TODA la información necesaria para que los consumidores reaccionen
// sin necesidad de llamar de vuelta al productor.
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotaRegistradaEvento implements Serializable {

    private Long          notaId;
    private Long          estudianteId;
    private String        estudianteNombre;
    private String        estudianteEmail;
    private Long          materiaId;
    private String        materiaNombre;
    private Integer       corte;
    private Double        valor;
    private LocalDateTime timestamp;
}
