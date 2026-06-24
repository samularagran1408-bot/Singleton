package com.escuela.gestion_academica.controller;

import com.escuela.gestion_academica.manager.GestorAcademico;
import com.escuela.gestion_academica.manager.GestorNotificaciones;
import com.escuela.gestion_academica.dto.EstudianteDTO;
import com.escuela.gestion_academica.entity.Estudiante;
import com.escuela.gestion_academica.service.EstudianteService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/estudiantes")
@Slf4j
public class EstudianteController {
    private final EstudianteService estudianteService;
    private final GestorAcademico gestorAcademico;
    private final GestorNotificaciones gestorNotificaciones;

    public EstudianteController(EstudianteService estudianteService, GestorAcademico gestorAcademico, GestorNotificaciones gestorNotificaciones) {
        this.estudianteService = estudianteService;
        this.gestorAcademico = gestorAcademico;
        this.gestorNotificaciones = gestorNotificaciones;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> crearEstudiante(@Valid @RequestBody EstudianteDTO dto) {
        log.info("Crear estudiante: {}", dto.getNombre());

        Estudiante estudiante = estudianteService.crearEstudiante(dto);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("mensaje", "Estudiante creado exitosamente");
        response.put("data", estudiante);
        response.put("singletonInfo", gestorAcademico.getInfoSingleton());
        response.put("notificacionesEnviadas", gestorNotificaciones.getTotalNotificacionesEnviadas());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> listarEstudiantes() {
        log.info("📥 GET /api/estudiantes - Listar todos los estudiantes");

        List<EstudianteDTO> estudiantes = estudianteService.listarEstudiantes();

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", estudiantes);
        response.put("total", estudiantes.size());
        response.put("singletonInfo", gestorAcademico.getInfoSingleton());
        response.put("notificacionesPendientes", gestorNotificaciones.getNotificacionesPendientes());

        return ResponseEntity.ok(response);
    }

    /**
     * Obtener estudiante por ID
     * GET /api/estudiantes/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> obtenerEstudiante(@PathVariable Long id) {
        log.info("📥 GET /api/estudiantes/{} - Obtener estudiante", id);

        Estudiante estudiante = estudianteService.obtenerEstudiante(id);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", estudiante);
        response.put("singletonInfo", gestorAcademico.getInfoSingleton());

        return ResponseEntity.ok(response);
    }

    /**
     * Buscar estudiante por matrícula
     * GET /api/estudiantes/matricula/{matricula}
     */
    @GetMapping("/matricula/{matricula}")
    public ResponseEntity<Map<String, Object>> buscarPorMatricula(@PathVariable String matricula) {
        log.info("📥 GET /api/estudiantes/matricula/{} - Buscar por matrícula", matricula);

        EstudianteDTO estudiante = estudianteService.buscarPorMatricula(matricula);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", estudiante);
        response.put("singletonInfo", gestorAcademico.getInfoSingleton());

        return ResponseEntity.ok(response);
    }

    /**
     * Eliminar estudiante
     * DELETE /api/estudiantes/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminarEstudiante(@PathVariable Long id) {
        log.info("📥 DELETE /api/estudiantes/{} - Eliminar estudiante", id);

        estudianteService.eliminarEstudiante(id);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("mensaje", "Estudiante eliminado exitosamente");
        response.put("idEliminado", id);

        return ResponseEntity.ok(response);
    }

    /**
     * Obtener estadísticas de estudiantes
     * GET /api/estudiantes/estadisticas
     */
    @GetMapping("/estadisticas")
    public ResponseEntity<Map<String, Object>> obtenerEstadisticas() {
        log.info("📥 GET /api/estudiantes/estadisticas");

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("totalEstudiantes", estudianteService.contarEstudiantes());
        response.put("singletonInfo", gestorAcademico.getInfoSingleton());
        response.put("notificacionesHistorial", gestorNotificaciones.obtenerHistorial());

        return ResponseEntity.ok(response);
    }
}
