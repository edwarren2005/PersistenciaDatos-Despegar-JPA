package ec.despegar.reservas.servicio;

import ec.despegar.reservas.modelo.*;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class ReservaService {
    private static final EntityManagerFactory emf = Persistence.createEntityManagerFactory("DespegarPU");

    public void inicializarDatosBase() {
        EntityManager em = emf.createEntityManager();
        try {
            Long totalClientes = em.createQuery("SELECT COUNT(c) FROM Cliente c", Long.class).getSingleResult();
            if (totalClientes > 0) return;

            em.getTransaction().begin();

            Cliente c1 = new Cliente("0104589632", "Edmundo Zea", "edmundo.zea@correo.com", "0991234567");
            Cliente c2 = new Cliente("0918273645", "Ana Torres", "ana.torres@correo.com", "0987654321");
            Cliente c3 = new Cliente("1712345678", "Carlos Mendoza", "carlos.m@empresa.ec", "0975558899");
            em.persist(c1);
            em.persist(c2);
            em.persist(c3);

            Aerolinea a1 = new Aerolinea("LA", "LATAM Airlines Ecuador", "Ecuador");
            Aerolinea a2 = new Aerolinea("AV", "Avianca Ecuador", "Colombia");
            Aerolinea a3 = new Aerolinea("CM", "Copa Airlines", "Panamá");
            em.persist(a1);
            em.persist(a2);
            em.persist(a3);

            Vuelo v1 = new Vuelo("LA-1442", "Quito (UIO)", "Miami (MIA)", LocalDate.of(2026, 12, 15), new BigDecimal("420.00"), 45, a1);
            Vuelo v2 = new Vuelo("AV-8390", "Guayaquil (GYE)", "Bogotá (BOG)", LocalDate.of(2026, 12, 18), new BigDecimal("215.50"), 30, a2);
            Vuelo v3 = new Vuelo("CM-0214", "Quito (UIO)", "Ciudad de Panamá (PTY)", LocalDate.of(2026, 12, 20), new BigDecimal("310.00"), 22, a3);
            Vuelo v4 = new Vuelo("LA-1380", "Cuenca (CUE)", "Quito (UIO)", LocalDate.of(2026, 12, 10), new BigDecimal("98.00"), 12, a1);
            em.persist(v1);
            em.persist(v2);
            em.persist(v3);
            em.persist(v4);

            Reserva r1 = new Reserva("DSP-1001", LocalDate.of(2026, 11, 1), 2, new BigDecimal("840.00"), "EMITIDA", c1, v1);
            r1.setDetalleEquipaje(new PasajeroDetalle("Bodega 23kg", "12A", true));

            Reserva r2 = new Reserva("DSP-1002", LocalDate.of(2026, 11, 5), 1, new BigDecimal("215.50"), "EMITIDA", c2, v2);
            r2.setDetalleEquipaje(new PasajeroDetalle("Equipaje de Mano", "8F", false));

            Reserva r3 = new Reserva("DSP-1003", LocalDate.of(2026, 11, 10), 3, new BigDecimal("930.00"), "REPROGRAMADA", c3, v3);
            r3.setDetalleEquipaje(new PasajeroDetalle("Full + Maleta", "4C", true));

            Reserva r4 = new Reserva("DSP-1004", LocalDate.of(2026, 11, 12), 1, new BigDecimal("98.00"), "EMITIDA", c1, v4);
            r4.setDetalleEquipaje(new PasajeroDetalle("Equipaje de Mano", "15D", false));

            Reserva r5 = new Reserva("DSP-1005", LocalDate.of(2026, 11, 15), 2, new BigDecimal("431.00"), "CANCELADA", c2, v2);
            r5.setDetalleEquipaje(new PasajeroDetalle("Bodega 23kg", "19B", true));

            em.persist(r1);
            em.persist(r2);
            em.persist(r3);
            em.persist(r4);
            em.persist(r5);

            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public void crearReserva(String codigo, Long clienteId, Long vueloId, int boletos, String estado,
                             String equipaje, String asiento, boolean seguro) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Cliente cliente = em.find(Cliente.class, clienteId);
            Vuelo vuelo = em.find(Vuelo.class, vueloId);
            if (cliente == null || vuelo == null) {
                throw new IllegalArgumentException("Cliente o vuelo no encontrado.");
            }
            BigDecimal total = vuelo.getTarifaBase().multiply(BigDecimal.valueOf(boletos));
            Reserva nueva = new Reserva(codigo.trim().toUpperCase(), LocalDate.now(), boletos, total, estado, cliente, vuelo);
            nueva.setDetalleEquipaje(new PasajeroDetalle(equipaje, asiento, seguro));
            em.persist(nueva);
            em.getTransaction().commit();
        } catch (Exception ex) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw ex;
        } finally {
            em.close();
        }
    }

    public List<Reserva> listarReservas() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT r FROM Reserva r ORDER BY r.id ASC", Reserva.class).getResultList();
        } finally {
            em.close();
        }
    }

    public void actualizarReserva(Long idReserva, int nuevosBoletos, String nuevoEstado, String nuevoEquipaje) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Reserva r = em.find(Reserva.class, idReserva);
            if (r != null) {
                r.setCantidadBoletos(nuevosBoletos);
                r.setEstado(nuevoEstado);
                r.setMontoTotal(r.getVuelo().getTarifaBase().multiply(BigDecimal.valueOf(nuevosBoletos)));
                if (r.getDetalleEquipaje() != null) {
                    r.getDetalleEquipaje().setTipoEquipaje(nuevoEquipaje);
                }
            }
            em.getTransaction().commit();
        } catch (Exception ex) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw ex;
        } finally {
            em.close();
        }
    }

    public void eliminarReserva(Long idReserva) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Reserva r = em.find(Reserva.class, idReserva);
            if (r != null) {
                em.remove(r);
            }
            em.getTransaction().commit();
        } catch (Exception ex) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw ex;
        } finally {
            em.close();
        }
    }

    public List<Cliente> listarClientes() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT c FROM Cliente c ORDER BY c.nombreCompleto", Cliente.class).getResultList();
        } finally {
            em.close();
        }
    }

    public List<Vuelo> listarVuelos() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT v FROM Vuelo v ORDER BY v.numeroVuelo", Vuelo.class).getResultList();
        } finally {
            em.close();
        }
    }

    public List<Reserva> jpqlReservasPorEstado(String estado) {
        EntityManager em = emf.createEntityManager();
        try {
            String jpql = "SELECT r FROM Reserva r WHERE r.estado = :estadoParam ORDER BY r.fechaReserva DESC";
            return em.createQuery(jpql, Reserva.class)
                    .setParameter("estadoParam", estado)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Reserva> jpqlReservasMontoMayorA(BigDecimal montoMinimo) {
        EntityManager em = emf.createEntityManager();
        try {
            String jpql = "SELECT r FROM Reserva r WHERE r.montoTotal >= :montoMin ORDER BY r.montoTotal DESC";
            return em.createQuery(jpql, Reserva.class)
                    .setParameter("montoMin", montoMinimo)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Reserva> jpqlReservasPorAerolinea(String codigoIata) {
        EntityManager em = emf.createEntityManager();
        try {
            String jpql = "SELECT r FROM Reserva r WHERE UPPER(r.vuelo.aerolinea.codigoIata) = :iata ORDER BY r.vuelo.fechaSalida ASC";
            return em.createQuery(jpql, Reserva.class)
                    .setParameter("iata", codigoIata.trim().toUpperCase())
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Reserva> jpqlConsultaAvanzada(String textoFiltro, String campoOrden, String direccion,
                                              int pagina, int tamanoPagina) {
        EntityManager em = emf.createEntityManager();
        try {
            String ordenSeguro = "r.montoTotal";
            if ("Fecha".equalsIgnoreCase(campoOrden)) ordenSeguro = "r.fechaReserva";
            else if ("Codigo".equalsIgnoreCase(campoOrden)) ordenSeguro = "r.codigoReserva";
            else if ("Cliente".equalsIgnoreCase(campoOrden)) ordenSeguro = "r.cliente.nombreCompleto";

            String dirSegura = "DESC".equalsIgnoreCase(direccion) ? "DESC" : "ASC";

            String jpql = "SELECT r FROM Reserva r " +
                          "WHERE LOWER(r.codigoReserva) LIKE :filtro " +
                          "   OR LOWER(r.cliente.nombreCompleto) LIKE :filtro " +
                          "   OR LOWER(r.vuelo.destino) LIKE :filtro " +
                          "ORDER BY " + ordenSeguro + " " + dirSegura;

            TypedQuery<Reserva> query = em.createQuery(jpql, Reserva.class);
            query.setParameter("filtro", "%" + (textoFiltro == null ? "" : textoFiltro.trim().toLowerCase()) + "%");
            query.setFirstResult(pagina * tamanoPagina);
            query.setMaxResults(tamanoPagina);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public long contarConsultaAvanzada(String textoFiltro) {
        EntityManager em = emf.createEntityManager();
        try {
            String jpql = "SELECT COUNT(r) FROM Reserva r " +
                          "WHERE LOWER(r.codigoReserva) LIKE :filtro " +
                          "   OR LOWER(r.cliente.nombreCompleto) LIKE :filtro " +
                          "   OR LOWER(r.vuelo.destino) LIKE :filtro";
            return em.createQuery(jpql, Long.class)
                    .setParameter("filtro", "%" + (textoFiltro == null ? "" : textoFiltro.trim().toLowerCase()) + "%")
                    .getSingleResult();
        } finally {
            em.close();
        }
    }

    public static void cerrarFactory() {
        if (emf.isOpen()) emf.close();
    }
}
