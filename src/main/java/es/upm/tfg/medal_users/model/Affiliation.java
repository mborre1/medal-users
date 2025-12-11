package es.upm.tfg.medal_users.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

@Entity
@Table(name = "affiliations")
public class Affiliation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Muchas afiliaciones pueden pertenecer a un mismo usuario
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    private String tipo; // BECARIO, COLABORADOR, etc.

    @NotNull
    private LocalDate startDate;

    @NotNull
    private LocalDate endDate;

    // ACTIVA, PENDIENTE_BAJA, CADUCADA
    private String estado = "ACTIVA";

    // Getters y setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
