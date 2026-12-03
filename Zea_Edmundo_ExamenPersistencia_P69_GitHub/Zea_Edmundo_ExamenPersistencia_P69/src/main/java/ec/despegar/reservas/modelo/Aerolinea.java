package ec.despegar.reservas.modelo;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "aerolineas")
public class Aerolinea {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_iata", nullable = false, unique = true, length = 5)
    private String codigoIata;

    @Column(nullable = false, length = 80)
    private String nombre;

    @Column(name = "pais_origen", nullable = false, length = 50)
    private String paisOrigen;

    @OneToMany(mappedBy = "aerolinea", fetch = FetchType.LAZY)
    private List<Vuelo> vuelos = new ArrayList<>();

    public Aerolinea() {}

    public Aerolinea(String codigoIata, String nombre, String paisOrigen) {
        this.codigoIata = codigoIata;
        this.nombre = nombre;
        this.paisOrigen = paisOrigen;
    }

    public Long getId() { return id; }
    public String getCodigoIata() { return codigoIata; }
    public void setCodigoIata(String codigoIata) { this.codigoIata = codigoIata; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getPaisOrigen() { return paisOrigen; }
    public void setPaisOrigen(String paisOrigen) { this.paisOrigen = paisOrigen; }
    public List<Vuelo> getVuelos() { return vuelos; }

    @Override
    public String toString() {
        return nombre + " [" + codigoIata + "]";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Aerolinea)) return false;
        Aerolinea that = (Aerolinea) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
