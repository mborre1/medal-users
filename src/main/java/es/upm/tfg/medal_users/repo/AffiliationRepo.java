package es.upm.tfg.medal_users.repo;

import es.upm.tfg.medal_users.model.Affiliation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface AffiliationRepo extends JpaRepository<Affiliation, Long> {
    List<Affiliation> findByEndDate(LocalDate date);
    List<Affiliation> findByEndDateBefore(LocalDate date);
    List<Affiliation> findByUserId(Long userId);
}
