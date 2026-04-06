package ru.bmstu.yabd.model;

// TODO 3: Замените этот класс на Java record с полями:
//         orderId (String), product (String), quantity (int), price (double), customerName (String)
public class EnrichedOrder {
    private String orderId;
    private String product;
    private int quantity;
    private double price;
    private String customerName;
    public EnrichedOrder(String orderId, String product, int quantity, double price, String customerName) {
        this.orderId = orderId; this.product = product; this.quantity = quantity; this.price = price; this.customerName = customerName;
    }
    public String orderId() { return orderId; }
    public String product() { return product; }
    public int quantity() { return quantity; }
    public double price() { return price; }
    public String customerName() { return customerName; }
}
