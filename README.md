# E-Commerce Backend API

Hey! This is my E-Commerce backend project built with Spring Boot. Basically it handles products, cart, orders and payments - the usual stuff you'd need for any online shopping site.

## What I Used

- Java 17
- Spring Boot 3.2.0
- MongoDB (for the database)
- Maven

## How the App Works

So here's basically how everything flows in this app:

```
                         +-------------------+
                         |      USER         |
                         +--------+----------+
                                  |
                    +-------------+-------------+
                    |                           |
                    v                           v
           +--------+--------+        +---------+--------+
           |  Browse Products |        |  Manage Cart     |
           |  /api/products   |        |  /api/cart       |
           +-----------------+        +---------+--------+
                                               |
                                               v
                                    +----------+----------+
                                    |   Create Order      |
                                    |   /api/orders       |
                                    +----------+----------+
                                               |
                                               v
                                    +----------+----------+
                                    |   Make Payment      |
                                    |   /api/payments     |
                                    +----------+----------+
                                               |
                                    (waits 3 seconds)
                                               |
                                               v
                                    +----------+----------+
                                    |   Webhook Called    |
                                    |   /api/webhooks     |
                                    +----------+----------+
                                               |
                                               v
                                    +----------+----------+
                                    |  Order Updated to   |
                                    |  PAID or FAILED     |
                                    +---------------------+
```

## Payment Flow (this was tricky to implement lol)

```
+------------+     +------------+     +------------+     +------------+
|   Order    | --> |  Payment   | --> |   Mock     | --> |  Webhook   |
|  CREATED   |     |  PENDING   |     |  Gateway   |     |  Callback  |
+------------+     +------------+     +------------+     +------------+
                                           |                   |
                                      (3 sec delay)            |
                                           |                   v
                                           +-------->  +------------+
                                                       |   Order    |
                                                       |   PAID     |
                                                       +------------+
```

So basically when you create a payment, I have this mock payment client that simulates a real payment gateway. It waits for 3 seconds (to make it feel realistic) and then calls the webhook endpoint which updates the order status. Pretty cool right?

## Setting It Up

### 1. Make sure MongoDB is running

```bash
# on mac with homebrew
brew services start mongodb-community

# or with docker if you prefer
docker run -d -p 27017:27017 --name mongodb mongo:latest
```

### 2. Run the app

```bash
cd ecommerce
mvn spring-boot:run
```

It should start on `http://localhost:8080`

## All the APIs

### User stuff
| Method | Endpoint | What it does |
|--------|----------|-------------|
| POST | /api/users | Create a new user |
| GET | /api/users | Get all users |
| GET | /api/users/{id} | Get one user |

### Products
| Method | Endpoint | What it does |
|--------|----------|-------------|
| POST | /api/products | Add new product |
| GET | /api/products | List all products |
| GET | /api/products/{id} | Get one product |
| GET | /api/products/search?q= | Search products by name |
| GET | /api/products/category/{category} | Filter by category |
| GET | /api/products/low-stock | Find products running low |

### Cart
| Method | Endpoint | What it does |
|--------|----------|-------------|
| POST | /api/cart/add | Add item to cart |
| GET | /api/cart/{userId} | View cart |
| DELETE | /api/cart/{userId}/clear | Empty the cart |

### Orders
| Method | Endpoint | What it does |
|--------|----------|-------------|
| POST | /api/orders | Create order from cart |
| GET | /api/orders/{orderId} | Get order details |
| GET | /api/orders/user/{userId} | Order history |
| POST | /api/orders/{orderId}/cancel | Cancel order |

### Payments
| Method | Endpoint | What it does |
|--------|----------|-------------|
| POST | /api/payments/create | Start payment |
| GET | /api/payments/order/{orderId} | Check payment status |
| POST | /api/webhooks/payment | Webhook (called by payment service) |

### Dashboard (bonus feature!)
| Method | Endpoint | What it does |
|--------|----------|-------------|
| GET | /api/dashboard/stats | Get all the stats |

## Quick Test

Here's how to test the whole flow:

1. Create a user
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"username": "samyak", "email": "samyak@test.com"}'
```

2. Add a product
```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{"name": "iPhone 15", "description": "Latest iPhone", "category": "Electronics", "price": 79999, "stock": 50}'
```

3. Add it to cart (use actual IDs you get)
```bash
curl -X POST http://localhost:8080/api/cart/add \
  -H "Content-Type: application/json" \
  -d '{"userId": "YOUR_USER_ID", "productId": "YOUR_PRODUCT_ID", "quantity": 1}'
```

4. Create the order
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"userId": "YOUR_USER_ID"}'
```

5. Pay for it
```bash
curl -X POST http://localhost:8080/api/payments/create \
  -H "Content-Type: application/json" \
  -d '{"orderId": "YOUR_ORDER_ID", "amount": 79999}'
```

6. Wait like 3-4 seconds then check your order - it should be PAID!
```bash
curl http://localhost:8080/api/orders/YOUR_ORDER_ID
```

## Database Collections

```
users
  |-- id
  |-- username
  |-- email

products
  |-- id
  |-- name
  |-- description
  |-- category
  |-- price
  |-- stock
  |-- active

cart_items
  |-- id
  |-- userId
  |-- productId
  |-- quantity

orders
  |-- id
  |-- userId
  |-- totalAmount
  |-- status (CREATED -> PAID/FAILED/CANCELLED)
  |-- createdAt
  |-- items[]

payments
  |-- id
  |-- orderId
  |-- amount
  |-- status (PENDING -> SUCCESS/FAILED)
  |-- paymentId
  |-- paymentMethod
  |-- createdAt
```

## Project Structure

```
src/main/java/com/example/ecommerce/
├── EcommerceApplication.java       # main class
├── controller/                     # all the REST endpoints
├── service/                        # business logic goes here
├── repository/                     # database queries
├── model/                          # entity classes
├── dto/                            # request/response objects
├── webhook/                        # payment webhook handler
├── client/                         # mock payment client
└── config/                         # configuration stuff
```

## Extra Features I Added

- **Product Search**: Can search products by name
- **Categories**: Filter products by category
- **Low Stock Alerts**: Endpoint to check which products are running low
- **Order History**: See all past orders for a user
- **Order Cancellation**: Cancel order and stock gets restored automatically
- **Dashboard**: Get stats like total products, orders, revenue etc

## Postman Collection

I've included a Postman collection (`E-Commerce-API.postman_collection.json`) that has all the APIs ready to test. Just import it and you're good to go!

The collection automatically saves IDs from responses so you don't have to copy paste them manually.

---

Made for Backend Assignment
