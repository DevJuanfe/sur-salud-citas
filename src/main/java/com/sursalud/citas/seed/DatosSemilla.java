package com.sursalud.citas.seed;

import com.sursalud.citas.model.Cita;
import com.sursalud.citas.model.EstadoCita;
import com.sursalud.citas.model.Medico;
import com.sursalud.citas.model.Paciente;
import com.sursalud.citas.repository.CitaRepository;
import com.sursalud.citas.repository.MedicoRepository;
import com.sursalud.citas.repository.PacienteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Carga datos iniciales al arrancar. Las fechas de las citas se calculan a partir del dia actual
 * para que la agenda de demostracion siempre tenga citas pasadas y futuras coherentes.
 * Se desactiva con la variable de entorno SEED_ENABLED=false.
 */
@Component
@ConditionalOnProperty(name = "sursalud.datos-semilla.habilitado", havingValue = "true", matchIfMissing = true)
public class DatosSemilla implements CommandLineRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DatosSemilla.class);

    private final PacienteRepository pacienteRepository;
    private final MedicoRepository medicoRepository;
    private final CitaRepository citaRepository;
    private final Clock clock;

    public DatosSemilla(PacienteRepository pacienteRepository,
                        MedicoRepository medicoRepository,
                        CitaRepository citaRepository,
                        Clock clock) {
        this.pacienteRepository = pacienteRepository;
        this.medicoRepository = medicoRepository;
        this.citaRepository = citaRepository;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (pacienteRepository.count() > 0) {
            LOG.info("La base de datos ya contiene informacion; se omiten los datos semilla");
            return;
        }

        Medico gomez = new Medico("Andrés Felipe Gómez", "Medicina General", "C-101",
                LocalTime.of(7, 0), LocalTime.of(13, 0));
        Medico herrera = new Medico("Carolina Herrera Díaz", "Pediatría", "C-102",
                LocalTime.of(8, 0), LocalTime.of(14, 0));
        Medico castillo = new Medico("Jorge Iván Castillo", "Cardiología", "C-201",
                LocalTime.of(13, 0), LocalTime.of(18, 0));
        Medico lopez = new Medico("Mariana López Ruiz", "Ginecología", "C-202",
                LocalTime.of(7, 0), LocalTime.of(12, 0));
        Medico pena = new Medico("Ricardo Peña Morales", "Odontología", "C-301",
                LocalTime.of(14, 0), LocalTime.of(19, 0));
        pena.setActivo(false);
        medicoRepository.saveAll(List.of(gomez, herrera, castillo, lopez, pena));

        Paciente laura = new Paciente("Laura Martínez Rojas", "1012345678", "3104567890", "laura.martinez@correo.com");
        Paciente carlos = new Paciente("Carlos Andrés Pérez", "80234567", "3112345678", "carlos.perez@correo.com");
        Paciente diana = new Paciente("Diana Marcela Suárez", "1023456789", "3209876543", "diana.suarez@correo.com");
        Paciente luis = new Paciente("Luis Eduardo Rincón", "79345678", "3001234567", "luis.rincon@correo.com");
        Paciente sofia = new Paciente("Sofía Ramírez Castro", "1034567890", "3157654321", "sofia.ramirez@correo.com");
        Paciente miguel = new Paciente("Miguel Ángel Torres", "1045678901", "3186543210", "miguel.torres@correo.com");
        pacienteRepository.saveAll(List.of(laura, carlos, diana, luis, sofia, miguel));

        LocalDate hoy = LocalDate.now(clock);
        LocalDate ayer = hoy.minusDays(1);
        LocalDate manana = hoy.plusDays(1);
        LocalDate pasadoManana = hoy.plusDays(2);

        Cita atendida = new Cita(ayer, LocalTime.of(10, 0), "Consulta por dolor de cabeza", carlos, gomez);
        atendida.setEstado(EstadoCita.ATENDIDA);
        Cita inasistencia = new Cita(ayer, LocalTime.of(11, 0), "Control de crecimiento", sofia, herrera);
        inasistencia.setEstado(EstadoCita.NO_ASISTIO);
        Cita confirmada = new Cita(manana, LocalTime.of(8, 30), "Control de presión arterial", carlos, gomez);
        confirmada.setEstado(EstadoCita.CONFIRMADA);
        Cita cancelada = new Cita(hoy.plusDays(3), LocalTime.of(9, 0), "Chequeo general", diana, gomez);
        cancelada.setEstado(EstadoCita.CANCELADA);

        citaRepository.saveAll(List.of(
                atendida,
                inasistencia,
                new Cita(manana, LocalTime.of(8, 0), "Consulta general", laura, gomez),
                confirmada,
                new Cita(manana, LocalTime.of(9, 0), "Vacunación", miguel, herrera),
                new Cita(manana, LocalTime.of(14, 0), "Electrocardiograma de control", diana, castillo),
                new Cita(pasadoManana, LocalTime.of(7, 30), "Consulta de rutina", luis, lopez),
                new Cita(pasadoManana, LocalTime.of(15, 0), "Valoración cardiológica", laura, castillo),
                cancelada));

        LOG.info("Datos semilla cargados: {} medicos, {} pacientes, {} citas",
                medicoRepository.count(), pacienteRepository.count(), citaRepository.count());
    }
}
