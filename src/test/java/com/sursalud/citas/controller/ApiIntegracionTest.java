package com.sursalud.citas.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.time.ZoneId;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Prueba de integracion de extremo a extremo: Controller, Service, Repository y H2 reales.
 */
@SpringBootTest(properties = "sursalud.datos-semilla.habilitado=false")
@AutoConfigureMockMvc
class ApiIntegracionTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void flujoCompletoDeAgendamientoSinDuplicidad() throws Exception {
        long medicoId = crear("/medicos", """
                {"nombre":"Medico Integracion","especialidad":"Medicina General","consultorio":"C-500",
                 "horaInicioAtencion":"07:00","horaFinAtencion":"12:00"}
                """);
        long pacienteId = crear("/pacientes", """
                {"nombre":"Paciente Integracion","documento":"1099999999","telefono":"3101112233",
                 "correo":"integracion@correo.com"}
                """);
        String fecha = LocalDate.now(ZoneId.of("America/Bogota")).plusDays(5).toString();
        String cita = """
                {"fecha":"%s","hora":"09:00","motivo":"Consulta","pacienteId":%d,"medicoId":%d}
                """.formatted(fecha, pacienteId, medicoId);

        long citaId = crear("/citas", cita);

        // Segunda solicitud para el mismo medico, fecha y hora: debe rechazarse
        mockMvc.perform(post("/citas").contentType(MediaType.APPLICATION_JSON).content(cita))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        mockMvc.perform(get("/medicos/{id}/agenda", medicoId).param("fecha", fecha))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].hora").value("09:00"));

        // Cancelar libera el horario y conserva el historial
        mockMvc.perform(delete("/citas/{id}", citaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CANCELADA"));

        mockMvc.perform(post("/citas").contentType(MediaType.APPLICATION_JSON).content(cita))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/pacientes/{id}/citas", pacienteId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void rechazaPacienteConDatosInvalidos() throws Exception {
        mockMvc.perform(post("/pacientes").contentType(MediaType.APPLICATION_JSON).content("""
                        {"nombre":"","documento":"abc","telefono":"12","correo":"no-es-correo"}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles.documento").exists())
                .andExpect(jsonPath("$.detalles.correo").exists());
    }

    @Test
    void devuelve404ParaRecursoInexistente() throws Exception {
        mockMvc.perform(get("/medicos/{id}", 9999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("Medico con id 9999 no existe"));
    }

    @Test
    void publicaLaDocumentacionOpenApi() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("API Sur Salud - Gestion de citas medicas"));
    }

    private long crear(String ruta, String json) throws Exception {
        MvcResult resultado = mockMvc.perform(post(ruta).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode cuerpo = objectMapper.readTree(resultado.getResponse().getContentAsString());
        return cuerpo.get("id").asLong();
    }
}
