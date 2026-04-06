package ru.bmstu.yabd.producer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import ru.bmstu.yabd.model.OrderEvent;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void sendOrder(OrderEvent event, String customerId) {
        // TODO 11: Отправьте event в топик "orders" с ключом customerId
        //          kafkaTemplate.send("orders", customerId, event)
    
        log.info("Sending order: {} for customer: {}", event.orderId(), customerId);
        // Ключ customerId (имено по этому ключу будет работать join с KTable)
        kafkaTemplate.send("orders", customerId, event);

    }

    public void sendCustomer(String customerId, Object customer) {
        // TODO 12: Отправьте customer в топик "customers" с ключом customerId
        //          kafkaTemplate.send("customers", customerId, customer)
        
        log.info("Sending customer: {}", customerId);
        // Ключ customerId (по нему KTable хранит запись о клиенте)
        kafkaTemplate.send("customers", customerId, customer);
    }
}
