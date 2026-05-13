package com.universidad.eventos.event;

import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;

// EVENT-DRIVEN: Este evento es IDÉNTICO al del proyecto RabbitMQ.
// La lógica de negocio no cambia al cambiar de broker; solo cambia
// la infraestructura de publicación y suscripción.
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
