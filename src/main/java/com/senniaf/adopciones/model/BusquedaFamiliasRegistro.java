package com.senniaf.adopciones.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * HU-08.4 (Sprint 10): cada busqueda de familias queda registrada.
 *
 * Guarda que se busco (criterios y orden), quien y cuando, y que encontro
 * (las solicitudes compatibles en el orden en que se mostraron). Asi se
 * puede responder despues "por que se propuso a esta familia y no a otra":
 * con los mismos datos de ese dia, no con los de hoy.
 *
 * Sin setters, igual que los eventos: una vez escrita no se modifica.
 */
@Entity
@Table(name = "busquedas_familias",
       indexes = @Index(name = "idx_busqueda_expediente", columnList = "expediente_id"))
public class BusquedaFamiliasRegistro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "expediente_id", nullable = false)
    private Expediente expediente;

    @Column(name = "edad_menor", nullable = false)
    private int edadMenor;

    /** Texto legible: "edad 7 · sexo F · hermanos · necesidades". */
    @Column(nullable = false, length = 400)
    private String criterios;

    /** ESPERA | CERCANIA */
    @Column(nullable = false, length = 20)
    private String orden;

    @Column(name = "familias_en_espera", nullable = false)
    private int familiasEnEspera;

    @Column(name = "total_compatibles", nullable = false)
    private int totalCompatibles;

    /** Numeros de solicitud compatibles, en el orden mostrado, separados por coma. */
    @Column(length = 4000)
    private String resultados;

    @Column(nullable = false, length = 60)
    private String usuario;

    @Column(nullable = false, length = 20)
    private String rol;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    protected BusquedaFamiliasRegistro() {
        // Requerido por JPA
    }

    public BusquedaFamiliasRegistro(Expediente expediente, int edadMenor, String criterios, String orden,
                                    int familiasEnEspera, int totalCompatibles, String resultados,
                                    String usuario, String rol) {
        this.expediente = expediente;
        this.edadMenor = edadMenor;
        this.criterios = criterios;
        this.orden = orden;
        this.familiasEnEspera = familiasEnEspera;
        this.totalCompatibles = totalCompatibles;
        this.resultados = resultados;
        this.usuario = usuario;
        this.rol = rol;
        this.fechaHora = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Expediente getExpediente() { return expediente; }
    public int getEdadMenor() { return edadMenor; }
    public String getCriterios() { return criterios; }
    public String getOrden() { return orden; }
    public int getFamiliasEnEspera() { return familiasEnEspera; }
    public int getTotalCompatibles() { return totalCompatibles; }
    public String getResultados() { return resultados; }
    public String getUsuario() { return usuario; }
    public String getRol() { return rol; }
    public LocalDateTime getFechaHora() { return fechaHora; }
}
