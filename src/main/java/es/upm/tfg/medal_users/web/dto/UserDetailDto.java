package es.upm.tfg.medal_users.web.dto;

import java.util.List;

/**
 * Resumen detallado de un usuario:
 * - Datos básicos
 * - Afiliaciones
 * - Asignaciones de servicios
 * - Tareas recientes
 */
public class UserDetailDto {

    public UserBasicDto user;
    public List<AffiliationDto> affiliations;
    public List<ServiceAssignmentDto> assignments;
    public List<TaskDto> recentTasks;

    public UserDetailDto(UserBasicDto user,
                         List<AffiliationDto> affiliations,
                         List<ServiceAssignmentDto> assignments,
                         List<TaskDto> recentTasks) {
        this.user = user;
        this.affiliations = affiliations;
        this.assignments = assignments;
        this.recentTasks = recentTasks;
    }

    public static class UserBasicDto {
        public Long id;
        public String nombre;
        public String email;
        public String docId;

        public UserBasicDto(Long id, String nombre, String email, String docId) {
            this.id = id;
            this.nombre = nombre;
            this.email = email;
            this.docId = docId;
        }
    }
}
