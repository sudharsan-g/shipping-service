package com.shopflow.shipping;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * checkout-service calls {@code POST /shipping/quote} to show the fee and delivery date before the
 * customer pays, and {@code POST /shipping/shipments} once payment-service has charged the order.
 */
@RestController
@RequestMapping("/shipping")
public class ShippingController {

    private final ShippingService shipping;
    private final ShipmentService shipments;

    public ShippingController(ShippingService shipping, ShipmentService shipments) {
        this.shipping = shipping;
        this.shipments = shipments;
    }

    @PostMapping("/quote")
    public ShippingQuote quote(@RequestBody QuoteRequest request) {
        return shipping.quote(request);
    }

    @PostMapping("/shipments")
    public ShipmentStatus book(@RequestBody ShipmentRequest request) {
        return shipments.book(request);
    }
}
