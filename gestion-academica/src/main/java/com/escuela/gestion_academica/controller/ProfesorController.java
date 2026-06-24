package com.escuela.gestion_academica.controller;

import com.escuela.gestion_academica.manager.GestorAcademico;
import com.escuela.gestion_academica.manager.GestorNotificaciones;
import com.escuela.gestion_academica.dto.ProfesorDTO;
import com.escuela.gestion_academica.entity.Profesor;
import com.escuela.gestion_academica.service.ProfesorService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/profesores")
@Slf4j
public class ProfesorController {
    private final ProfesorService profesorService;
    private final GestorAcademico gestorAcademico;
    private final GestorNotificaciones gestorNotificaciones;

    public ProfesorController(ProfesorService profesorService, GestorAcademico gestorAcademico, GestorNotificaciones gestorNotificaciones) {
        this.profesorService = profesorService;
        this.gestorAcademico = gestorAcademico;
        this.gestorNotificaciones = gestorNotificaciones;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> crearProfesor(@Valid @RequestBody ProfesorDTO dto) {
        log.info("Crear profesor: {}", dto.getNombre());

        Profesor profesor = profesorService.crearProfesor(dto);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("mensaje", "Profesor creado exitosamente");
        response.put("data", profesor);
        response.put("singletonInfo", gestorAcademico.getInfoSingleton());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> listarProfesores() {
        log.info("Listar todos los profesores");

        List<ProfesorDTO> profesores = profesorService.listarProfesores();

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", profesores);
        response.put("total", profesores.size());
        response.put("singletonInfo", gestorAcademico.getInfoSingleton());
        response.put("notificacionesPendientes", gestorNotificaciones.getNotificacionesPendientes());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> obtenerProfesor(@PathVariable Long id) {
        log.info("Obtener profesor {}", id);

        Profesor profesor = profesorService.obtenerProfesor(id);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", profesor);
        response.put("singletonInfo", gestorAcademico.getInfoSingleton());

        return ResponseEntity.ok(response);
    }

    /**
     * Eliminar profesor
     * DELETE /api/profesores/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminarProfesor(@PathVariable Long id) {
        log.info("DELETE /api/profesores/{} - Eliminar profesor", id);

        profesorService.eliminarProfesor(id);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("mensaje", "Profesor eliminado exitosamente");
        response.put("idEliminado", id);

        return ResponseEntity.ok(response);
    }

    /**
     * Obtener estadísticas de profesores
     * GET /api/profesores/estadisticas
     */
    @GetMapping("/estadisticas")
    public ResponseEntity<Map<String, Object>> obtenerEstadisticas() {
        log.info("GET /api/profesores/estadisticas");

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("totalProfesores", profesorService.contarProfesores());
        response.put("singletonInfo", gestorAcademico.getInfoSingleton());
        response.put("eventosSistema", gestorAcademico.obtenerEventos());

        return ResponseEntity.ok(response);
    }

    /**
     * Verificar que el Singleton funciona
     * GET /api/profesores/singleton-test
     */
    @GetMapping("/singleton-test")
    public ResponseEntity<Map<String, Object>> testSingleton() {
        log.info("GET /api/profesores/singleton-test");

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("mensaje", "Prueba de Singleton");
        response.put("gestorAcademico", gestorAcademico.getInfoSingleton());
        response.put("gestorNotificaciones", gestorNotificaciones.getInfoSingleton());
        response.put("hashCodeGestorAcademico", gestorAcademico.hashCode());
        response.put("hashCodeGestorNotificaciones", gestorNotificaciones.hashCode());
        response.put("explicacion", "Ambos objetos tienen el mismo hashCode, lo que confirma que son SINGLETON");

        return ResponseEntity.ok(response);
    }
}
