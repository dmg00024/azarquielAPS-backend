package es.azarquiel.aps.model;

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
@Table(name = "favorito", uniqueConstraints = @UniqueConstraint(
        name = "uk_favorito_usuario_contenido", columnNames = {"usuario_id", "contenido_id"}))
public class Favorito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false, foreignKey = @ForeignKey(name = "fk_favorito_usuario"))
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contenido_id", nullable = false, foreignKey = @ForeignKey(name = "fk_favorito_contenido"))
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Contenido contenido;

    @Column(name = "fecha_incorporacion", nullable = false, columnDefinition = "datetime")
    private LocalDateTime fechaIncorporacion;

    protected Favorito() {
    }

    public Favorito(Usuario usuario, Contenido contenido, LocalDateTime fechaIncorporacion) {
        this.usuario = Objects.requireNonNull(usuario, "El usuario es obligatorio");
        this.contenido = Objects.requireNonNull(contenido, "El contenido es obligatorio");
        this.fechaIncorporacion = Objects.requireNonNull(fechaIncorporacion, "La fecha de incorporación es obligatoria");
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

    public LocalDateTime getFechaIncorporacion() {
        return fechaIncorporacion;
    }
}
