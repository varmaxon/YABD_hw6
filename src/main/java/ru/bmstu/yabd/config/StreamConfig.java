package ru.bmstu.yabd.config;

import org.springframework.context.annotation.Configuration;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.common.utils.Bytes;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.*;
import org.apache.kafka.streams.state.KeyValueStore;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.support.serializer.JsonSerde;
import ru.bmstu.yabd.model.Customer;
import ru.bmstu.yabd.model.EnrichedOrder;
import ru.bmstu.yabd.model.OrderEvent;

import java.util.Map;

@Configuration
public class StreamConfig {
    // TODO 7: Создайте @Bean метод ordersPipeline(StreamsBuilder builder)
    //         возвращающий KStream<String, OrderEvent>

    @Bean
    public KStream<String, OrderEvent> ordersPipeline(StreamsBuilder builder) {

        // Serde для каждой модели
        JsonSerde<OrderEvent> orderSerde = new JsonSerde<>(OrderEvent.class);
        orderSerde.configure(Map.of("spring.json.trusted.packages", "*"), false);

        JsonSerde<Customer> customerSerde = new JsonSerde<>(Customer.class);
        customerSerde.configure(Map.of("spring.json.trusted.packages", "*"), false);

        JsonSerde<EnrichedOrder> enrichedSerde = new JsonSerde<>(EnrichedOrder.class);
        enrichedSerde.configure(Map.of("spring.json.trusted.packages", "*"), false);


        // TODO 8: Внутри метода — создайте KStream из "orders" и агрегируйте count по product
        //         в state store "product-counts" с Materialized.as("product-counts")

        KStream<String, OrderEvent> orders = builder.stream(
            "orders",
            Consumed.with(Serdes.String(), orderSerde)
        );

        orders
            .filter((key, order) -> order != null && order.price() > 0)
            .groupBy(
                (key, order) -> order.product(),
                Grouped.with(Serdes.String(), orderSerde)
            )
            .count(Materialized
                .<String, Long, KeyValueStore<Bytes, byte[]>>as("product-counts")
                .withKeySerde(Serdes.String())
                .withValueSerde(Serdes.Long()));

        // TODO 9: Создайте KTable из "customers" (builder.table("customers", ...))

        KTable<String, Customer> customers = builder.table(
            "customers",
            Consumed.with(Serdes.String(), customerSerde)
        );

        // TODO 10: Сделайте join orders с customers:
        //          orders.join(customers, (order, customer) -> new EnrichedOrder(...))
        //          и отправьте результат в "enriched-orders"

        orders.join(
            customers,
            (order, customer) -> new EnrichedOrder(
                order.orderId(),
                order.product(),
                order.quantity(),
                order.price(),
                customer.name()   // берём имя из таблицы клиентов
            ),
            Joined.with(Serdes.String(), orderSerde, customerSerde)
        )
        .to("enriched-orders", Produced.with(Serdes.String(), enrichedSerde));

        return orders;
    }

}
