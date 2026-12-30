package com.shopflow.shipping;

import java.math.BigDecimal;

public record QuoteRequest(String pincode, BigDecimal subtotal, double weightKg, boolean express) {
}
