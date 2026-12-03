package ec.despegar.reservas.modelo;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "pasajero_detalles")
public class PasajeroDetalle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tipo_equipaje", nullable = false, length = 40)
    private String tipoEquipaje;

    @Column(name = "asiento_preferido", length = 10)
    private String asientoPreferido;

    @Column(name = "seguro_viaje", nullable = false)
    private Boolean seguroViaje;

    @OneToOne
    @JoinColumn(name = "reserva_id", nullable = false, unique = true)
    private Reserva reserva;

    public PasajeroDetalle() {}

    public PasajeroDetalle(String tipoEquipaje, String asientoPreferido, Boolean seguroViaje) {
        this.tipoEquipaje = tipoEquipaje;
        this.asientoPreferido = asientoPreferido;
        this.seguroViaje = seguroViaje;
    }

    public Long getId() { return id; }
    public String getTipoEquipaje() { return tipoEquipaje; }
    public void setTipoEquipaje(String tipoEquipaje) { this.tipoEquipaje = tipoEquipaje; }
    public String getAsientoPreferido() { return asientoPreferido; }
    public void setAsientoPreferido(String asientoPreferido) { this.asientoPreferido = asientoPreferido; }
    public Boolean getSeguroViaje() { return seguroViaje; }
    public void setSeguroViaje(Boolean seguroViaje) { this.seguroViaje = seguroViaje; }
    public Reserva getReserva() { return reserva; }
    public void setReserva(Reserva reserva) { this.reserva = reserva; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PasajeroDetalle)) return false;
        PasajeroDetalle that = (PasajeroDetalle) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
