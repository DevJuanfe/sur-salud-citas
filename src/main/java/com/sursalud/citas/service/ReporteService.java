package com.sursalud.citas.service;

import com.sursalud.citas.dto.OcupacionMedicoResponse;
import com.sursalud.citas.dto.ReporteResumenResponse;
import com.sursalud.citas.exception.ReglaNegocioException;
import com.sursalud.citas.model.EstadoCita;
import com.sursalud.citas.model.Medico;
import com.sursalud.citas.repository.CitaRepository;
import com.sursalud.citas.repository.MedicoRepository;
import com.sursalud.citas.repository.PacienteRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reportes para la administracion: consolidado de citas y ocupacion de agendas.
 */
@Service
@Transactional(readOnly = true)
public class ReporteService {

    private final CitaRepository citaRepository;
    private final PacienteRepository pacienteRepository;
    private final MedicoRepository medicoRepository;
    private final MedicoService medicoService;
    private final Clock clock;

    public ReporteService(CitaRepository citaRepository,
                          PacienteRepository pacienteRepository,
                          MedicoRepository medicoRepository,
                          MedicoService medicoService,
                          Clock clock) {
        this.citaRepository = citaRepository;
        this.pacienteRepository = pacienteRepository;
        this.medicoRepository = medicoRepository;
        this.medicoService = medicoService;
        this.clock = clock;
    }

    /** Consolidado del rango indicado; por defecto, el mes en curso. */
    public ReporteResumenResponse resumen(LocalDate desde, LocalDate hasta) {
        LocalDate hoy = LocalDate.now(clock);
        LocalDate inicio = desde != null ? desde : hoy.with(TemporalAdjusters.firstDayOfMonth());
        LocalDate fin = hasta != null ? hasta : hoy.with(TemporalAdjusters.lastDayOfMonth());
        if (fin.isBefore(inicio)) {
            throw new ReglaNegocioException("La fecha 'hasta' no puede ser anterior a 'desde'");
        }

        Map<String, Long> porEstado = new LinkedHashMap<>();
        for (EstadoCita estado : EstadoCita.values()) {
            porEstado.put(estado.name(), 0L);
        }
        for (Object[] fila : citaRepository.contarPorEstado(inicio, fin)) {
            porEstado.put(((EstadoCita) fila[0]).name(), (Long) fila[1]);
        }

        long totalCitas = citaRepository.countByFechaBetween(inicio, fin);
        long canceladas = porEstado.get(EstadoCita.CANCELADA.name());
        double tasaCancelacion = totalCitas == 0 ? 0.0 : redondear(canceladas * 100.0 / totalCitas);

        return new ReporteResumenResponse(
                inicio,
                fin,
                pacienteRepository.count(),
                medicoRepository.count(),
                medicoRepository.countByActivoTrue(),
                totalCitas,
                porEstado,
                aMapa(citaRepository.contarPorEspecialidad(inicio, fin)),
                aMapa(citaRepository.contarPorMedico(inicio, fin)),
                tasaCancelacion);
    }

    /** Porcentaje de ocupacion de la agenda de cada medico en una fecha. */
    public List<OcupacionMedicoResponse> ocupacion(LocalDate fecha) {
        LocalDate dia = fecha != null ? fecha : LocalDate.now(clock);
        return medicoRepository.findAll(Sort.by("nombre")).stream()
                .map(medico -> calcularOcupacion(medico, dia))
                .toList();
    }

    private OcupacionMedicoResponse calcularOcupacion(Medico medico, LocalDate dia) {
        int totales = medicoService.generarBloques(medico).size();
        int ocupados = citaRepository
                .findByMedicoIdAndFechaAndEstadoIn(medico.getId(), dia, MedicoService.ESTADOS_ACTIVOS)
                .size();
        int libres = Math.max(totales - ocupados, 0);
        double porcentaje = totales == 0 ? 0.0 : redondear(ocupados * 100.0 / totales);
        return new OcupacionMedicoResponse(medico.getId(), medico.getNombre(), medico.getEspecialidad(),
                medico.isActivo(), totales, ocupados, libres, porcentaje);
    }

    private Map<String, Long> aMapa(List<Object[]> filas) {
        Map<String, Long> mapa = new LinkedHashMap<>();
        for (Object[] fila : filas) {
            mapa.put((String) fila[0], (Long) fila[1]);
        }
        return mapa;
    }

    private double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}
