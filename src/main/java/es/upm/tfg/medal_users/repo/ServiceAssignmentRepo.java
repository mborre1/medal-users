package es.upm.tfg.medal_users.repo;

import es.upm.tfg.medal_users.model.ServiceAssignment;
import es.upm.tfg.medal_users.model.ServiceTarget;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ServiceAssignmentRepo extends JpaRepository<ServiceAssignment, Long> {
    List<ServiceAssignment> findByUserIdAndGrantedTrue(Long userId);
    Optional<ServiceAssignment> findByUserIdAndTarget(Long userId, ServiceTarget target);
    boolean existsByUserIdAndTargetAndGrantedTrue(Long userId, ServiceTarget target);
}
