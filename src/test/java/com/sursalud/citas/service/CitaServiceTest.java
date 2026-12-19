package com.sursalud.citas.service;

import com.sursalud.citas.dto.CitaRequest;
import com.sursalud.citas.dto.CitaResponse;
import com.sursalud.citas.exception.ConflictoException;
import com.sursalud.citas.exception.ReglaNegocioException;
import com.sursalud.citas.model.Cita;
import com.sursalud.citas.model.EstadoCita;
import com.sursalud.citas.model.Medico;
import com.sursalud.citas.model.Paciente;
import com.sursalud.citas.repository.CitaRepository;
import com.sursalud.citas.repository.MedicoRepository;
import com.sursalud.citas.repository.PacienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias de las reglas de agendamiento (sin base de datos).
 */
@ExtendWith(MockitoExtension.class)
class CitaServiceTest {

    private static final ZoneId ZONA = ZoneId.of("America/Bogota");
    // Reloj fijo: 2027-01-10 a las 06:00 hora de Bogota
    private static final Clock RELOJ = Clock.fixed(Instant.parse("2027-01-10T11:00:00Z"), ZONA);
    private static final LocalDate MANANA = LocalDate.of(2027, 1, 11);

    @Mock
    private CitaRepository citaRepository;
    @Mock
    private PacienteRepository pacienteRepository;
    @Mock
    private MedicoRepository medicoRepository;

    private CitaService citaService;
    private Paciente paciente;
    private Medico medico;

    @BeforeEach
    void configurar() {
        citaService = new CitaService(citaRepository, pacienteRepository, medicoRepository, RELOJ, 30);
        paciente = new Paciente("Paciente Prueba", "1000000001", "3000000000", "prueba@correo.com");
        medico = new Medico("Medico Prueba", "Medicina General", "C-999", LocalTime.of(7, 0), LocalTime.of(12, 0));
        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(paciente));
        when(medicoRepository.buscarParaAgendar(1L)).thenReturn(Optional.of(medico));
    }

    @Test
    void creaCitaCuandoElHorarioEstaLibre() {
        when(citaRepository.save(any(Cita.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        CitaResponse respuesta = citaService.crear(solicitud(LocalTime.of(8, 30)));

        assertThat(respuesta.estado()).isEqualTo(EstadoCita.PROGRAMADA);
        assertThat(respuesta.hora()).isEqualTo(LocalTime.of(8, 30));
        assertThat(respuesta.paciente().documento()).isEqualTo("1000000001");
    }

    @Test
    void rechazaCitaDuplicadaParaElMismoMedicoFechaYHora() {
        when(citaRepository.existsByMedicoIdAndFechaAndHoraAndEstadoIn(any(), eq(MANANA), eq(LocalTime.of(8, 0)), anyCollection()))
                .thenReturn(true);

        assertThatThrownBy(() -> citaService.crear(solicitud(LocalTime.of(8, 0))))
                .isInstanceOf(ConflictoException.class)
                .hasMessageContaining("ya tiene una cita asignada");
        verify(citaRepository, never()).save(any());
    }

    @Test
    void rechazaCitaFueraDeLaFranjaDeAtencion() {
        assertThatThrownBy(() -> citaService.crear(solicitud(LocalTime.of(12, 0))))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("fuera de la franja");
    }

    @Test
    void rechazaHoraNoAlineadaAlBloque() {
        assertThatThrownBy(() -> citaService.crear(solicitud(LocalTime.of(8, 10))))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("bloque de 30 minutos");
    }

    @Test
    void rechazaCitaConMedicoInactivo() {
        medico.setActivo(false);

        assertThatThrownBy(() -> citaService.crear(solicitud(LocalTime.of(9, 0))))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("no esta disponible");
        verify(citaRepository, never()).existsByMedicoIdAndFechaAndHoraAndEstadoIn(anyLong(), any(), any(), anyCollection());
    }

    private CitaRequest solicitud(LocalTime hora) {
        return new CitaRequest(MANANA, hora, "Consulta de prueba", 1L, 1L);
    }
}
