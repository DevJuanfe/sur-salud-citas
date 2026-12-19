package com.sursalud.citas.repository;

import com.sursalud.citas.model.Medico;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Acceso a datos de medicos. Las consultas derivadas se generan a partir
 * del nombre del metodo (Spring Data JPA).
 */
@Repository
public interface MedicoRepository extends JpaRepository<Medico, Long> {

    List<Medico> findByEspecialidadContainingIgnoreCaseOrderByNombreAsc(String especialidad);

    List<Medico> findByActivoTrueOrderByNombreAsc();

    long countByActivoTrue();

    /**
     * Bloqueo pesimista del medico durante el agendamiento: serializa las solicitudes
     * concurrentes sobre la misma agenda y evita que dos pacientes tomen el mismo horario.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from Medico m where m.id = :id")
    Optional<Medico> buscarParaAgendar(@Param("id") Long id);
}
