package com.universidad.eventos.producer.repository;

import com.universidad.eventos.producer.model.Estudiante;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EstudianteRepository extends JpaRepository<Estudiante, Long> {
}
