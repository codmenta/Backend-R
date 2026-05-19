package com.plasti_usos.reciclaje.repository;

import com.plasti_usos.reciclaje.model.SuscripcionPush;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SuscripcionPushRepository extends JpaRepository<SuscripcionPush, Long> {

    /**
     * Busca todas las suscripciones activas de un usuario
     */
    List<SuscripcionPush> findByUsuarioIdAndActivoTrue(Long usuarioId);

    /**
     * Busca una suscripción específica por endpoint
     */
    SuscripcionPush findByEndpoint(String endpoint);

    /**
     * Elimina todas las suscripciones inactivas de un usuario
     */
    void deleteByUsuarioIdAndActivoFalse(Long usuarioId);
}
