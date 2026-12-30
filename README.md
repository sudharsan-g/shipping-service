# shipping-service

ShopFlow's shipping: quotes the fee and the delivery date for an order, and books the shipment once
the order is paid. Owned by the Fulfilment squad.

`POST /shipping/quote` with `{ "pincode": "560001", "subtotal": 1200, "weightKg": 2.5, "express": false }`
returns the fee, whether it ships express, and the promised delivery date.

`POST /shipping/shipments` with `{ "orderId": "o-1", "paymentStatus": "PAID", "quote": { ... } }` books it.

```bash
mvn spring-boot:run
```
