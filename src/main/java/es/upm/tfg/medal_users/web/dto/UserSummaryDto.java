package es.upm.tfg.medal_users.web.dto;

/**
 * Resumen de usuario para la tabla del dashboard.
 */
public class UserSummaryDto {

    public Long id;
    public String nombre;
    public String email;
    public String tipoAfiliacion;      // representado como texto
    public String fechaFinAfiliacion;  // también como texto (ej: "2025-06-30")
    public int serviciosActivos;

    public UserSummaryDto(Long id,
                          String nombre,
                          String email,
                          String tipoAfiliacion,
                          String fechaFinAfiliacion,
                          int serviciosActivos) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
        this.tipoAfiliacion = tipoAfiliacion;
        this.fechaFinAfiliacion = fechaFinAfiliacion;
        this.serviciosActivos = serviciosActivos;
    }
}
