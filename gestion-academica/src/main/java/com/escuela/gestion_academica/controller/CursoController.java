package com.escuela.gestion_academica.controller;

import com.escuela.gestion_academica.dto.CursoDTO;
import com.escuela.gestion_academica.entity.Curso;
import com.escuela.gestion_academica.manager.GestorAcademico;
import com.escuela.gestion_academica.manager.GestorNotificaciones;
import com.escuela.gestion_academica.service.CursoService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cursos")
@Slf4j
public class CursoController {

    @Autowired
    private CursoService cursoService;

    @Autowired
    private GestorAcademico gestorAcademico;

    @Autowired
    private GestorNotificaciones gestorNotificaciones;

    /**
     * Crear un nuevo curso
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> crearCurso(@Valid @RequestBody CursoDTO dto) {
        log.info("POST /api/cursos - Crear curso: {}", dto.getNombre());
        
        Curso curso = cursoService.crearCurso(dto);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("mensaje", "Curso creado exitosamente");
        response.put("data", curso);
        response.put("singletonInfo", gestorAcademico.getInfoSingleton());
        
        // Enviar notificación usando el Singleton de notificaciones
        gestorNotificaciones.enviarNotificacion(
            "admin@escuela.edu",
            "Nuevo curso creado: " + curso.getNombre() + " (Créditos: " + curso.getCreditos() + ")"
        );
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Obtener todos los cursos
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> listarCursos() {
        log.info("GET /api/cursos - Listar todos los cursos");
        
        List<CursoDTO> cursos = cursoService.listarCursos();
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", cursos);
        response.put("total", cursos.size());
        response.put("singletonInfo", gestorAcademico.getInfoSingleton());
        response.put("notificacionesPendientes", gestorNotificaciones.getNotificacionesPendientes());
        
        return ResponseEntity.ok(response);
    }

    /**
     * Obtener curso por ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> obtenerCurso(@PathVariable Long id) {
        log.info("GET /api/cursos/{} - Obtener curso", id);
        
        Curso curso = cursoService.obtenerCurso(id);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", curso);
        response.put("singletonInfo", gestorAcademico.getInfoSingleton());
        
        return ResponseEntity.ok(response);
    }

    /**
     * Obtener cursos por profesor
     */
    @GetMapping("/profesor/{profesorId}")
    public ResponseEntity<Map<String, Object>> listarCursosPorProfesor(@PathVariable Long profesorId) {
        log.info("GET /api/cursos/profesor/{} - Listar cursos por profesor", profesorId);
        
        List<CursoDTO> cursos = cursoService.listarCursosPorProfesor(profesorId);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", cursos);
        response.put("total", cursos.size());
        response.put("profesorId", profesorId);
        response.put("singletonInfo", gestorAcademico.getInfoSingleton());
        
        return ResponseEntity.ok(response);
    }

    /**
     * Actualizar curso
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizarCurso(
            @PathVariable Long id,
            @Valid @RequestBody CursoDTO dto) {
        log.info("PUT /api/cursos/{} - Actualizar curso", id);
        
        Curso curso = cursoService.actualizarCurso(id, dto);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("mensaje", "Curso actualizado exitosamente");
        response.put("data", curso);
        response.put("singletonInfo", gestorAcademico.getInfoSingleton());
        
        // Notificar actualización
        gestorNotificaciones.enviarNotificacion(
            "admin@escuela.edu",
            "Curso actualizado: " + curso.getNombre()
        );
        
        return ResponseEntity.ok(response);
    }

    /**
     * Eliminar curso
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminarCurso(@PathVariable Long id) {
        log.info("DELETE /api/cursos/{} - Eliminar curso", id);
        
        cursoService.eliminarCurso(id);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("mensaje", "Curso eliminado exitosamente");
        response.put("idEliminado", id);
        response.put("singletonInfo", gestorAcademico.getInfoSingleton());
        
        return ResponseEntity.ok(response);
    }

    /**
     * Obtener estadísticas de cursos
     */
    @GetMapping("/estadisticas")
    public ResponseEntity<Map<String, Object>> obtenerEstadisticas() {
        log.info("GET /api/cursos/estadisticas");
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("totalCursos", cursoService.contarCursos());
        response.put("promedioCreditos", cursoService.calcularPromedioCreditos());
        response.put("cursosPorProfesor", cursoService.contarCursosPorProfesor());
        response.put("singletonInfo", gestorAcademico.getInfoSingleton());
        response.put("notificacionesHistorial", gestorNotificaciones.obtenerHistorial());
        
        return ResponseEntity.ok(response);
    }

    /**
     * Buscar cursos por nombre
     */
    @GetMapping("/buscar")
    public ResponseEntity<Map<String, Object>> buscarCursos(@RequestParam String nombre) {
        log.info("GET /api/cursos/buscar?nombre={}", nombre);
        
        List<CursoDTO> cursos = cursoService.buscarPorNombre(nombre);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", cursos);
        response.put("total", cursos.size());
        response.put("criterioBusqueda", nombre);
        response.put("singletonInfo", gestorAcademico.getInfoSingleton());
        
        return ResponseEntity.ok(response);
    }

    /**
     * Asignar profesor a un curso
     * PUT /api/cursos/{id}/asignar-profesor/{profesorId}
     */
    @PutMapping("/{id}/asignar-profesor/{profesorId}")
    public ResponseEntity<Map<String, Object>> asignarProfesor(
            @PathVariable Long id,
            @PathVariable Long profesorId) {
        log.info("PUT /api/cursos/{}/asignar-profesor/{}", id, profesorId);
        
        Curso curso = cursoService.asignarProfesor(id, profesorId);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("mensaje", "Profesor asignado al curso exitosamente");
        response.put("data", curso);
        response.put("singletonInfo", gestorAcademico.getInfoSingleton());
        
        // Notificar al profesor
        if (curso.getProfesor() != null) {
            gestorNotificaciones.enviarNotificacion(
                curso.getProfesor().getEmail(),
                "Has sido asignado al curso: " + curso.getNombre()
            );
        }
        
        return ResponseEntity.ok(response);
    }

    /**
     * Verificar Singleton en Cursos
     * GET /api/cursos/singleton-test
     */
    @GetMapping("/singleton-test")
    public ResponseEntity<Map<String, Object>> testSingleton() {
        log.info("GET /api/cursos/singleton-test");
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("mensaje", "Prueba de Singleton desde Cursos");
        response.put("gestorAcademico", gestorAcademico.getInfoSingleton());
        response.put("gestorNotificaciones", gestorNotificaciones.getInfoSingleton());
        response.put("hashCodeGestorAcademico", gestorAcademico.hashCode());
        response.put("hashCodeGestorNotificaciones", gestorNotificaciones.hashCode());
        response.put("explicacion", "Ambos objetos son SINGLETON - misma instancia en toda la aplicación");
        response.put("totalCursos", cursoService.contarCursos());
        
        return ResponseEntity.ok(response);
    }
}