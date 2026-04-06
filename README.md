# seminar6-demo-broken

Сломанный Spring Boot + Kafka Streams проект для семинара 6. Инфраструктура готова — ваша задача дописать код моделей, конфигурации стримов, продюсера и контроллеров, чтобы pipeline `REST API → Kafka → KStream-KTable Join → Interactive Queries` заработал.

## Что внутри

```
src/main/java/ru/bmstu/yabd/
├── Application.java              ❌ нет @EnableKafkaStreams
├── model/
│   ├── OrderEvent.java           ❌ обычный класс — нужен record
│   ├── Customer.java             ❌ обычный класс — нужен record
│   └── EnrichedOrder.java        ❌ обычный класс — нужен record
├── config/
│   ├── KafkaConfig.java          ❌ нет @Bean-методов для топиков
│   └── StreamConfig.java         ❌ нет stream pipeline (KStream, KTable, join)
├── producer/
│   └── OrderProducer.java        ❌ методы не реализованы (throw)
└── controller/
    ├── OrderController.java      ❌ нет аннотаций класса, методы не реализованы
    └── StatsController.java      ❌ нет аннотаций класса, методы не реализованы
```

Конфигурация (`build.gradle`, `application.yml`, `docker-compose.yml`, `Dockerfile`) — полностью рабочая.

## Как запустить

```bash
# Запустить всё через Docker Compose
docker compose up --build

# Или только Kafka (приложение локально)
docker compose up kafka kafka-ui
./gradlew bootRun
```

Проверка после починки:

```bash
bash tests/curl-tests.sh

# Или вручную:
# 1. Создать клиента
curl -s -X POST http://localhost:8080/api/customers \
  -H "Content-Type: application/json" \
  -d '{"customerId":"C-001","name":"Иван Петров","email":"ivan@example.com"}'

# 2. Отправить заказ
curl -s -X POST "http://localhost:8080/api/orders?customerId=C-001" \
  -H "Content-Type: application/json" \
  -d '{"orderId":"ORD-001","product":"Laptop","quantity":1,"price":1299.99}'

# 3. Проверить Interactive Queries
curl -s http://localhost:8080/api/stats/Laptop
curl -s http://localhost:8080/api/stats
```

Kafka UI: http://localhost:8090

---

## Задания

### TODO 1 — OrderEvent record

**Файл:** `model/OrderEvent.java`

Замените обычный класс на Java record с четырьмя полями:

| Поле | Тип |
|------|-----|
| orderId | String |
| product | String |
| quantity | int |
| price | double |

---

### TODO 2 — Customer record

**Файл:** `model/Customer.java`

Замените обычный класс на Java record с тремя полями:

| Поле | Тип |
|------|-----|
| customerId | String |
| name | String |
| email | String |

---

### TODO 3 — EnrichedOrder record

**Файл:** `model/EnrichedOrder.java`

Замените обычный класс на Java record с пятью полями:

| Поле | Тип |
|------|-----|
| orderId | String |
| product | String |
| quantity | int |
| price | double |
| customerName | String |

---

### TODO 4 — KafkaConfig: топик orders

**Файл:** `config/KafkaConfig.java`

Добавьте `@Bean`-метод `ordersTopic()`, возвращающий `NewTopic`:
- name: `"orders"`
- partitions: `3`
- replicas: `1`

```java
@Bean
public NewTopic ordersTopic() {
    return TopicBuilder.name("orders").partitions(3).replicas(1).build();
}
```

---

### TODO 5 — KafkaConfig: топик customers

**Файл:** `config/KafkaConfig.java`

Аналогично TODO 4, добавьте `@Bean`-метод `customersTopic()` для топика `"customers"` (3 партиции, 1 реплика).

---

### TODO 6 — KafkaConfig: топик enriched-orders

**Файл:** `config/KafkaConfig.java`

Аналогично TODO 4, добавьте `@Bean`-метод `enrichedOrdersTopic()` для топика `"enriched-orders"` (3 партиции, 1 реплика).

---

### TODO 7 — StreamConfig: метод ordersPipeline

**Файл:** `config/StreamConfig.java`

Создайте `@Bean`-метод:
```java
@Bean
public KStream<String, OrderEvent> ordersPipeline(StreamsBuilder builder) { ... }
```

Внутри метода создайте `JsonSerde` для `OrderEvent`, `Customer` и `EnrichedOrder`:
```java
JsonSerde<OrderEvent> orderSerde = new JsonSerde<>(OrderEvent.class);
orderSerde.configure(Map.of("spring.json.trusted.packages", "*"), false);
```

---

### TODO 8 — StreamConfig: KStream + агрегация count

**Файл:** `config/StreamConfig.java`

Внутри `ordersPipeline`:
1. Создайте `KStream` из топика `"orders"`:
   ```java
   KStream<String, OrderEvent> orders = builder.stream("orders", Consumed.with(Serdes.String(), orderSerde));
   ```
2. Агрегируйте count по product в state store `"product-counts"`:
   ```java
   orders.filter((key, order) -> order != null && order.price() > 0)
         .groupBy((key, order) -> order.product(), Grouped.with(Serdes.String(), orderSerde))
         .count(Materialized.<String, Long, KeyValueStore<Bytes, byte[]>>as("product-counts")
             .withKeySerde(Serdes.String())
             .withValueSerde(Serdes.Long()));
   ```

---

### TODO 9 — StreamConfig: KTable customers

**Файл:** `config/StreamConfig.java`

Создайте `KTable` из топика `"customers"`:
```java
KTable<String, Customer> customers = builder.table(
    "customers", Consumed.with(Serdes.String(), customerSerde));
```

---

### TODO 10 — StreamConfig: KStream-KTable Join

**Файл:** `config/StreamConfig.java`

Сделайте join orders с customers и отправьте в `"enriched-orders"`:
```java
orders.join(customers,
        (order, customer) -> new EnrichedOrder(
            order.orderId(), order.product(), order.quantity(),
            order.price(), customer.name()),
        Joined.with(Serdes.String(), orderSerde, customerSerde))
      .to("enriched-orders", Produced.with(Serdes.String(), enrichedSerde));
```

> Ключ сообщения в `orders` — это `customerId`, поэтому join работает по ключу.

---

### TODO 11 — OrderProducer.sendOrder()

**Файл:** `producer/OrderProducer.java`

Реализуйте отправку заказа в Kafka:
1. Залогируйте событие через `log.info`
2. Отправьте в топик `"orders"`, ключ — `customerId`, значение — `event`

---

### TODO 12 — OrderProducer.sendCustomer()

**Файл:** `producer/OrderProducer.java`

Реализуйте отправку клиента в Kafka:
1. Залогируйте через `log.info`
2. Отправьте в топик `"customers"`, ключ — `customerId`, значение — `customer`

---

### TODO 13 — Аннотации OrderController

**Файл:** `controller/OrderController.java`

Добавьте две аннотации на класс:

| Аннотация | Зачем |
|-----------|-------|
| `@RestController` | JSON-ответы автоматически |
| `@RequestMapping("/api")` | Базовый путь |

---

### TODO 14 — Методы OrderController

**Файл:** `controller/OrderController.java`

Создайте два метода:

1. `@PostMapping("/orders")` — принимает `@RequestBody OrderEvent event` и `@RequestParam String customerId`, вызывает `producer.sendOrder(event, customerId)`, возвращает `Map.of("orderId", event.orderId(), "customerId", customerId, "status", "sent")`
2. `@PostMapping("/customers")` — принимает `@RequestBody Customer customer`, вызывает `producer.sendCustomer(customer.customerId(), customer)`, возвращает `Map.of("customerId", customer.customerId(), "status", "saved")`

---

### TODO 15 — Аннотации StatsController

**Файл:** `controller/StatsController.java`

Добавьте две аннотации на класс:

| Аннотация | Зачем |
|-----------|-------|
| `@RestController` | JSON-ответы |
| `@RequestMapping("/api/stats")` | Базовый путь для Interactive Queries |

---

### TODO 16 — Методы StatsController (Interactive Queries)

**Файл:** `controller/StatsController.java`

Создайте два метода:

1. `@GetMapping("/{product}")` — получает `ReadOnlyKeyValueStore` из `factoryBean.getKafkaStreams()`:
   ```java
   ReadOnlyKeyValueStore<String, Long> store =
       factoryBean.getKafkaStreams()
           .store(StoreQueryParameters.fromNameAndType(
               "product-counts", QueryableStoreTypes.keyValueStore()));
   Long count = store.get(product);
   return Map.of("product", product, "count", count != null ? count : 0L);
   ```

2. `@GetMapping` — итерирует по `store.all()` и собирает все значения в `Map<String, Long>`:
   ```java
   Map<String, Long> counts = new HashMap<>();
   try (var iterator = store.all()) {
       iterator.forEachRemaining(kv -> counts.put(kv.key, kv.value));
   }
   return counts;
   ```

---

### TODO 17 — @EnableKafkaStreams

**Файл:** `Application.java`

Добавьте аннотацию `@EnableKafkaStreams` на класс `Application`:
```java
import org.springframework.kafka.annotation.EnableKafkaStreams;

@SpringBootApplication
@EnableKafkaStreams
public class Application { ... }
```

---

## Чеклист самопроверки

- [ ] `./gradlew compileJava` компилируется без ошибок (до и после починки)
- [ ] `docker compose up --build` запускается без ошибок
- [ ] POST `/api/customers` возвращает `{"customerId":"C-001","status":"saved"}`
- [ ] POST `/api/orders?customerId=C-001` возвращает `{"orderId":"ORD-001","customerId":"C-001","status":"sent"}`
- [ ] GET `/api/stats/Laptop` возвращает `{"product":"Laptop","count":2}`
- [ ] GET `/api/stats` возвращает `{"Laptop":2,"Mouse":1,"Keyboard":1}`
- [ ] В Kafka UI (http://localhost:8090) виден топик `enriched-orders` с обогащёнными заказами
- [ ] В `enriched-orders` каждый заказ содержит `customerName` из таблицы `customers`

## Эталонное решение

Готовый рабочий проект: [`../seminar6-demo`](../seminar6-demo)
