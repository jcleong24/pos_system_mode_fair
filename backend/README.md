# POS backend

This Spring Boot service owns validation, menu business logic, database access, and API error handling.

## Files in the menu feature

- `menu/MenuItem.java` maps the `menu_items` table to Java.
- `menu/MenuItemRepository.java` performs database operations through Spring Data JPA.
- `menu/MenuItemService.java` contains menu business logic and transaction boundaries.
- `menu/MenuItemController.java` exposes the REST endpoints.
- `menu/dto/MenuItemRequest.java` validates incoming create and update data.
- `menu/dto/MenuItemResponse.java` defines the JSON returned to clients and prevents exposing the entity directly.
- `shared/ApiExceptionHandler.java` converts validation and not-found exceptions into consistent JSON errors.

## Files in checkout and receipt features

- `checkout/CheckoutController.java` accepts cash checkout requests.
- `checkout/CheckoutService.java` validates menu availability, calculates totals from database prices, calculates change, and saves the full transaction atomically.
- `checkout/dto/CheckoutRequest.java` validates cart lines and cash received.
- `order/Order.java` and `order/OrderItem.java` store the order and historical item snapshots.
- `payment/Payment.java` stores the completed cash payment and change.
- `receipt/Receipt.java` stores the receipt number for an order.
- `receipt/ReceiptService.java` loads a complete receipt from the database.
- `receipt/ReceiptController.java` exposes receipt lookup.
- `receipt/dto/ReceiptResponse.java` defines the receipt JSON returned to clients.
- `config/TimeConfig.java` provides a UTC clock so generated numbers and time-dependent code remain testable.

## Connect PostgreSQL

From the project root, start PostgreSQL:

```powershell
docker compose up -d postgres
docker compose ps
```

Then start Spring Boot:

```powershell
cd backend
mvn spring-boot:run
```

Spring Boot connects using the defaults in `application.yml`. Flyway automatically creates the tables and inserts the five sample menu items.

The Docker database uses host port `5433` because many local PostgreSQL installations already use the standard port `5432`. Inside the container, PostgreSQL still uses port `5432`.

## Menu API

| Method | Route | Purpose |
|---|---|---|
| `GET` | `/api/menu-items` | List all menu items |
| `GET` | `/api/menu-items/{id}` | Get one menu item |
| `POST` | `/api/menu-items` | Create a menu item |
| `PUT` | `/api/menu-items/{id}` | Replace a menu item |
| `DELETE` | `/api/menu-items/{id}` | Delete a menu item |
| `POST` | `/api/checkout` | Create a paid cash order and receipt |
| `GET` | `/api/receipts/{receiptNumber}` | Retrieve a stored receipt |

List the seeded menu:

```powershell
Invoke-RestMethod http://localhost:8080/api/menu-items
```

Create a menu item:

```powershell
$body = @{
  name = "Roti Canai"
  category = "Main"
  priceCents = 180
  isAvailable = $true
} | ConvertTo-Json

Invoke-RestMethod `
  -Method Post `
  -Uri http://localhost:8080/api/menu-items `
  -ContentType "application/json" `
  -Body $body
```

Run automated tests:

```powershell
mvn test
```

## Test cash checkout

Restart Spring Boot after pulling code changes. Only one backend process can use port `8080` at a time.

```powershell
$checkoutBody = @{
  items = @(
    @{ menuItemId = 1; quantity = 2 },
    @{ menuItemId = 4; quantity = 1 }
  )
  cashReceivedCents = 2500
} | ConvertTo-Json -Depth 4

$receipt = Invoke-RestMethod `
  -Method Post `
  -Uri http://localhost:8080/api/checkout `
  -ContentType "application/json" `
  -Body $checkoutBody

$receipt
```

The seeded prices make this order total `2100` cents. Cash received is `2500` cents, so change is `400` cents.

Retrieve the same receipt:

```powershell
Invoke-RestMethod "http://localhost:8080/api/receipts/$($receipt.receiptNumber)"
```

Test insufficient cash:

```powershell
$underpaidBody = @{
  items = @(@{ menuItemId = 1; quantity = 1 })
  cashReceivedCents = 100
} | ConvertTo-Json -Depth 4

Invoke-RestMethod `
  -Method Post `
  -Uri http://localhost:8080/api/checkout `
  -ContentType "application/json" `
  -Body $underpaidBody
```

This request should return HTTP `400` and should not create any database records.

## Expected validation

- Name and category cannot be blank.
- Name is limited to 120 characters.
- Category is limited to 80 characters.
- Price must be present and cannot be negative.
- Availability must be explicitly provided.
- Unknown menu item IDs return HTTP `404`.
- Checkout cannot contain an empty cart, duplicate menu item lines, missing items, unavailable items, or non-positive quantities.
- Checkout prices always come from PostgreSQL; the client does not submit prices.
- Cash received must cover the server-calculated total.
- Excessively large quantities are rejected if their integer-cent calculation would overflow.
- Order, order items, payment, and receipt are saved in one transaction and roll back together on failure.
