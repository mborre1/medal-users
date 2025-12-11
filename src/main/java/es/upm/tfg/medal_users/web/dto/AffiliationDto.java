package es.upm.tfg.medal_users.web.dto;

import java.time.LocalDate;

public class AffiliationDto {
    public Long id;
    public Long userId;
    public String tipo;
    public LocalDate startDate;
    public LocalDate endDate;
    public String estado;

    public AffiliationDto() {} // ← constructor vacío para Mapper

    public AffiliationDto(Long id, Long userId, String tipo,
                          LocalDate startDate, LocalDate endDate, String estado) {
        this.id = id;
        this.userId = userId;
        this.tipo = tipo;
        this.startDate = startDate;
        this.endDate = endDate;
        this.estado = estado;
    }
}
