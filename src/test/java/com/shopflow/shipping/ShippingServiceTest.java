package com.shopflow.shipping;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import org.junit.jupiter.api.Test;

class ShippingServiceTest {

    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");

    /** Wednesday 6 Jan 2027 at the given time, Indian time. */
    private ShippingService at(int hour) {
        return new ShippingService(Clock.fixed(ZonedDateTime.of(2027, 1, 6, hour, 0, 0, 0, IST).toInstant(), IST));
    }

    @Test
    void ordersFrom999ShipFree() {
        assertEquals(BigDecimal.ZERO, at(10).quote(new QuoteRequest("560001", new BigDecimal("999"), 1, false)).fee());
        assertEquals(new BigDecimal("49"), at(10).quote(new QuoteRequest("560001", new BigDecimal("998"), 1, false)).fee());
    }

    @Test
    void standardDeliverySkipsSundays() {
        // Metro: 3 working days from Wednesday is Saturday; rest of India: 5 is Tuesday (Sunday skipped).
        assertEquals(LocalDate.of(2027, 1, 9), at(10).quote(new QuoteRequest("560001", BigDecimal.TEN, 1, false)).deliveryBy());
        assertEquals(LocalDate.of(2027, 1, 12), at(10).quote(new QuoteRequest("641001", BigDecimal.TEN, 1, false)).deliveryBy());
    }

    @Test
    void expressBefore2pmLeavesTheSameDay() {
        ShippingQuote morning = at(13).quote(new QuoteRequest("400001", new BigDecimal("5000"), 1, true));
        assertEquals(new BigDecimal("149"), morning.fee());
        assertEquals(LocalDate.of(2027, 1, 7), morning.deliveryBy());
        assertEquals(LocalDate.of(2027, 1, 8), at(15).quote(new QuoteRequest("400001", BigDecimal.TEN, 1, true)).deliveryBy());
    }

    @Test
    void expressOnlyForMetroParcelsUpTo20Kg() {
        assertEquals(QuoteStatus.EXPRESS_NOT_AVAILABLE, at(10).quote(new QuoteRequest("641001", BigDecimal.TEN, 1, true)).status());
        assertEquals(QuoteStatus.EXPRESS_NOT_AVAILABLE, at(10).quote(new QuoteRequest("110001", BigDecimal.TEN, 20.5, true)).status());
        assertEquals(QuoteStatus.QUOTED, at(10).quote(new QuoteRequest("110001", BigDecimal.TEN, 20, true)).status());
    }

    @Test
    void onlyPaidOrdersShip() {
        assertEquals(ShipmentStatus.NOT_PAID, new ShipmentService().book(new ShipmentRequest("o-1", "AWAITING_APPROVAL", null)));
        assertEquals(ShipmentStatus.BOOKED, new ShipmentService().book(new ShipmentRequest("o-1", "PAID", null)));
    }
}
