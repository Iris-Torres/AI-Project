package com.seuprojeto.project.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    private String orderId;
    private String orderStatus;
    private LocalDateTime orderPurchaseTimestamp;

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    public String getOrderStatus() { return orderStatus; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }
    public LocalDateTime getOrderPurchaseTimestamp() { return orderPurchaseTimestamp; }
    public void setOrderPurchaseTimestamp(LocalDateTime orderPurchaseTimestamp) { this.orderPurchaseTimestamp = orderPurchaseTimestamp; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
}