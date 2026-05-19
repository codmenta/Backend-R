package com.plasti_usos.reciclaje.service;

import nl.martijndwars.webpush.Notification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.plasti_usos.reciclaje.model.SuscripcionPush;
import com.plasti_usos.reciclaje.model.Usuario;
import com.plasti_usos.reciclaje.repository.SuscripcionPushRepository;

import java.security.GeneralSecurityException;
import java.util.List;

@Service
public class PushService {

    @Autowired
    private SuscripcionPushRepository suscripcionRepo;

    // VAPID Keys - Generar con: npx web-push generate-vapid-keys
    private static final String PUBLIC_KEY = "BM7kYqJzT9sL3pR5vN8xW2qA4cD6fG0hI1jK3lM5nO7pQ9rS1tU3vW5xY7zA2bC4dE6fG8hI0jK2lM4nO6pQ8r";
    private static final String PRIVATE_KEY = "aB3cD4eF5gH6iJ7kL8mN9oP0qR1sT2uV3wX4yZ5aB6cD";
    private static final String SUBJECT = "mailto:soporte@ecoreciclaje.co";

    /**
     * Registra una nueva suscripción push de un usuario
     */
    @Transactional
    public SuscripcionPush registrarSuscripcion(Long usuarioId, String endpoint, String p256dh, String auth) {
        Usuario usuario = new Usuario();
        usuario.setId(usuarioId);
        
        SuscripcionPush existente = suscripcionRepo.findByEndpoint(endpoint);
        if (existente != null) {
            existente.setActivo(true);
            existente.registrarUso();
            return suscripcionRepo.save(existente);
        }
        
        SuscripcionPush nueva = new SuscripcionPush();
        nueva.setUsuario(usuario);
        nueva.setEndpoint(endpoint);
        nueva.setP256dh(p256dh);
        nueva.setAuth(auth);
        nueva.setActivo(true);
        
        System.out.println("✅ [PUSH] Nueva suscripción registrada para usuario ID: " + usuarioId);
        return suscripcionRepo.save(nueva);
    }

    /**
     * Envía notificación push a todos los dispositivos activos de un usuario
     */
    public void enviarPushAUsuario(Long usuarioId, String titulo, String cuerpo, String icono) {
        List<SuscripcionPush> suscripciones = suscripcionRepo.findByUsuarioIdAndActivoTrue(usuarioId);
        
        for (SuscripcionPush sub : suscripciones) {
            enviarPush(sub.getEndpoint(), sub.getP256dh(), sub.getAuth(), titulo, cuerpo, icono);
            sub.registrarUso();
            suscripcionRepo.save(sub);
        }
    }

    /**
     * Envía notificación push individual
     */
    private void enviarPush(String endpoint, String p256dh, String auth, 
                           String titulo, String cuerpo, String icono) {
        try {
            nl.martijndwars.webpush.PushService pushService = 
                new nl.martijndwars.webpush.PushService(PUBLIC_KEY, PRIVATE_KEY, SUBJECT);
            
            String payload = String.format(
                "{\"title\":\"%s\",\"body\":\"%s\",\"icon\":\"%s\"}",
                titulo, cuerpo, icono
            );
            
            Notification notification = new Notification(endpoint, p256dh, auth, payload);
            pushService.send(notification);
            
            System.out.println("✅ [PUSH] Notificación enviada: " + titulo);
        } catch (GeneralSecurityException | Exception e) {
            System.err.println("❌ [PUSH] Error enviando notificación: " + e.getMessage());
        }
    }

    /**
     * Notificación de puntos recibidos
     */
    public void notificarPuntosAUsuario(Long usuarioId, int puntos, String nodo) {
        enviarPushAUsuario(usuarioId,
                   String.format("+%d puntos acreditados", puntos),
                   String.format("Tu entrega en %s fue aprobada.", nodo),
                   "/icons/puntos.png");
    }

    /**
     * Notificación de canje confirmado
     */
    public void notificarCanjeAUsuario(Long usuarioId, String producto, String pedidoId) {
        enviarPushAUsuario(usuarioId,
                   "Canje confirmado",
                   String.format("%s — Pedido #%s registrado", producto, pedidoId),
                   "/icons/canje.png");
    }

    /**
     * Alerta de bote lleno para encargado
     */
    public void notificarBoteLlenoAUsuario(Long usuarioId, String nodo, double nivelLlenado) {
        enviarPushAUsuario(usuarioId,
                   String.format("⚠️ %s: %.0f%% lleno", nodo, nivelLlenado),
                   "Se requiere vaciado urgente del contenedor",
                   "/icons/alerta.png");
    }
}
