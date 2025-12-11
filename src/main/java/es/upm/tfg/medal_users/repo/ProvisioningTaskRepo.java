package es.upm.tfg.medal_users.repo;

import es.upm.tfg.medal_users.model.ProvisioningTask;
import es.upm.tfg.medal_users.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProvisioningTaskRepo extends JpaRepository<ProvisioningTask, Long> {
    List<ProvisioningTask> findTop10ByStatusOrderByCreatedAtAsc(TaskStatus status);
    List<ProvisioningTask> findTop20ByUserIdOrderByCreatedAtDesc(Long userId);
}
