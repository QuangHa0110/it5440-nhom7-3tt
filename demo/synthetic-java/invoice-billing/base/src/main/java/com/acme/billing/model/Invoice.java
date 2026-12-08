package com.acme.billing.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Invoice {

    private long id;
    private String number;
    private long customerId;
    private String customerName;
    private String taxCode;
    private LocalDate issuedAt;
    private LocalDate dueAt;
    private BigDecimal amount;
    private BigDecimal paid;
    private String currency;
    private InvoiceStatus status;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getNumber() { return number; }
    public void setNumber(String number) { this.number = number; }
    public long getCustomerId() { return customerId; }
    public void setCustomerId(long customerId) { this.customerId = customerId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getTaxCode() { return taxCode; }
    public void setTaxCode(String taxCode) { this.taxCode = taxCode; }
    public LocalDate getIssuedAt() { return issuedAt; }
    public void setIssuedAt(LocalDate issuedAt) { this.issuedAt = issuedAt; }
    public LocalDate getDueAt() { return dueAt; }
    public void setDueAt(LocalDate dueAt) { this.dueAt = dueAt; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public BigDecimal getPaid() { return paid; }
    public void setPaid(BigDecimal paid) { this.paid = paid; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public InvoiceStatus getStatus() { return status; }
    public void setStatus(InvoiceStatus status) { this.status = status; }

    public BigDecimal outstanding() {
        return amount.subtract(paid == null ? BigDecimal.ZERO : paid);
    }
}
