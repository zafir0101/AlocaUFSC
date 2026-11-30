package alocaufsc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jdbc.repository.config.EnableJdbcRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling // lembretes automáticos de eventos (EventReminderService)
@EnableJdbcRepositories
public class AlocaUfscApplication {

    public static void main(String[] args) {
        SpringApplication.run(AlocaUfscApplication.class, args);
    }
}
