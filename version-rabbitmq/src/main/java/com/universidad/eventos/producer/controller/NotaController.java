package com.universidad.eventos.producer.controller;

import com.universidad.eventos.producer.dto.NotaRequest;
import com.universidad.eventos.producer.dto.NotaResponse;
import com.universidad.eventos.producer.model.Estudiante;
import com.universidad.eventos.producer.model.Materia;
import com.universidad.eventos.producer.model.Nota;
import com.universidad.eventos.producer.repository.EstudianteRepository;
import com.universidad.eventos.producer.repository.MateriaRepository;
import com.universidad.eventos.producer.service.NotaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class NotaController {

    private final NotaService notaService;
    private final EstudianteRepository estudianteRepository;
    private final MateriaRepository materiaRepository;

    // EVENT-DRIVEN: Este endpoint es el punto de entrada.
    // Al registrar una nota, se dispara el flujo de eventos.
    @PostMapping("/notas")
    @ResponseStatus(HttpStatus.CREATED)
    public NotaResponse registrarNota(@RequestBody NotaRequest request) {
        return notaService.registrarNota(request);
    }

    @GetMapping("/notas")
    public List<Nota> listarNotas() {
        return notaService.listarNotas();
    }

    // Endpoints auxiliares para ver los datos precargados en data.sql
    @GetMapping("/estudiantes")
    public List<Estudiante> listarEstudiantes() {
        return estudianteRepository.findAll();
    }

    @GetMapping("/materias")
    public List<Materia> listarMaterias() {
        return materiaRepository.findAll();
    }
}
