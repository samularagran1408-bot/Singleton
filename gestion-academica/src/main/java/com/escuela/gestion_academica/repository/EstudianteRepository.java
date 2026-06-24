package com.escuela.gestion_academica.repository;

import com.escuela.gestion_academica.entity.Estudiante;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EstudianteRepository extends JpaRepository<Estudiante, Long> {
    Optional<Estudiante> findByMatricula(String matricula);
    
    Optional<Estudiante> findByEmail(String email);
    
    List<Estudiante> findByCarrera(String carrera);
    
    List<Estudiante> findBySemestre(Integer semestre);
    
    boolean existsByMatricula(String matricula);
    
    boolean existsByEmail(String email);
}
