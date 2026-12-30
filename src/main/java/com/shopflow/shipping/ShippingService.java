package com.shopflow.shipping;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Service
public class ShippingService {

    /** Orders of this subtotal or more ship free (standard delivery). */
    static final BigDecimal FREE_SHIPPING_FROM = new BigDecimal("999");
    static final BigDecimal STANDARD_FEE = new BigDecimal("49");
    static final BigDecimal EXPRESS_FEE = new BigDecimal("149");
    /** Express is for parcels up to this weight; heavier ones go by road. */
    static final double EXPRESS_MAX_KG = 20.0;
    /** Express orders placed before 2 pm leave the warehouse the same day. */
    static final LocalTime SAME_DAY_CUTOFF = LocalTime.of(14, 0);

    private final Clock clock;

    public ShippingService(Clock clock) {
        this.clock = clock;
    }

    public ShippingQuote quote(QuoteRequest req) {
        if (req.pincode() == null || !req.pincode().matches("[1-9][0-9]{5}")) {
            return ShippingQuote.refused(QuoteStatus.INVALID_PINCODE);
        }
        Zone zone = Zone.of(req.pincode());
        LocalDateTime now = LocalDateTime.now(clock);

        if (req.express()) {
            if (zone != Zone.METRO || req.weightKg() > EXPRESS_MAX_KG) {
                return ShippingQuote.refused(QuoteStatus.EXPRESS_NOT_AVAILABLE);
            }
            // Express is never free, whatever the subtotal.
            LocalDate leaves = now.toLocalTime().isBefore(SAME_DAY_CUTOFF) ? now.toLocalDate() : now.toLocalDate().plusDays(1);
            return new ShippingQuote(QuoteStatus.QUOTED, EXPRESS_FEE, true, leaves.plusDays(1));
        }

        BigDecimal fee = req.subtotal().compareTo(FREE_SHIPPING_FROM) >= 0 ? BigDecimal.ZERO : STANDARD_FEE;
        int days = zone == Zone.METRO ? 3 : 5;
        return new ShippingQuote(QuoteStatus.QUOTED, fee, false, addWorkingDays(now.toLocalDate(), days));
    }

    /** Standard parcels do not move on Sundays, so a delivery date skips them. */
    static LocalDate addWorkingDays(LocalDate from, int days) {
        LocalDate date = from;
        int left = days;
        while (left > 0) {
            date = date.plusDays(1);
            if (date.getDayOfWeek() != DayOfWeek.SUNDAY) {
                left--;
            }
        }
        return date;
    }
}
