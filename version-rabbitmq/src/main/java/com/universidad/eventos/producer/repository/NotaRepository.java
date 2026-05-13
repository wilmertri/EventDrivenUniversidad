package com.universidad.eventos.producer.repository;

import com.universidad.eventos.producer.model.Nota;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotaRepository extends JpaRepository<Nota, Long> {

    List<Nota> findByEstudianteIdAndMateriaId(Long estudianteId, Long materiaId);

    List<Nota> findByEstudianteId(Long estudianteId);
}
