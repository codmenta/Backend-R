package com.plasti_usos.reciclaje.service;

import com.resend.Resend;
import com.resend.model.CreateEmailOptions;
import com.resend.model.SendEmailResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ResendService {

    @Value("${resend.api.key:re_test_1234567890}")
    private String apiKey;

    @Value("${resend.from.email:noreply@ecoreciclaje.co}")
    private String fromEmail;

    /**
     * Envía email de puntos recibidos (template verde)
     */
    public void enviarPuntosRecibidos(String destino, String nombre, int puntos, 
                                      String nodo, String transaccionId, 
                                      int saldoAnterior, int saldoNuevo) {
        Resend resend = new Resend(apiKey);
        
        String asunto = String.format("✅ Recibiste %d puntos GTI — EcoRecicla", puntos);
        
        String htmlContent = String.format(
            "<div style='font-family: sans-serif; border: 1px solid #e5e7eb; border-radius: 20px; padding: 40px; max-width: 500px;'>" +
            "  <div style='background: #10b981; padding: 20px; border-radius: 15px 15px 0 0; margin: -40px -40px 20px -40px; display: flex; align-items: center; gap: 12px;'>" +
            "    <div style='width: 28px; height: 28px; background: rgba(255,255,255,.25); border-radius: 8px; display: flex; align-items: center; justify-content: center;'>" +
            "      <span style='color: #fff; font-size: 16px;'>🍃</span>" +
            "    </div>" +
            "    <span style='color: #fff; font-weight: 600;'>EcoRecicla GTI-3</span>" +
            "  </div>" +
            "  <div class='email-greeting'>Hola, <strong>%s</strong></div>" +
            "  <p style='font-size: 12px; color: #6b7280; line-height: 1.6; margin-bottom: 12px;'>" +
            "    Tu entrega de plástico fue revisada y aprobada por el encargado del punto de recolección. Aquí el resumen:" +
            "  </p>" +
            "  <div style='background: #f9fafb; border-radius: 10px; padding: 16px; margin: 12px 0; display: flex; justify-content: space-between; align-items: center;'>" +
            "    <div>" +
            "      <div style='font-size: 20px; font-weight: 700; color: #10b981;'>+%d pts</div>" +
            "      <div style='font-size: 11px; color: #6b7280;'>Puntos acreditados</div>" +
            "    </div>" +
            "    <div style='text-align: right;'>" +
            "      <div style='font-size: 12px; font-weight: 500; color: #111827;'>%s</div>" +
            "      <div style='font-size: 11px; color: #6b7280;'>Transacción #%s</div>" +
            "    </div>" +
            "  </div>" +
            "  <div style='background: #d1fae5; border-radius: 10px; padding: 12px; margin: 4px 0; display: flex; justify-content: space-between;'>" +
            "    <span style='font-size: 12px; color: #065f46;'>Saldo anterior</span>" +
            "    <span style='font-size: 12px; font-weight: 500;'>%d pts</span>" +
            "  </div>" +
            "  <div style='background: #d1fae5; border-radius: 10px; padding: 12px; margin: 4px 0; display: flex; justify-content: space-between; border: 1px solid #6ee7b7;'>" +
            "    <span style='font-size: 12px; color: #065f46; font-weight: 500;'>Saldo nuevo</span>" +
            "    <span style='font-size: 14px; font-weight: 500; color: #10b981;'>%d pts</span>" +
            "  </div>" +
            "  <a href='#' style='display: inline-block; background: #10b981; color: #fff; padding: 12px 24px; border-radius: 8px; text-decoration: none; margin-top: 16px; font-weight: 500;'>Ver mi billetera</a>" +
            "  <div style='margin-top: 30px; padding-top: 20px; border-top: 1px solid #e5e7eb; font-size: 11px; color: #6b7280; text-align: center;'>" +
            "    EcoRecicla Popayán · Cauca, Colombia · Powered by Resend" +
            "  </div>" +
            "</div>",
            nombre, puntos, nodo, transaccionId, saldoAnterior, saldoNuevo
        );
        
        try {
            CreateEmailOptions options = CreateEmailOptions.builder()
                .from(fromEmail)
                .to(destino)
                .subject(asunto)
                .html(htmlContent)
                .build();
            
            SendEmailResponse response = resend.emails().send(options);
            System.out.println("✅ [RESEND] Email de puntos enviado a: " + destino + " | ID: " + response.getId());
        } catch (Exception e) {
            System.err.println("❌ [RESEND] Error enviando email: " + e.getMessage());
        }
    }

    /**
     * Envía email de canje confirmado (template morado)
     */
    public void enviarCanjeConfirmado(String destino, String nombre, String producto, 
                                       int puntosCosto, String pedidoId, String direccion) {
        Resend resend = new Resend(apiKey);
        
        String asunto = String.format("🎁 Canje confirmado: %s — Pedido #%s", producto, pedidoId);
        
        String htmlContent = String.format(
            "<div style='font-family: sans-serif; border: 1px solid #e5e7eb; border-radius: 20px; padding: 40px; max-width: 500px;'>" +
            "  <div style='background: #a855f7; padding: 20px; border-radius: 15px 15px 0 0; margin: -40px -40px 20px -40px; display: flex; align-items: center; gap: 12px;'>" +
            "    <div style='width: 28px; height: 28px; background: rgba(255,255,255,.25); border-radius: 8px; display: flex; align-items: center; justify-content: center;'>" +
            "      <span style='color: #fff; font-size: 16px;'>🎁</span>" +
            "    </div>" +
            "    <span style='color: #fff; font-weight: 600;'>EcoRecicla GTI-3</span>" +
            "  </div>" +
            "  <div class='email-greeting' style='margin-bottom: 12px;'>Tu canje fue procesado exitosamente</div>" +
            "  <p style='font-size: 12px; color: #6b7280; line-height: 1.6; margin-bottom: 12px;'>" +
            "    Hola <strong>%s</strong>, tu solicitud de canje ha sido registrada en el sistema. Aquí los detalles:" +
            "  </p>" +
            "  <div style='background: #f3e8ff; border-radius: 10px; padding: 16px; margin: 12px 0; display: flex; justify-content: space-between; align-items: center;'>" +
            "    <div>" +
            "      <div style='font-size: 16px; font-weight: 700; color: #a855f7;'>%s</div>" +
            "      <div style='font-size: 11px; color: #6b7280;'>Premio canjeado</div>" +
            "    </div>" +
            "    <div style='text-align: right;'>" +
            "      <div style='font-size: 13px; font-weight: 500; color: #a855f7;'>-%d pts</div>" +
            "      <div style='font-size: 11px; color: #6b7280;'>Pedido #%s</div>" +
            "    </div>" +
            "  </div>" +
            "  <div style='background: #f9fafb; border-radius: 10px; padding: 12px; margin: 10px 0;'>" +
            "    <div style='font-size: 11px; color: #6b7280; margin-bottom: 6px; text-transform: uppercase; letter-spacing: .05em;'>Dirección de envío</div>" +
            "    <div style='font-size: 12px; color: #111827;'>%s</div>" +
            "  </div>" +
            "  <div style='font-size: 11px; color: #6b7280; background: #f9fafb; padding: 10px; border-radius: 8px; line-height: 1.6;'>" +
            "    Estado del pedido: <strong style='color: #a855f7;'>SOLICITADO</strong> — Te notificaremos cuando cambie a EN_PROCESO y ENVIADO." +
            "  </div>" +
            "  <a href='#' style='display: inline-block; background: #a855f7; color: #fff; padding: 12px 24px; border-radius: 8px; text-decoration: none; margin-top: 16px; font-weight: 500;'>Ver estado del pedido</a>" +
            "  <div style='margin-top: 30px; padding-top: 20px; border-top: 1px solid #e5e7eb; font-size: 11px; color: #6b7280; text-align: center;'>" +
            "    EcoRecicla Popayán · Powered by Resend" +
            "  </div>" +
            "</div>",
            nombre, producto, puntosCosto, pedidoId, direccion
        );
        
        try {
            CreateEmailOptions options = CreateEmailOptions.builder()
                .from(fromEmail)
                .to(destino)
                .subject(asunto)
                .html(htmlContent)
                .build();
            
            SendEmailResponse response = resend.emails().send(options);
            System.out.println("✅ [RESEND] Email de canje enviado a: " + destino + " | ID: " + response.getId());
        } catch (Exception e) {
            System.err.println("❌ [RESEND] Error enviando email: " + e.getMessage());
        }
    }

    /**
     * Envía alerta de bote lleno al encargado (template amarillo)
     */
    public void enviarAlertaBoteLleno(String destino, String nombreEncargado, String nodo, 
                                       double nivelLlenado, double cargaActual, 
                                       double capacidadMaxima, String puntoId) {
        Resend resend = new Resend(apiKey);
        
        String asunto = String.format("⚠️ %s al %.0f%% — Acción requerida", nodo, nivelLlenado);
        
        double capacidadRestante = capacidadMaxima - cargaActual;
        
        String htmlContent = String.format(
            "<div style='font-family: sans-serif; border: 1px solid #e5e7eb; border-radius: 20px; padding: 40px; max-width: 500px;'>" +
            "  <div style='background: #f59e0b; padding: 20px; border-radius: 15px 15px 0 0; margin: -40px -40px 20px -40px; display: flex; align-items: center; gap: 12px;'>" +
            "    <div style='width: 28px; height: 28px; background: rgba(255,255,255,.25); border-radius: 8px; display: flex; align-items: center; justify-content: center;'>" +
            "      <span style='color: #fff; font-size: 16px;'>⚠️</span>" +
            "    </div>" +
            "    <span style='color: #fff; font-weight: 600;'>EcoRecicla GTI-3</span>" +
            "  </div>" +
            "  <div class='email-greeting'>Hola, <strong>%s</strong> (Encargado)</div>" +
            "  <p style='font-size: 12px; color: #6b7280; line-height: 1.6; margin-bottom: 12px;'>" +
            "    El punto de recolección bajo tu responsabilidad ha superado el umbral de llenado crítico." +
            "  </p>" +
            "  <div style='background: #fffbeb; border: 1px solid #fde68a; border-radius: 10px; padding: 16px; margin: 12px 0; display: flex; justify-content: space-between; align-items: center;'>" +
            "    <div>" +
            "      <div style='font-size: 20px; font-weight: 700; color: #f59e0b;'>%.0f%%</div>" +
            "      <div style='font-size: 11px; color: #6b7280;'>Nivel de llenado</div>" +
            "    </div>" +
            "    <div style='text-align: right;'>" +
            "      <div style='font-size: 12px; font-weight: 500; color: #78350f;'>%s</div>" +
            "      <div style='font-size: 11px; color: #6b7280;'>Cap. máx: %.0f kg · ID: #%s</div>" +
            "    </div>" +
            "  </div>" +
            "  <div style='display: grid; grid-template-columns: 1fr 1fr; gap: 8px; margin: 10px 0;'>" +
            "    <div style='background: #f9fafb; padding: 10px; border-radius: 8px; text-align: center;'>" +
            "      <div style='font-size: 18px; font-weight: 500; color: #f59e0b;'>%.1f kg</div>" +
            "      <div style='font-size: 10px; color: #6b7280; text-transform: uppercase;'>Carga actual</div>" +
            "    </div>" +
            "    <div style='background: #f9fafb; padding: 10px; border-radius: 8px; text-align: center;'>" +
            "      <div style='font-size: 18px; font-weight: 500; color: #ef4444;'>%.1f kg</div>" +
            "      <div style='font-size: 10px; color: #6b7280; text-transform: uppercase;'>Capacidad restante</div>" +
            "    </div>" +
            "  </div>" +
            "  <a href='#' style='display: inline-block; background: #78350f; color: #fff; padding: 12px 24px; border-radius: 8px; text-decoration: none; margin-top: 16px; font-weight: 500;'>Registrar vaciado</a>" +
            "  <div style='margin-top: 30px; padding-top: 20px; border-top: 1px solid #e5e7eb; font-size: 11px; color: #6b7280; text-align: center;'>" +
            "    EcoRecicla Popayán · Alerta automática GTI-3 · Powered by Resend" +
            "  </div>" +
            "</div>",
            nombreEncargado, nivelLlenado, nodo, capacidadMaxima, puntoId, cargaActual, capacidadRestante
        );
        
        try {
            CreateEmailOptions options = CreateEmailOptions.builder()
                .from("alertas@ecoreciclaje.co")
                .to(destino)
                .subject(asunto)
                .html(htmlContent)
                .build();
            
            SendEmailResponse response = resend.emails().send(options);
            System.out.println("✅ [RESEND] Alerta de bote enviada a: " + destino + " | ID: " + response.getId());
        } catch (Exception e) {
            System.err.println("❌ [RESEND] Error enviando alerta: " + e.getMessage());
        }
    }
}