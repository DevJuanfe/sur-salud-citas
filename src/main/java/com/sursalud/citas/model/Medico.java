package com.sursalud.citas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad JPA que representa a un medico de la clinica.
 * Ademas de los atributos del enunciado incluye la disponibilidad:
 * si esta activo y su franja diaria de atencion.
 */
@Entity
@Table(name = "medicos")
public class Medico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(nullable = false, length = 80)
    private String especialidad;

    @Column(nullable = false, length = 20)
    private String consultorio;

    /** Indica si el medico recibe nuevas citas. */
    @Column(nullable = false)
    private boolean activo = true;

    @Column(name = "hora_inicio_atencion", nullable = false)
    private LocalTime horaInicioAtencion;

    @Column(name = "hora_fin_atencion", nullable = false)
    private LocalTime horaFinAtencion;

    /** Relacion 1:N con Cita (lado inverso). Representa la agenda del medico. */
    @OneToMany(mappedBy = "medico")
    private List<Cita> citas = new ArrayList<>();

    protected Medico() {
        // Constructor requerido por JPA
    }

    public Medico(String nombre, String especialidad, String consultorio,
                  LocalTime horaInicioAtencion, LocalTime horaFinAtencion) {
        this.nombre = nombre;
        this.especialidad = especialidad;
        this.consultorio = consultorio;
        this.horaInicioAtencion = horaInicioAtencion;
        this.horaFinAtencion = horaFinAtencion;
        this.activo = true;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }

    public String getConsultorio() {
        return consultorio;
    }

    public void setConsultorio(String consultorio) {
        this.consultorio = consultorio;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public LocalTime getHoraInicioAtencion() {
        return horaInicioAtencion;
    }

    public void setHoraInicioAtencion(LocalTime horaInicioAtencion) {
        this.horaInicioAtencion = horaInicioAtencion;
    }

    public LocalTime getHoraFinAtencion() {
        return horaFinAtencion;
    }

    public void setHoraFinAtencion(LocalTime horaFinAtencion) {
        this.horaFinAtencion = horaFinAtencion;
    }

    public List<Cita> getCitas() {
        return citas;
    }
}
