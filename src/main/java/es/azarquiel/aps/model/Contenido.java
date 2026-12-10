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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "contenido", check = @CheckConstraint(
        name = "ck_contenido_duracion",
        constraint = "duracion_minutos IS NULL OR duracion_minutos > 0"))
public class Contenido {

    public enum Tipo {
        PELICULA, SERIE, DOCUMENTAL, DEPORTE, CONCIERTO, EVENTO
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String titulo;

    @Column(columnDefinition = "text")
    private String sinopsis;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Collate("utf8mb4_0900_bin")
    @Column(nullable = false, length = 30)
    private Tipo tipo;

    @Column(name = "imagen_url", length = 500)
    private String imagenUrl;

    @Column(name = "fecha_estreno")
    private LocalDate fechaEstreno;

    @Column(name = "fecha_emision", columnDefinition = "datetime")
    private LocalDateTime fechaEmision;

    @Column(name = "duracion_minutos")
    private Integer duracionMinutos;

    @Column(nullable = false, columnDefinition = "boolean")
    private boolean disponible;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_contenido_categoria"))
    private Categoria categoria;

    protected Contenido() {
    }

    public Contenido(String titulo, Tipo tipo, boolean disponible, Categoria categoria) {
        this.titulo = Objects.requireNonNull(titulo, "El título es obligatorio");
        this.tipo = Objects.requireNonNull(tipo, "El tipo es obligatorio");
        this.disponible = disponible;
        this.categoria = Objects.requireNonNull(categoria, "La categoría es obligatoria");
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = Objects.requireNonNull(titulo, "El título es obligatorio");
    }

    public String getSinopsis() {
        return sinopsis;
    }

    public void setSinopsis(String sinopsis) {
        this.sinopsis = sinopsis;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public void setTipo(Tipo tipo) {
        this.tipo = Objects.requireNonNull(tipo, "El tipo es obligatorio");
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }

    public LocalDate getFechaEstreno() {
        return fechaEstreno;
    }

    public void setFechaEstreno(LocalDate fechaEstreno) {
        this.fechaEstreno = fechaEstreno;
    }

    public LocalDateTime getFechaEmision() {
        return fechaEmision;
    }

    public void setFechaEmision(LocalDateTime fechaEmision) {
        this.fechaEmision = fechaEmision;
    }

    public Integer getDuracionMinutos() {
        return duracionMinutos;
    }

    public void setDuracionMinutos(Integer duracionMinutos) {
        if (duracionMinutos != null && duracionMinutos <= 0) {
            throw new IllegalArgumentException("La duración debe ser positiva");
        }
        this.duracionMinutos = duracionMinutos;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = Objects.requireNonNull(categoria, "La categoría es obligatoria");
    }
}
