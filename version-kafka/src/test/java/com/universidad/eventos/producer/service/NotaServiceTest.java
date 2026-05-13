package com.universidad.eventos.producer.service;

import com.universidad.eventos.event.NotaRegistradaEvento;
import com.universidad.eventos.producer.dto.NotaRequest;
import com.universidad.eventos.producer.dto.NotaResponse;
import com.universidad.eventos.producer.model.Nota;
import com.universidad.eventos.producer.repository.NotaRepository;
import com.universidad.eventos.shared.exception.NegocioException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotaServiceTest {

    @Mock
    private NotaRepository notaRepository;

    @Mock
    private KafkaTemplate<String, NotaRegistradaEvento> kafkaTemplate;

    @InjectMocks
    private NotaService notaService;

    @Test
    void registrarNota_guardaEnBdYPublicaEventoAlTopic() {
        // Given
        NotaRequest request = new NotaRequest(
            1L, "Juan Pérez", "juan@test.com",
            1L, "Programación", 1, 4.5
        );

        Nota notaGuardada = Nota.builder()
            .id(10L).estudianteId(1L).materiaId(1L)
            .corte(1).valor(4.5).fechaRegistro(LocalDateTime.now())
            .build();

        when(notaRepository.save(any(Nota.class))).thenReturn(notaGuardada);

        // When
        NotaResponse response = notaService.registrarNota(request);

        // Then — se guardó en BD
        verify(notaRepository).save(any(Nota.class));

        // Then — se publicó el evento al topic correcto con la key = estudianteId
        ArgumentCaptor<NotaRegistradaEvento> eventoCaptor =
            ArgumentCaptor.forClass(NotaRegistradaEvento.class);

        verify(kafkaTemplate).send(
            eq("notas-eventos"),
            eq("1"),                    // key = estudianteId como String
            eventoCaptor.capture()
        );

        NotaRegistradaEvento eventoPublicado = eventoCaptor.getValue();
        assertEquals(1L, eventoPublicado.getEstudianteId());
        assertEquals("Juan Pérez", eventoPublicado.getEstudianteNombre());
        assertEquals("juan@test.com", eventoPublicado.getEstudianteEmail());
        assertEquals(4.5, eventoPublicado.getValor());
        assertNotNull(eventoPublicado.getTimestamp());

        // Then — la respuesta es correcta
        assertNotNull(response);
        assertEquals(4.5, response.valor());
        assertEquals("Juan Pérez", response.estudianteNombre());
    }

    @Test
    void registrarNota_lanzaExcepcionSiValorFueraDeRango() {
        NotaRequest requestInvalida = new NotaRequest(
            1L, "Juan", "juan@test.com", 1L, "Prog", 1, 6.0
        );

        assertThrows(NegocioException.class,
            () -> notaService.registrarNota(requestInvalida));

        verifyNoInteractions(kafkaTemplate);
    }

    @Test
    void registrarNota_lanzaExcepcionSiValorNegativo() {
        NotaRequest requestInvalida = new NotaRequest(
            1L, "Juan", "juan@test.com", 1L, "Prog", 1, -0.5
        );

        assertThrows(NegocioException.class,
            () -> notaService.registrarNota(requestInvalida));

        verifyNoInteractions(kafkaTemplate);
    }
}
