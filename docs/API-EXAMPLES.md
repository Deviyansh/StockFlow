# API examples

All protected routes use `Authorization: Bearer <accessToken>`.

## Register
`POST /api/v1/auth/register`
```json
{"name":"Test Customer","email":"customer@example.com","password":"ChangeThisPassword123"}
```

## Login
`POST /api/v1/auth/login`
```json
{"email":"customer@example.com","password":"ChangeThisPassword123"}
```

## Create product (admin)
`POST /api/v1/admin/products`
```json
{"name":"Mechanical Keyboard","description":"Hot-swappable keyboard","sku":"KB-001","price":3499.00,"initialStock":20}
```

## Create order
`POST /api/v1/orders`
Header: `Idempotency-Key: checkout-001`
```json
{"items":[{"productId":"PRODUCT_UUID","quantity":2}]}
```

## Simulate payment
`POST /api/v1/orders/ORDER_UUID/payment-simulation`
```json
{"succeed":true,"paymentIdempotencyKey":"payment-001"}
```
