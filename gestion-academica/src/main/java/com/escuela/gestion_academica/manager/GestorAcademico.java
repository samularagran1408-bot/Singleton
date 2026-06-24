package com.escuela.gestion_academica.manager;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import com.escuela.gestion_academica.entity.Estudiante;
import com.escuela.gestion_academica.entity.Profesor;
import com.escuela.gestion_academica.repository.EstudianteRepository;
import com.escuela.gestion_academica.repository.ProfesorRepository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Component
@Slf4j
public class GestorAcademico {
    
    private final Map<Long, Profesor> cacheProfesores = new ConcurrentHashMap<>();
    private final Map<Long, Estudiante> cacheEstudiantes = new ConcurrentHashMap<>();
    private final List<String> eventosSistema = Collections.synchronizedList(new ArrayList<>());
    private final AtomicLong contadorEventos = new AtomicLong(0);
    
    private final ProfesorRepository profesorRepository;
    
    private final EstudianteRepository estudianteRepository;
    
    private final GestorNotificaciones gestorNotificaciones;
    
    public GestorAcademico(
            ProfesorRepository profesorRepository,
            EstudianteRepository estudianteRepository,
            GestorNotificaciones gestorNotificaciones) {
        this.profesorRepository = profesorRepository;
        this.estudianteRepository = estudianteRepository;
        this.gestorNotificaciones = gestorNotificaciones;

        log.info("INSTANCIA SINGLETON de GestorAcademico creada - HashCode: {}", this.hashCode());
        registrarEvento("Sistema iniciado - Singleton GestorAcademico creado");
    }
    
    
    public Profesor registrarProfesor(Profesor profesor) {
        log.info("Registrando profesor: {}", profesor.getNombre());
        
        // Validar email único
        if (profesorRepository.existsByEmail(profesor.getEmail())) {
            throw new RuntimeException("Ya existe un profesor con el email: " + profesor.getEmail());
        }
        
        // Guardar en BD
        Profesor guardado = profesorRepository.save(profesor);
        
        // Actualizar caché
        cacheProfesores.put(guardado.getId(), guardado);
        
        // Registrar evento
        registrarEvento("Profesor registrado: " + guardado.getNombre());
        
        // Notificar (usando otro Singleton)
        gestorNotificaciones.enviarNotificacion(
            guardado.getEmail(),
            "Bienvenido profesor " + guardado.getNombre()
        );
        
        log.info("Profesor registrado con ID: {}", guardado.getId());
        return guardado;
    }
    
    public Optional<Profesor> obtenerProfesorPorId(Long id) {
        // Primero buscar en caché
        Profesor profesor = cacheProfesores.get(id);
        if (profesor != null) {
            log.debug("Profesor encontrado en CACHÉ: {}", profesor.getNombre());
            return Optional.of(profesor);
        }
        
        // Si no está en caché, buscar en BD
        Optional<Profesor> profesorOpt = profesorRepository.findById(id);
        profesorOpt.ifPresent(p -> {
            cacheProfesores.put(p.getId(), p);
            log.debug("Profesor cargado desde BD a caché: {}", p.getNombre());
        });
        
        return profesorOpt;
    }
    
    public List<Profesor> obtenerTodosProfesores() {
        // Si la caché está vacía, cargar desde BD
        if (cacheProfesores.isEmpty()) {
            log.info("Cargando profesores desde BD a caché");
            List<Profesor> profesores = profesorRepository.findAll();
            profesores.forEach(p -> cacheProfesores.put(p.getId(), p));
        }
        
        return new ArrayList<>(cacheProfesores.values());
    }
    
    public void eliminarProfesor(Long id) {
        profesorRepository.deleteById(id);
        cacheProfesores.remove(id);
        registrarEvento("Profesor eliminado: ID " + id);
        log.info("Profesor eliminado: {}", id);
    }
    
    public long contarProfesores() {
        return profesorRepository.count();
    }
    
    public Estudiante registrarEstudiante(Estudiante estudiante) {
        log.info("Registrando estudiante: {}", estudiante.getNombre());
        
        // Validar matrícula única
        if (estudianteRepository.existsByMatricula(estudiante.getMatricula())) {
            throw new RuntimeException("Ya existe un estudiante con la matrícula: " + estudiante.getMatricula());
        }
        
        // Validar email único
        if (estudianteRepository.existsByEmail(estudiante.getEmail())) {
            throw new RuntimeException("Ya existe un estudiante con el email: " + estudiante.getEmail());
        }
        
        // Guardar en BD
        Estudiante guardado = estudianteRepository.save(estudiante);
        
        // Actualizar caché
        cacheEstudiantes.put(guardado.getId(), guardado);
        
        // Registrar evento
        registrarEvento("Estudiante registrado: " + guardado.getNombre() + " (Matrícula: " + guardado.getMatricula() + ")");
        
        // Notificar
        gestorNotificaciones.enviarNotificacion(
            guardado.getEmail(),
            "Bienvenido estudiante " + guardado.getNombre() + ". Tu matrícula es: " + guardado.getMatricula()
        );
        
        log.info("Estudiante registrado con ID: {}, Matrícula: {}", guardado.getId(), guardado.getMatricula());
        return guardado;
    }
    
    public Optional<Estudiante> obtenerEstudiantePorId(Long id) {
        // Buscar en caché primero
        Estudiante estudiante = cacheEstudiantes.get(id);
        if (estudiante != null) {
            log.debug("Estudiante encontrado en CACHÉ: {}", estudiante.getNombre());
            return Optional.of(estudiante);
        }
        
        // Buscar en BD
        Optional<Estudiante> estudianteOpt = estudianteRepository.findById(id);
        estudianteOpt.ifPresent(e -> {
            cacheEstudiantes.put(e.getId(), e);
            log.debug("Estudiante cargado desde BD a caché: {}", e.getNombre());
        });
        
        return estudianteOpt;
    }
    
    public List<Estudiante> obtenerTodosEstudiantes() {
        if (cacheEstudiantes.isEmpty()) {
            log.info("Cargando estudiantes desde BD a caché");
            List<Estudiante> estudiantes = estudianteRepository.findAll();
            estudiantes.forEach(e -> cacheEstudiantes.put(e.getId(), e));
        }
        
        return new ArrayList<>(cacheEstudiantes.values());
    }
    
    public void eliminarEstudiante(Long id) {
        estudianteRepository.deleteById(id);
        cacheEstudiantes.remove(id);
        registrarEvento("Estudiante eliminado: ID " + id);
        log.info("Estudiante eliminado: {}", id);
    }
    
    public long contarEstudiantes() {
        return estudianteRepository.count();
    }
    
    public Optional<Estudiante> buscarPorMatricula(String matricula) {
        return estudianteRepository.findByMatricula(matricula);
    }
    
    public Map<String, Object> obtenerEstadisticas() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalProfesores", contarProfesores());
        stats.put("totalEstudiantes", contarEstudiantes());
        stats.put("profesoresEnCache", cacheProfesores.size());
        stats.put("estudiantesEnCache", cacheEstudiantes.size());
        stats.put("totalEventos", eventosSistema.size());
        stats.put("ultimoEvento", eventosSistema.isEmpty() ? null : eventosSistema.get(eventosSistema.size() - 1));
        stats.put("hashCodeSingleton", this.hashCode());
        return stats;
    }
    
    public List<String> obtenerEventos() {
        return new ArrayList<>(eventosSistema);
    }
    
    private void registrarEvento(String mensaje) {
        String evento = String.format("[%d] %s - %s", 
            contadorEventos.incrementAndGet(), 
            new Date(), 
            mensaje
        );
        eventosSistema.add(evento);
        log.info("Evento registrado: {}", mensaje);
    }
    
    public String getInfoSingleton() {
        return String.format(
            "GestorAcademico es SINGLETON (HashCode: %d, Instancia única en toda la aplicación)",
            this.hashCode()
        );
    }
}
