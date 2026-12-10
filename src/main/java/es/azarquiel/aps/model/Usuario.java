package es.azarquiel.aps.model;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.Collate;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "usuario", check = @CheckConstraint(
        name = "ck_usuario_cliente_plan", constraint = "rol = 'ADMINISTRADOR' OR plan_id IS NOT NULL"))
public class Usuario {

    public enum Rol {
        CLIENTE, ADMINISTRADOR
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(name = "fecha_registro", nullable = false, columnDefinition = "datetime")
    private LocalDateTime fechaRegistro;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Collate("utf8mb4_0900_bin")
    @Column(nullable = false, length = 20)
    private Rol rol;

    @Column(nullable = false, columnDefinition = "boolean")
    private boolean activo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", foreignKey = @ForeignKey(name = "fk_usuario_plan"))
    private Plan plan;

    protected Usuario() {
    }

    public Usuario(String nombre, String email, String passwordHash, LocalDateTime fechaRegistro,
                   Rol rol, boolean activo, Plan plan) {
        setNombre(nombre);
        setEmail(email);
        setPasswordHash(passwordHash);
        this.fechaRegistro = Objects.requireNonNull(fechaRegistro, "La fecha de registro es obligatoria");
        cambiarRolYPlan(rol, plan);
        this.activo = activo;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = Objects.requireNonNull(nombre, "El nombre del usuario es obligatorio");
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = Objects.requireNonNull(email, "El email es obligatorio");
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = Objects.requireNonNull(passwordHash, "El hash de contraseña es obligatorio");
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public Rol getRol() {
        return rol;
    }

    public Plan getPlan() {
        return plan;
    }

    public void cambiarRolYPlan(Rol rol, Plan plan) {
        Objects.requireNonNull(rol, "El rol es obligatorio");
        if (rol == Rol.CLIENTE && plan == null) {
            throw new IllegalArgumentException("Cada cliente debe tener un plan contratado");
        }
        this.rol = rol;
        this.plan = plan;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
