package es.upm.tfg.medal_users.web.dto;

import es.upm.tfg.medal_users.model.ServiceTarget;
import java.time.LocalDateTime;

public class ServiceAssignmentDto {
    public Long id;
    public Long userId;
    public ServiceTarget target;
    public boolean granted;
    public LocalDateTime createdAt;
    public LocalDateTime updatedAt;

    public ServiceAssignmentDto(Long id, Long userId, ServiceTarget target, boolean granted,
                                LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.userId = userId;
        this.target = target;
        this.granted = granted;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
}
