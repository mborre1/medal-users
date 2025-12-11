package es.upm.tfg.medal_users.web.dto;

import es.upm.tfg.medal_users.model.ServiceTarget;
import es.upm.tfg.medal_users.model.TaskStatus;
import es.upm.tfg.medal_users.model.TaskType;
import java.time.LocalDateTime;

public class TaskDto {
    public Long id;
    public ServiceTarget target;
    public TaskType operation;
    public TaskStatus status;
    public String errorMessage;
    public LocalDateTime createdAt;
    public LocalDateTime updatedAt;

    public TaskDto(Long id, ServiceTarget target, TaskType operation, TaskStatus status,
                   String errorMessage, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.target = target;
        this.operation = operation;
        this.status = status;
        this.errorMessage = errorMessage;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
}
