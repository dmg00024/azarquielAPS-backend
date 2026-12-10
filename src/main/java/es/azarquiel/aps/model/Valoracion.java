package es.azarquiel.aps.model;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "valoracion",
        uniqueConstraints = @UniqueConstraint(name = "uk_valoracion_usuario_contenido",
                columnNames = {"usuario_id", "contenido_id"}))
public class Valoracion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false, foreignKey = @ForeignKey(name = "fk_valoracion_usuario"))
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contenido_id", nullable = false, foreignKey = @ForeignKey(name = "fk_valoracion_contenido"))
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Contenido contenido;

    @Column(nullable = false, check = @CheckConstraint(
            name = "ck_valoracion_puntuacion", constraint = "puntuacion between 1 and 5"))
    private byte puntuacion;

    @Column(name = "fecha_valoracion", nullable = false, columnDefinition = "datetime")
    private LocalDateTime fechaValoracion;

    protected Valoracion() {
    }

    public Valoracion(Usuario usuario, Contenido contenido, byte puntuacion, LocalDateTime fechaValoracion) {
        this.usuario = Objects.requireNonNull(usuario, "El usuario es obligatorio");
        this.contenido = Objects.requireNonNull(contenido, "El contenido es obligatorio");
        actualizarPuntuacion(puntuacion, fechaValoracion);
    }

    public void actualizarPuntuacion(byte puntuacion, LocalDateTime fechaValoracion) {
        if (puntuacion < 1 || puntuacion > 5) {
            throw new IllegalArgumentException("La puntuación debe estar entre 1 y 5.");
        }
        this.fechaValoracion = Objects.requireNonNull(fechaValoracion, "La fecha de valoración es obligatoria");
        this.puntuacion = puntuacion;
    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Contenido getContenido() {
        return contenido;
    }

    public byte getPuntuacion() {
        return puntuacion;
    }

    public LocalDateTime getFechaValoracion() {
        return fechaValoracion;
    }
}
