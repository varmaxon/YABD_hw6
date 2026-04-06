package ru.bmstu.yabd;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafkaStreams;

// TODO 17: Добавьте @EnableKafkaStreams

@SpringBootApplication
@EnableKafkaStreams
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
