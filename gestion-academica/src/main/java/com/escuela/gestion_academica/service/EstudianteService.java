package com.escuela.gestion_academica.service;

import com.escuela.gestion_academica.manager.GestorAcademico;
import com.escuela.gestion_academica.dto.EstudianteDTO;
import com.escuela.gestion_academica.entity.Estudiante;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class EstudianteService {
    private final GestorAcademico gestorAcademico;

    public EstudianteService(GestorAcademico gestorAcademico) {
        this.gestorAcademico = gestorAcademico;
    }

    @Transactional
    public Estudiante crearEstudiante(EstudianteDTO dto) {
        log.info("Creando estudiante desde Service");

        Estudiante estudiante = new Estudiante();
        estudiante.setNombre(dto.getNombre());
        estudiante.setEmail(dto.getEmail());
        estudiante.setMatricula(dto.getMatricula());
        estudiante.setCarrera(dto.getCarrera());
        estudiante.setSemestre(dto.getSemestre());

        return gestorAcademico.registrarEstudiante(estudiante);
    }

    public Estudiante obtenerEstudiante(Long id) {
        log.info("Buscando estudiante ID: {}", id);

        return gestorAcademico.obtenerEstudiantePorId(id)
            .orElseThrow(() -> new RuntimeException("Estudiante no encontrado con ID: " + id));
    }

    public List<EstudianteDTO> listarEstudiantes() {
        log.info("Listando todos los estudiantes");

        return gestorAcademico.obtenerTodosEstudiantes()
            .stream()
            .map(this::convertirADTO)
            .collect(Collectors.toList());
    }

    @Transactional
    public void eliminarEstudiante(Long id) {
        log.info("Eliminando estudiante ID: {}", id);

        gestorAcademico.obtenerEstudiantePorId(id)
            .orElseThrow(() -> new RuntimeException("Estudiante no encontrado con ID: " + id));

        gestorAcademico.eliminarEstudiante(id);
    }

    public EstudianteDTO buscarPorMatricula(String matricula) {
        log.info("Buscando estudiante por matrícula: {}", matricula);

        Estudiante estudiante = gestorAcademico.buscarPorMatricula(matricula)
            .orElseThrow(() -> new RuntimeException("Estudiante no encontrado con matrícula: " + matricula));

        return convertirADTO(estudiante);
    }

    private EstudianteDTO convertirADTO(Estudiante estudiante) {
        EstudianteDTO dto = new EstudianteDTO();
        dto.setId(estudiante.getId());
        dto.setNombre(estudiante.getNombre());
        dto.setEmail(estudiante.getEmail());
        dto.setMatricula(estudiante.getMatricula());
        dto.setCarrera(estudiante.getCarrera());
        dto.setSemestre(estudiante.getSemestre());
        return dto;
    }

    public long contarEstudiantes() {
        return gestorAcademico.contarEstudiantes();
    }
}
