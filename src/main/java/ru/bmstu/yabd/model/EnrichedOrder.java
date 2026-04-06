package ru.bmstu.yabd.model;

// TODO 3: Замените этот класс на Java record с полями:
//         orderId (String), product (String), quantity (int), price (double), customerName (String)

public record EnrichedOrder(
    String orderId,
    String product,
    int quantity,
    double price,
    String customerName
) {}
