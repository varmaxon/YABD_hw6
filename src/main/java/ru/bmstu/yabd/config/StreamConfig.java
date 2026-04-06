package ru.bmstu.yabd.config;

import org.springframework.context.annotation.Configuration;

@Configuration
public class StreamConfig {
    // TODO 7: Создайте @Bean метод ordersPipeline(StreamsBuilder builder)
    //         возвращающий KStream<String, OrderEvent>

    // TODO 8: Внутри метода — создайте KStream из "orders" и агрегируйте count по product
    //         в state store "product-counts" с Materialized.as("product-counts")

    // TODO 9: Создайте KTable из "customers" (builder.table("customers", ...))

    // TODO 10: Сделайте join orders с customers:
    //          orders.join(customers, (order, customer) -> new EnrichedOrder(...))
    //          и отправьте результат в "enriched-orders"
}
