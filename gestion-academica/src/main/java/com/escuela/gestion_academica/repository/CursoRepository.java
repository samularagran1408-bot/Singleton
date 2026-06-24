package com.escuela.gestion_academica.repository;

import com.escuela.gestion_academica.entity.Curso;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CursoRepository extends JpaRepository<Curso, Long> {
    
    List<Curso> findByProfesorId(Long profesorId);
    
    List<Curso> findByNombreContainingIgnoreCase(String nombre);
    
    boolean existsByNombre(String nombre);
}