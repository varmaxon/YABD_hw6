package ru.bmstu.yabd.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.bmstu.yabd.model.Customer;
import ru.bmstu.yabd.model.OrderEvent;
import ru.bmstu.yabd.producer.OrderProducer;

import java.util.Map;

// TODO 13: Добавьте @RestController и @RequestMapping("/api")
@RequiredArgsConstructor
public class OrderController {

    private final OrderProducer producer;

    // TODO 14: Создайте два метода:
    //   @PostMapping("/orders") createOrder(@RequestBody OrderEvent event, @RequestParam String customerId)
    //   @PostMapping("/customers") createCustomer(@RequestBody Customer customer)
}
