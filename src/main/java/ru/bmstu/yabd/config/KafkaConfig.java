package ru.bmstu.yabd.config;

import org.springframework.context.annotation.Configuration;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    // TODO 4: Создайте @Bean ordersTopic() — TopicBuilder.name("orders").partitions(3).replicas(1).build()
    
    @Bean
    public NewTopic ordersTopic() {
        return TopicBuilder.name("orders").partitions(3).replicas(1).build();
    }

    // TODO 5: Создайте @Bean customersTopic() — TopicBuilder.name("customers").partitions(3).replicas(1).build()
    
    @Bean
    public NewTopic customersTopic() {
        return TopicBuilder.name("customers").partitions(3).replicas(1).build();
    }

    // TODO 6: Создайте @Bean enrichedOrdersTopic() — TopicBuilder.name("enriched-orders").partitions(3).replicas(1).build()

    @Bean
    public NewTopic enrichedOrdersTopic() {
        return TopicBuilder.name("enriched-orders").partitions(3).replicas(1).build();
    }
}
