package com.example.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/**
 * Equivalente a la entidad Room "mediciones".
 * pruebaUuid apunta al uuid de la prueba (no al id autoincremental),
 * de modo que el telefono y el servidor pueden sincronizar sin conflictos.
 */
@Entity
@Table(
        name = "mediciones",
        indexes = @Index(name = "idx_mediciones_prueba_uuid", columnList = "prueba_uuid")
)
public class Medicion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 36)
    private String uuid;

    @NotBlank(message = "La prueba es obligatoria")
    @Column(name = "prueba_uuid", nullable = false, length = 36)
    private String pruebaUuid;

    @NotBlank(message = "El tipo de medicion es obligatorio")
    @Column(nullable = false)
    private String tipo;

    @NotNull(message = "El valor es obligatorio")
    @Column(nullable = false)
    private Double valor;

    @NotBlank(message = "La unidad es obligatoria")
    @Column(nullable = false)
    private String unidad;

    @Column(length = 2000, nullable = false)
    private String observaciones = "";

    @Column(name = "foto_ruta", length = 1000)
    private String fotoRuta;

    public Medicion() {}

    @PrePersist
    private void completarCampos() {
        if (uuid == null || uuid.isBlank()) {
            uuid = UUID.randomUUID().toString();
        }
        if (observaciones == null) observaciones = "";
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getUuid() { return uuid; }
    public void setUuid(String uuid) { this.uuid = uuid; }

    public String getPruebaUuid() { return pruebaUuid; }
    public void setPruebaUuid(String pruebaUuid) { this.pruebaUuid = pruebaUuid; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public Double getValor() { return valor; }
    public void setValor(Double valor) { this.valor = valor; }

    public String getUnidad() { return unidad; }
    public void setUnidad(String unidad) { this.unidad = unidad; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public String getFotoRuta() { return fotoRuta; }
    public void setFotoRuta(String fotoRuta) { this.fotoRuta = fotoRuta; }
}
