package ru.bmstu.yabd.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.config.StreamsBuilderFactoryBean;
import org.springframework.web.bind.annotation.*;
import org.apache.kafka.streams.StoreQueryParameters;
import org.apache.kafka.streams.state.QueryableStoreTypes;
import org.apache.kafka.streams.state.ReadOnlyKeyValueStore;

import java.util.Map;
import java.util.HashMap;

// TODO 15: Добавьте @RestController и @RequestMapping("/api/stats")
@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final StreamsBuilderFactoryBean factoryBean;

    // TODO 16: Создайте два метода:
    //   @GetMapping("/{product}") getProductCount(@PathVariable String product)
    //     — получите ReadOnlyKeyValueStore из factoryBean.getKafkaStreams()
    //       .store(StoreQueryParameters.fromNameAndType("product-counts", QueryableStoreTypes.keyValueStore()))
    //     — верните Map.of("product", product, "count", count != null ? count : 0L)

    @GetMapping("/{product}")
    public Map<String, Object> getProductCount(@PathVariable String product) {
        ReadOnlyKeyValueStore<String, Long> store = factoryBean
            .getKafkaStreams()
            .store(StoreQueryParameters.fromNameAndType(
                "product-counts",
                QueryableStoreTypes.keyValueStore()
            ));
        Long count = store.get(product);
        return Map.of(
            "product", product,
            "count", count != null ? count : 0L
        );
    }

    //   @GetMapping getAllCounts()
    //     — итерируйте по store.all() и соберите все значения в Map<String, Long>

    @GetMapping
    public Map<String, Long> getAllCounts() {
        ReadOnlyKeyValueStore<String, Long> store = factoryBean
            .getKafkaStreams()
            .store(StoreQueryParameters.fromNameAndType(
                "product-counts",
                QueryableStoreTypes.keyValueStore()
            ));
        Map<String, Long> counts = new HashMap<>();
        try (var iterator = store.all()) {
            iterator.forEachRemaining(kv -> counts.put(kv.key, kv.value));
        }
        return counts;
    }

}
