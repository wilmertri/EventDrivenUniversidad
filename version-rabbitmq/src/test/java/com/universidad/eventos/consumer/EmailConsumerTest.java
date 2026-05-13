package com.universidad.eventos.consumer;

import com.universidad.eventos.event.NotaRegistradaEvento;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@ExtendWith(MockitoExtension.class)
class EmailConsumerTest {

    @InjectMocks
    private EmailConsumer emailConsumer;

    @Test
    void onNotaRegistrada_procesaEventoSinExcepcion() {
        NotaRegistradaEvento evento = NotaRegistradaEvento.builder()
            .notaId(1L)
            .estudianteId(1L)
            .estudianteNombre("Juan Pérez")
            .estudianteEmail("juan@test.com")
            .materiaId(1L)
            .materiaNombre("Programación Orientada a Objetos")
            .corte(1)
            .valor(4.5)
            .timestamp(LocalDateTime.now())
            .build();

        // EVENT-DRIVEN: el consumidor recibe el evento y lo procesa independientemente
        assertDoesNotThrow(() -> emailConsumer.onNotaRegistrada(evento));
    }

    @Test
    void onNotaRegistrada_procesaNotaBaja() {
        NotaRegistradaEvento evento = NotaRegistradaEvento.builder()
            .notaId(2L)
            .estudianteId(2L)
            .estudianteNombre("María López")
            .estudianteEmail("maria@test.com")
            .materiaId(2L)
            .materiaNombre("Arquitectura de Software")
            .corte(2)
            .valor(2.0)
            .timestamp(LocalDateTime.now())
            .build();

        assertDoesNotThrow(() -> emailConsumer.onNotaRegistrada(evento));
    }
}
