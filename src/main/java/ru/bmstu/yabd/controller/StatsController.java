package ru.bmstu.yabd.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.config.StreamsBuilderFactoryBean;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

// TODO 15: Добавьте @RestController и @RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final StreamsBuilderFactoryBean factoryBean;

    // TODO 16: Создайте два метода:
    //   @GetMapping("/{product}") getProductCount(@PathVariable String product)
    //     — получите ReadOnlyKeyValueStore из factoryBean.getKafkaStreams()
    //       .store(StoreQueryParameters.fromNameAndType("product-counts", QueryableStoreTypes.keyValueStore()))
    //     — верните Map.of("product", product, "count", count != null ? count : 0L)
    //   @GetMapping getAllCounts()
    //     — итерируйте по store.all() и соберите все значения в Map<String, Long>
}
