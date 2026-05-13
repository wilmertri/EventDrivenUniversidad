package com.universidad.eventos.producer.repository;

import com.universidad.eventos.producer.model.Materia;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MateriaRepository extends JpaRepository<Materia, Long> {
}
