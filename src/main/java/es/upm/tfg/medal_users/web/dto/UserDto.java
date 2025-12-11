package es.upm.tfg.medal_users.web.dto;

import java.time.LocalDateTime;

public class UserDto {
    public Long id;
    public String nombre;
    public String email;
    public String docId;
    public boolean activo;
    public LocalDateTime createdAt;
}
