package com.sursalud.citas.repository;

import com.sursalud.citas.model.Cita;
import com.sursalud.citas.model.EstadoCita;
import com.sursalud.citas.model.Paciente;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collection;
import java.util.List;

/**
 * Acceso a datos de citas. Combina consultas derivadas, JPQL y Specifications
 * para los filtros dinamicos (paciente, medico, fecha, estado).
 */
@Repository
public interface CitaRepository extends JpaRepository<Cita, Long>, JpaSpecificationExecutor<Cita> {

    /** Filtros dinamicos cargando paciente y medico en una sola consulta (evita N+1). */
    @Override
    @EntityGraph(attributePaths = {"paciente", "medico"})
    List<Cita> findAll(Specification<Cita> spec, Sort sort);

    // ---------- Reglas anti-duplicidad ----------

    boolean existsByMedicoIdAndFechaAndHoraAndEstadoIn(
            Long medicoId, LocalDate fecha, LocalTime hora, Collection<EstadoCita> estados);

    boolean existsByMedicoIdAndFechaAndHoraAndEstadoInAndIdNot(
            Long medicoId, LocalDate fecha, LocalTime hora, Collection<EstadoCita> estados, Long id);

    boolean existsByPacienteIdAndFechaAndHoraAndEstadoIn(
            Long pacienteId, LocalDate fecha, LocalTime hora, Collection<EstadoCita> estados);

    boolean existsByPacienteIdAndFechaAndHoraAndEstadoInAndIdNot(
            Long pacienteId, LocalDate fecha, LocalTime hora, Collection<EstadoCita> estados, Long id);

    // ---------- Integridad referencial ----------

    boolean existsByPacienteId(Long pacienteId);

    boolean existsByMedicoId(Long medicoId);

    // ---------- Agenda e historial ----------

    @EntityGraph(attributePaths = {"paciente", "medico"})
    List<Cita> findByMedicoIdAndFechaOrderByHoraAsc(Long medicoId, LocalDate fecha);

    @EntityGraph(attributePaths = {"paciente", "medico"})
    List<Cita> findByPacienteIdOrderByFechaDescHoraDesc(Long pacienteId);

    List<Cita> findByMedicoIdAndFechaAndEstadoIn(Long medicoId, LocalDate fecha, Collection<EstadoCita> estados);

    @Query("select distinct p from Cita c join c.paciente p where c.medico.id = :medicoId order by p.nombre")
    List<Paciente> findPacientesAtendidosPorMedico(@Param("medicoId") Long medicoId);

    // ---------- Reportes administrativos ----------

    long countByFechaBetween(LocalDate desde, LocalDate hasta);

    @Query("select c.estado, count(c) from Cita c where c.fecha between :desde and :hasta group by c.estado")
    List<Object[]> contarPorEstado(@Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);

    @Query("select c.medico.especialidad, count(c) from Cita c where c.fecha between :desde and :hasta "
            + "group by c.medico.especialidad order by count(c) desc")
    List<Object[]> contarPorEspecialidad(@Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);

    @Query("select c.medico.nombre, count(c) from Cita c where c.fecha between :desde and :hasta "
            + "group by c.medico.nombre order by count(c) desc")
    List<Object[]> contarPorMedico(@Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);
}
