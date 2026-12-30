package com.shopflow.shipping;

import java.math.BigDecimal;
import java.time.LocalDate;

/** What checkout shows the customer: the fee, whether it goes express, and the promised delivery date. */
public record ShippingQuote(QuoteStatus status, BigDecimal fee, boolean express, LocalDate deliveryBy) {

    static ShippingQuote refused(QuoteStatus status) {
        return new ShippingQuote(status, null, false, null);
    }
}
