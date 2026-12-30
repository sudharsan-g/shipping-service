package com.shopflow.shipping;

import org.springframework.stereotype.Service;

@Service
public class ShipmentService {

    /** Only an order payment-service reports as PAID is shipped; anything else waits. */
    public ShipmentStatus book(ShipmentRequest req) {
        if (!"PAID".equals(req.paymentStatus())) {
            return ShipmentStatus.NOT_PAID;
        }
        return ShipmentStatus.BOOKED;
    }
}
