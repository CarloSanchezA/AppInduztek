package com.example.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

/**
 * Equivalente a la entidad Room "pruebas".
 * Las mediciones se relacionan por "uuid" (pruebaUuid en Medicion),
 * no por el id autoincremental, para que la sincronizacion funcione
 * entre el telefono y el servidor.
 */
@Entity
@Table(name = "pruebas")
public class Prueba {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 36)
    private String uuid;

    @NotBlank(message = "El cliente es obligatorio")
    @Column(nullable = false)
    private String cliente;

    @NotBlank(message = "La instalacion es obligatoria")
    @Column(nullable = false)
    private String instalacion;

    @NotBlank(message = "La ubicacion es obligatoria")
    @Column(nullable = false)
    private String ubicacion;

    @NotBlank(message = "La fecha es obligatoria")
    @Column(nullable = false)
    private String fecha;

    @NotBlank(message = "La hora es obligatoria")
    @Column(nullable = false)
    private String hora;

    @NotBlank(message = "El tecnico responsable es obligatorio")
    @Column(nullable = false)
    private String tecnicoResponsable;

    @NotBlank(message = "El tipo de equipo es obligatorio")
    @Column(nullable = false)
    private String tipoEquipo;

    @NotBlank(message = "El codigo de equipo es obligatorio")
    @Column(nullable = false)
    private String codigoEquipo;

    @Column(nullable = false)
    private String marcaEquipo = "";

    @Column(nullable = false)
    private String modeloEquipo = "";

    @Column(nullable = false)
    private String numeroSerieEquipo = "";

    @Column(length = 2000, nullable = false)
    private String observaciones = "";

    @Column(nullable = false)
    private String estado = "Pendiente";

    public Prueba() {}

    @PrePersist
    private void completarCampos() {
        if (uuid == null || uuid.isBlank()) {
            uuid = UUID.randomUUID().toString();
        }
        if (observaciones == null) observaciones = "";
        if (marcaEquipo == null) marcaEquipo = "";
        if (modeloEquipo == null) modeloEquipo = "";
        if (numeroSerieEquipo == null) numeroSerieEquipo = "";
        if (estado == null || estado.isBlank()) estado = "Pendiente";
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getUuid() { return uuid; }
    public void setUuid(String uuid) { this.uuid = uuid; }

    public String getCliente() { return cliente; }
    public void setCliente(String cliente) { this.cliente = cliente; }

    public String getInstalacion() { return instalacion; }
    public void setInstalacion(String instalacion) { this.instalacion = instalacion; }

    public String getUbicacion() { return ubicacion; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public String getHora() { return hora; }
    public void setHora(String hora) { this.hora = hora; }

    public String getTecnicoResponsable() { return tecnicoResponsable; }
    public void setTecnicoResponsable(String tecnicoResponsable) { this.tecnicoResponsable = tecnicoResponsable; }

    public String getTipoEquipo() { return tipoEquipo; }
    public void setTipoEquipo(String tipoEquipo) { this.tipoEquipo = tipoEquipo; }

    public String getCodigoEquipo() { return codigoEquipo; }
    public void setCodigoEquipo(String codigoEquipo) { this.codigoEquipo = codigoEquipo; }

    public String getMarcaEquipo() { return marcaEquipo; }
    public void setMarcaEquipo(String marcaEquipo) { this.marcaEquipo = marcaEquipo; }

    public String getModeloEquipo() { return modeloEquipo; }
    public void setModeloEquipo(String modeloEquipo) { this.modeloEquipo = modeloEquipo; }

    public String getNumeroSerieEquipo() { return numeroSerieEquipo; }
    public void setNumeroSerieEquipo(String numeroSerieEquipo) { this.numeroSerieEquipo = numeroSerieEquipo; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
