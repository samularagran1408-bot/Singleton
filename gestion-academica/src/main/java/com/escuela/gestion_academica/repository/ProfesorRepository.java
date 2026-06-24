package com.escuela.gestion_academica.repository;

import com.escuela.gestion_academica.entity.Profesor;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ProfesorRepository extends JpaRepository<Profesor, Long> {
    
    Optional<Profesor> findByEmail(String email);
    
    List<Profesor> findByEspecialidad(String especialidad);
    
    List<Profesor> findByDepartamento(String departamento);
    
    boolean existsByEmail(String email);
}