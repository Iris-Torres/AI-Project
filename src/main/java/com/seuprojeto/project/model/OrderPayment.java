package com.seuprojeto.project.model;

import jakarta.persistence.*;

@Entity
@Table(name = "order_payments")
public class OrderPayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer paymentSequential;
    private String paymentType;
    private Integer paymentInstallments;
    private Double paymentValue;

    @ManyToOne
    @JoinColumn(name = "order_id")
    private Order order;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Integer getPaymentSequential() { return paymentSequential; }
    public void setPaymentSequential(Integer paymentSequential) { this.paymentSequential = paymentSequential; }
    public String getPaymentType() { return paymentType; }
    public void setPaymentType(String paymentType) { this.paymentType = paymentType; }
    public Integer getPaymentInstallments() { return paymentInstallments; }
    public void setPaymentInstallments(Integer paymentInstallments) { this.paymentInstallments = paymentInstallments; }
    public Double getPaymentValue() { return paymentValue; }
    public void setPaymentValue(Double paymentValue) { this.paymentValue = paymentValue; }
    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }
}