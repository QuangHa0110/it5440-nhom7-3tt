package com.acme.billing.payment;

import java.math.BigDecimal;

public class PaymentEvent {

    private String transactionId;
    private String invoiceNumber;
    private BigDecimal amount;
    private String status;
    private String detailUrl;
    private String signature;

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    public String getInvoiceNumber() { return invoiceNumber; }
    public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getDetailUrl() { return detailUrl; }
    public void setDetailUrl(String detailUrl) { this.detailUrl = detailUrl; }
    public String getSignature() { return signature; }
    public void setSignature(String signature) { this.signature = signature; }
}
