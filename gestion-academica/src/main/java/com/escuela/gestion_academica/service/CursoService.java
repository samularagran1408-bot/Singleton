package com.escuela.gestion_academica.service;

import com.escuela.gestion_academica.manager.GestorAcademico;
import com.escuela.gestion_academica.dto.CursoDTO;
import com.escuela.gestion_academica.entity.Curso;
import com.escuela.gestion_academica.entity.Profesor;
import com.escuela.gestion_academica.repository.CursoRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class CursoService {
    private final CursoRepository cursoRepository;
    private final GestorAcademico gestorAcademico;

    public CursoService(CursoRepository cursoRepository, GestorAcademico gestorAcademico) {
        this.cursoRepository = cursoRepository;
        this.gestorAcademico = gestorAcademico;
    }

    @Transactional
    public Curso crearCurso(CursoDTO dto) {
        log.info("Creando curso: {}", dto.getNombre());

        Curso curso = new Curso();
        curso.setNombre(dto.getNombre());
        curso.setDescripcion(dto.getDescripcion());
        curso.setCreditos(dto.getCreditos());

        if (dto.getProfesorId() != null) {
            Profesor profesor = gestorAcademico.obtenerProfesorPorId(dto.getProfesorId())
                .orElseThrow(() -> new RuntimeException("Profesor no encontrado con ID: " + dto.getProfesorId()));
            curso.setProfesor(profesor);
        }

        Curso guardado = cursoRepository.save(curso);
        log.info("Curso creado con ID: {}", guardado.getId());

        gestorAcademico.getInfoSingleton();

        return guardado;
    }

    public List<CursoDTO> listarCursos() {
        log.info("Listando todos los cursos");

        return cursoRepository.findAll()
            .stream()
            .map(this::convertirADTO)
            .collect(Collectors.toList());
    }

    public Curso obtenerCurso(Long id) {
        return cursoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Curso no encontrado con ID: " + id));
    }

    private CursoDTO convertirADTO(Curso curso) {
        CursoDTO dto = new CursoDTO();
        dto.setId(curso.getId());
        dto.setNombre(curso.getNombre());
        dto.setDescripcion(curso.getDescripcion());
        dto.setCreditos(curso.getCreditos());
        if (curso.getProfesor() != null) {
            dto.setProfesorId(curso.getProfesor().getId());
        }
        return dto;
    }
}
