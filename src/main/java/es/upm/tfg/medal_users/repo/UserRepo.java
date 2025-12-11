package es.upm.tfg.medal_users.repo;

import es.upm.tfg.medal_users.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepo extends JpaRepository<User, Long> {
    boolean existsByEmail(String email);
}
