# Sistema de Gestión de Reservas de Vuelos — Despegar Ecuador (JPA / Hibernate)

Proyecto desarrollado para el **Examen Práctico de Persistencia de Datos** (Universidad Politécnica Salesiana).

## Arquitectura y Entidades (5 Entidades Relacionadas)
1. **Cliente** (`clientes`): `@OneToMany` hacia `Reserva`.
2. **Aerolinea** (`aerolineas`): `@OneToMany` hacia `Vuelo`.
3. **Vuelo** (`vuelos`): `@ManyToOne` hacia `Aerolinea` y `@OneToMany` hacia `Reserva`.
4. **Reserva** (`reservas_vuelo`): Entidad principal del CRUD con `@ManyToOne` hacia `Cliente` y `Vuelo`, y `@OneToOne` hacia `PasajeroDetalle`.
5. **PasajeroDetalle** (`pasajero_detalles`): `@OneToOne` con `@JoinColumn` único hacia `Reserva`.

## Ejecución rápida con Maven (Java 17+)
```bash
mvn clean compile exec:java
```
