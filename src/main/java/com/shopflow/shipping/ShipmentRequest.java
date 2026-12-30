package com.shopflow.shipping;

public record ShipmentRequest(String orderId, String paymentStatus, ShippingQuote quote) {
}
