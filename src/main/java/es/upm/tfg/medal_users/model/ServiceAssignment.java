package es.upm.tfg.medal_users.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "service_assignments",
       uniqueConstraints = @UniqueConstraint(name="uk_user_target", columnNames={"user_id","target"}))
public class ServiceAssignment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name="user_id")
    @JsonIgnore  
    private User user;

    @Enumerated(EnumType.STRING)
    private ServiceTarget target;

    /** Estado actual aplicado en el servicio (simulado por ahora). */
    private boolean granted = false;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist void prePersist() {
        createdAt = LocalDateTime.now(); updatedAt = createdAt;
    }
    @PreUpdate  void preUpdate()  {
        updatedAt = LocalDateTime.now();
    }

    // getters/setters
    public Long getId() { return id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public ServiceTarget getTarget() { return target; }
    public void setTarget(ServiceTarget target) { this.target = target; }
    public boolean isGranted() { return granted; }
    public void setGranted(boolean granted) { this.granted = granted; }
    public LocalDateTime getCreatedAt(){return createdAt;}
    public LocalDateTime getUpdatedAt(){return updatedAt;}
}
