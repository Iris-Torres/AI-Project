package com.seuprojeto.project.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "customers")
public class Customer {

    @Id
    private String customerId;
    private String customerUniqueId;
    private String customerZipCodePrefix;
    private String customerCity;
    private String customerState;

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public String getCustomerUniqueId() { return customerUniqueId; }
    public void setCustomerUniqueId(String customerUniqueId) { this.customerUniqueId = customerUniqueId; }
    public String getCustomerZipCodePrefix() { return customerZipCodePrefix; }
    public void setCustomerZipCodePrefix(String customerZipCodePrefix) { this.customerZipCodePrefix = customerZipCodePrefix; }
    public String getCustomerCity() { return customerCity; }
    public void setCustomerCity(String customerCity) { this.customerCity = customerCity; }
    public String getCustomerState() { return customerState; }
    public void setCustomerState(String customerState) { this.customerState = customerState; }
}