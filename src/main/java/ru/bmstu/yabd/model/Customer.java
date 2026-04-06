package ru.bmstu.yabd.model;

// TODO 2: Замените этот класс на Java record с полями:
//         customerId (String), name (String), email (String)
public class Customer {
    private String customerId;
    private String name;
    private String email;
    public String customerId() { return customerId; }
    public String name() { return name; }
    public String email() { return email; }
}
