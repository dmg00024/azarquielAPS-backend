package es.azarquiel.aps.model;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.Objects;

@Entity
@Table(name = "plan")
public class Plan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String nombre;

    @Column(name = "precio_mensual", nullable = false, precision = 6, scale = 2,
            check = @CheckConstraint(name = "ck_plan_precio_mensual", constraint = "precio_mensual >= 0"))
    private BigDecimal precioMensual;

    @Column(name = "incluye_deportes", nullable = false, columnDefinition = "boolean")
    private boolean incluyeDeportes;

    protected Plan() {
    }

    public Plan(String nombre, BigDecimal precioMensual, boolean incluyeDeportes) {
        setNombre(nombre);
        setPrecioMensual(precioMensual);
        this.incluyeDeportes = incluyeDeportes;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = Objects.requireNonNull(nombre, "El nombre del plan es obligatorio");
    }

    public BigDecimal getPrecioMensual() {
        return precioMensual;
    }

    public void setPrecioMensual(BigDecimal precioMensual) {
        Objects.requireNonNull(precioMensual, "El precio mensual es obligatorio");
        if (precioMensual.signum() < 0) {
            throw new IllegalArgumentException("El precio mensual debe ser mayor o igual que cero");
        }
        this.precioMensual = precioMensual;
    }

    public boolean isIncluyeDeportes() {
        return incluyeDeportes;
    }

    public void setIncluyeDeportes(boolean incluyeDeportes) {
        this.incluyeDeportes = incluyeDeportes;
    }
}
