package ru.bmstu.yabd.model;

// TODO 1: Замените этот класс на Java record с полями:
//         orderId (String), product (String), quantity (int), price (double)
public class OrderEvent {
    private String orderId;
    private String product;
    private int quantity;
    private double price;
    public String orderId() { return orderId; }
    public String product() { return product; }
    public int quantity() { return quantity; }
    public double price() { return price; }
}
