package es.upm.tfg.medal_users.web;

import es.upm.tfg.medal_users.model.User;
import es.upm.tfg.medal_users.model.Affiliation;
import es.upm.tfg.medal_users.web.dto.UserDto;
import es.upm.tfg.medal_users.web.dto.AffiliationDto;

public class Mapper {

    public static UserDto toDto(User u) {
        UserDto d = new UserDto();
        d.id = u.getId();
        d.nombre = u.getNombre();
        d.email = u.getEmail();
        d.docId = u.getDocId();
        d.activo = u.isActivo();
        d.createdAt = u.getCreatedAt();
        return d;
    }

   public static AffiliationDto toDto(Affiliation a) {
    AffiliationDto d = new AffiliationDto();
    d.id = a.getId();
    d.userId = a.getUser().getId();
    d.tipo = a.getTipo();
    d.startDate = a.getStartDate(); // LocalDate
    d.endDate = a.getEndDate();     // LocalDate
    d.estado = a.getEstado();
    return d;
}
}
