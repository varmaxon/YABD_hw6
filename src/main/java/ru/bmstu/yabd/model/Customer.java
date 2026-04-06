package ru.bmstu.yabd.model;

// TODO 2: Замените этот класс на Java record с полями:
//         customerId (String), name (String), email (String)

public record Customer(
    String customerId,
    String name,
    String email
) {}
