package ies.puesto.talleres.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "talleres")
public class TallerEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(nullable = false, length = 60)
    private String categoria;

    @Column(name = "precio_centimos", nullable = false)
    private int precioCentimos;

    @Column(name = "min_participantes", nullable = false)
    private int minParticipantes;

    @Column(name = "max_participantes", nullable = false)
    private int maxParticipantes;

    @Column(name = "duracion_minutos", nullable = false)
    private int duracionMinutos;

    protected TallerEntity() {
    }

    public TallerEntity(String nombre, String categoria, int precioCentimos,
                        int minParticipantes, int maxParticipantes, int duracionMinutos) {
        this.nombre = nombre;
        this.categoria = categoria;
        this.precioCentimos = precioCentimos;
        this.minParticipantes = minParticipantes;
        this.maxParticipantes = maxParticipantes;
        this.duracionMinutos = duracionMinutos;
    }

    public void actualizarDatos(String nombre, String categoria, int precioCentimos,
                                int minParticipantes, int maxParticipantes, int duracionMinutos) {
        this.nombre = nombre;
        this.categoria = categoria;
        this.precioCentimos = precioCentimos;
        this.minParticipantes = minParticipantes;
        this.maxParticipantes = maxParticipantes;
        this.duracionMinutos = duracionMinutos;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public int getPrecioCentimos() {
        return precioCentimos;
    }

    public int getMinParticipantes() {
        return minParticipantes;
    }

    public int getMaxParticipantes() {
        return maxParticipantes;
    }

    public int getDuracionMinutos() {
        return duracionMinutos;
    }
}
