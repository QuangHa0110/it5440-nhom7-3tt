package com.acme.stock.supplier;

import java.io.Serializable;
import java.math.BigDecimal;

public record PriceLine(String supplierSku, String sku, BigDecimal unitPrice, int minQty) implements Serializable {
}
