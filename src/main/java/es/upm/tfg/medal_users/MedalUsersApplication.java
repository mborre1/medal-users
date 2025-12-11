package es.upm.tfg.medal_users;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MedalUsersApplication {
  public static void main(String[] args) {
    SpringApplication.run(MedalUsersApplication.class, args);
  }
}