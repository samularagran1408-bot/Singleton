package com.escuela.gestion_academica.manager;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@Slf4j
public class GestorNotificaciones {
    
    private final ConcurrentLinkedQueue<NotificacionPendiente> colaNotificaciones = new ConcurrentLinkedQueue<>();
    private final List<String> historialNotificaciones = new ArrayList<>();
    private final AtomicInteger contadorNotificaciones = new AtomicInteger(0);
    
    /**
     * Constructor - Spring garantiza que solo se crea UNA instancia
     */
    public GestorNotificaciones() {
        log.info("INSTANCIA SINGLETON de GestorNotificaciones creada - HashCode: {}", this.hashCode());
    }
    
    /**
     * Envía una notificación (la encola para procesamiento)
     */
    public void enviarNotificacion(String destinatario, String mensaje) {
        NotificacionPendiente notificacion = new NotificacionPendiente(
            contadorNotificaciones.incrementAndGet(),
            destinatario,
            mensaje,
            LocalDateTime.now()
        );
        
        colaNotificaciones.offer(notificacion);
        log.info("Notificación encolada #{} para: {}", notificacion.getId(), destinatario);
        
        // Procesar inmediatamente si hay pocas notificaciones
        if (colaNotificaciones.size() <= 5) {
            procesarNotificaciones();
        }
    }
    
    /**
     * Procesa todas las notificaciones pendientes
     */
    public void procesarNotificaciones() {
        int procesadas = 0;
        
        while (!colaNotificaciones.isEmpty()) {
            NotificacionPendiente notif = colaNotificaciones.poll();
            if (notif != null) {
                enviarEmail(notif.getDestinatario(), notif.getMensaje());
                historialNotificaciones.add(
                    String.format("[%d] %s -> %s", 
                        notif.getId(), 
                        notif.getDestinatario(), 
                        notif.getMensaje()
                    )
                );
                procesadas++;
            }
        }
        
        if (procesadas > 0) {
            log.info("{} notificaciones procesadas", procesadas);
        }
    }
    
    /**
     * Simula envío de email (en producción usaría un servicio real)
     */
    private void enviarEmail(String destinatario, String mensaje) {
        // Simulación de envío
        log.info("EMAIL ENVIADO a [{}]: {}", destinatario, mensaje);
        
        // Simular delay
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    /**
     * Obtiene el historial de notificaciones enviadas
     */
    public List<String> obtenerHistorial() {
        return new ArrayList<>(historialNotificaciones);
    }
    
    /**
     * Obtiene el número de notificaciones pendientes
     */
    public int getNotificacionesPendientes() {
        return colaNotificaciones.size();
    }
    
    /**
     * Obtiene el total de notificaciones procesadas
     */
    public int getTotalNotificacionesEnviadas() {
        return historialNotificaciones.size();
    }
    
    /**
     * Información del Singleton
     */
    public String getInfoSingleton() {
        return String.format(
            "GestorNotificaciones es SINGLETON (HashCode: %d, Pendientes: %d, Enviadas: %d)",
            this.hashCode(),
            getNotificacionesPendientes(),
            getTotalNotificacionesEnviadas()
        );
    }
    
    /**
     * Clase interna para representar una notificación pendiente
     */
    private static class NotificacionPendiente {
        private final int id;
        private final String destinatario;
        private final String mensaje;
        private final LocalDateTime fechaCreacion;
        
        public NotificacionPendiente(int id, String destinatario, String mensaje, LocalDateTime fechaCreacion) {
            this.id = id;
            this.destinatario = destinatario;
            this.mensaje = mensaje;
            this.fechaCreacion = fechaCreacion;
        }
        
        public int getId() { return id; }
        public String getDestinatario() { return destinatario; }
        public String getMensaje() { return mensaje; }
        public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    }
}