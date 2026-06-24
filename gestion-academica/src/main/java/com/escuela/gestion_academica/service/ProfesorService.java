package com.escuela.gestion_academica.service;

import com.escuela.gestion_academica.manager.GestorAcademico;

import lombok.extern.slf4j.Slf4j;

import com.escuela.gestion_academica.dto.ProfesorDTO;
import com.escuela.gestion_academica.entity.Profesor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ProfesorService {
    private final GestorAcademico gestorAcademico;

    public ProfesorService(GestorAcademico gestorAcademico) {
        this.gestorAcademico = gestorAcademico;
    }

    @Transactional
    public Profesor crearProfesor(ProfesorDTO dto) {
        log.info("Creando profesor desde Service");

        Profesor profesor = new Profesor();
        profesor.setNombre(dto.getNombre());
        profesor.setEmail(dto.getEmail());
        profesor.setEspecialidad(dto.getEspecialidad());
        profesor.setDepartamento(dto.getDepartamento());

        return gestorAcademico.registrarProfesor(profesor);
    }

    public Profesor obtenerProfesor(Long id) {
        log.info("Buscando profesor ID: {}", id);

        return gestorAcademico.obtenerProfesorPorId(id)
            .orElseThrow(() -> new RuntimeException("Profesor no encontrado con ID: " + id));
    }

    public List<ProfesorDTO> listarProfesores() {
        log.info("Listando todos los profesores");

        return gestorAcademico.obtenerTodosProfesores()
            .stream()
            .map(this::convertirADTO)
            .collect(Collectors.toList());
    }

    @Transactional
    public void eliminarProfesor(Long id) {
        log.info("Eliminando profesor ID: {}", id);

        gestorAcademico.obtenerProfesorPorId(id)
            .orElseThrow(() -> new RuntimeException("Profesor no encontrado con ID: " + id));

        gestorAcademico.eliminarProfesor(id);
    }

    public long contarProfesores() {
        return gestorAcademico.contarProfesores();
    }

    private ProfesorDTO convertirADTO(Profesor profesor) {
        ProfesorDTO dto = new ProfesorDTO();
        dto.setId(profesor.getId());
        dto.setNombre(profesor.getNombre());
        dto.setEmail(profesor.getEmail());
        dto.setEspecialidad(profesor.getEspecialidad());
        dto.setDepartamento(profesor.getDepartamento());
        return dto;
    }
}
