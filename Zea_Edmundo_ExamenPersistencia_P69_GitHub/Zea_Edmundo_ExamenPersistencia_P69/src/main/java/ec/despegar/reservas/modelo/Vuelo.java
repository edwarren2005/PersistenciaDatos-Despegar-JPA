package ec.despegar.reservas.modelo;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "vuelos")
public class Vuelo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_vuelo", nullable = false, unique = true, length = 15)
    private String numeroVuelo;

    @Column(nullable = false, length = 60)
    private String origen;

    @Column(nullable = false, length = 60)
    private String destino;

    @Column(name = "fecha_salida", nullable = false)
    private LocalDate fechaSalida;

    @Column(name = "tarifa_base", nullable = false, precision = 10, scale = 2)
    private BigDecimal tarifaBase;

    @Column(name = "asientos_disponibles", nullable = false)
    private Integer asientosDisponibles;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "aerolinea_id", nullable = false)
    private Aerolinea aerolinea;

    @OneToMany(mappedBy = "vuelo", fetch = FetchType.LAZY)
    private List<Reserva> reservas = new ArrayList<>();

    public Vuelo() {}

    public Vuelo(String numeroVuelo, String origen, String destino, LocalDate fechaSalida,
                 BigDecimal tarifaBase, Integer asientosDisponibles, Aerolinea aerolinea) {
        this.numeroVuelo = numeroVuelo;
        this.origen = origen;
        this.destino = destino;
        this.fechaSalida = fechaSalida;
        this.tarifaBase = tarifaBase;
        this.asientosDisponibles = asientosDisponibles;
        this.aerolinea = aerolinea;
    }

    public Long getId() { return id; }
    public String getNumeroVuelo() { return numeroVuelo; }
    public void setNumeroVuelo(String numeroVuelo) { this.numeroVuelo = numeroVuelo; }
    public String getOrigen() { return origen; }
    public void setOrigen(String origen) { this.origen = origen; }
    public String getDestino() { return destino; }
    public void setDestino(String destino) { this.destino = destino; }
    public LocalDate getFechaSalida() { return fechaSalida; }
    public void setFechaSalida(LocalDate fechaSalida) { this.fechaSalida = fechaSalida; }
    public BigDecimal getTarifaBase() { return tarifaBase; }
    public void setTarifaBase(BigDecimal tarifaBase) { this.tarifaBase = tarifaBase; }
    public Integer getAsientosDisponibles() { return asientosDisponibles; }
    public void setAsientosDisponibles(Integer asientosDisponibles) { this.asientosDisponibles = asientosDisponibles; }
    public Aerolinea getAerolinea() { return aerolinea; }
    public void setAerolinea(Aerolinea aerolinea) { this.aerolinea = aerolinea; }

    @Override
    public String toString() {
        return numeroVuelo + ": " + origen + " -> " + destino + " ($" + tarifaBase + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Vuelo)) return false;
        Vuelo vuelo = (Vuelo) o;
        return Objects.equals(id, vuelo.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
