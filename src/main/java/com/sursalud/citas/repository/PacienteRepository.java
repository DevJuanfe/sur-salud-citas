package com.sursalud.citas.repository;

import com.sursalud.citas.model.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Acceso a datos de pacientes. JpaRepository aporta el CRUD completo
 * (save, findById, findAll, deleteById, existsById, count).
 */
@Repository
public interface PacienteRepository extends JpaRepository<Paciente, Long> {

    Optional<Paciente> findByDocumento(String documento);

    boolean existsByDocumento(String documento);

    boolean existsByCorreoIgnoreCase(String correo);

    boolean existsByDocumentoAndIdNot(String documento, Long id);

    boolean existsByCorreoIgnoreCaseAndIdNot(String correo, Long id);
}
