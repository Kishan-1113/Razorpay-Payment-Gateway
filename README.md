# Razorpay Payment Gateway Integration

A Spring Boot application implementing a Razorpay payment gateway integration for a sample frontend experience.

## Architecture Overview

```mermaid
flowchart LR
    Customer[Customer] -->|STEP 1: Customer proceeds to pay| Server[Server]
    Server -->|STEP 2: Fires orders API| Razorpay[Razorpay]
    Razorpay -->|STEP 3: Order ID returned| Server
    Server -->|STEP 4: Order ID passed to checkout| Client[Client-side Checkout]
    Client -->|STEP 5: Checkout form submitted along with order ID| Razorpay
    Razorpay -->|STEP 6: razorpay_payment_id, razorpay_order_id, razorpay_signature returned| Client
    Client -->|Signature verification request| Server
    Server -->|Verification result| Payment[Payment is captured]
```

This diagram shows how the system creates an order, forwards it to Razorpay, receives payment details back from checkout, and then verifies the payment on the backend.

## Overview

This project is a Java Spring Boot backend with a static frontend page for processing Razorpay payments. It creates orders, verifies payment signatures, and stores transactions in a PostgreSQL database.

The sample frontend in `src/main/resources/static/index.html` demonstrates a checkout flow for a fictional product called `Quizify Premium`.

## Key Features

- `POST /payments/create-order` — create a Razorpay order using the backend.
- `POST /payments/verify` — verify the Razorpay payment signature after checkout.
- `POST /payments/microservice/verify` — verify payment for a microservice-style callback flow.
- Saves payment metadata to PostgreSQL using Spring Data JPA.
- Uses Razorpay Java SDK for order creation and signature validation.

## Architecture

- `com.example.razpay.Controllers.PaymentController` — REST controller exposing payment endpoints.
- `com.example.razpay.Service.PaymentService` — business logic for creating orders and verifying signatures.
- `com.example.razpay.Models.PaymentModel` — JPA entity for payment records.
- `com.example.razpay.Repository.PaymentRepo` — repository for storing and retrieving payment entities.
- `src/main/resources/static/index.html` — demo frontend for payment checkout.

## URLs and Endpoints

### Backend Endpoints

- Create order: `POST /payments/create-order`
  - Request body: `amount`, `appName`, `currency`, `purpose`, etc.
- Verify payment: `POST /payments/verify`
  - Request body: `razorpay_payment_id`, `razorpay_order_id`, `razorpay_signature`
- Microservice payment verify: `POST /payments/microservice/verify`
  - Request body: `appId`, `transactionId`, `razorpay_payment_id`, `razorpay_order_id`, `razorpay_signature`

### Sample frontend callback

The demo page currently calls the hosted backend API endpoints from `index.html`:

- `https://razorpay-payment-gateway-ddvz.onrender.com/payments/create-order`
- `https://razorpay-payment-gateway-ddvz.onrender.com/payments/verify`

For local development, replace those URLs with `http://localhost:8080/payments/create-order` and `http://localhost:8080/payments/verify`.

## Configuration

The application reads configuration values from environment variables or from the optional `.env.properties` file.

Required configuration variables:

- `POSTGRES_URL` — JDBC URL for PostgreSQL
- `POSTGRES_USERNAME` — database username
- `POSTGRES_PASSWORD` — database password
- `RAZORPAY_API_KEY` — Razorpay API key identifier
- `RAZORPAY_API_SECRET` — Razorpay API secret

Example `.env.properties` content:

```properties
POSTGRES_URL=jdbc:postgresql://localhost:5432/razpaydb
POSTGRES_USERNAME=username
POSTGRES_PASSWORD=password
RAZORPAY_API_KEY=rzp_test_xxxx
RAZORPAY_API_SECRET=xxxxxx
```

> Do not commit actual API keys, secrets, or database credentials to source control.

## Build and Run

### Using Maven wrapper

```powershell
./mvnw clean package
./mvnw spring-boot:run
```

### Using Maven installed locally

```powershell
mvn clean package
mvn spring-boot:run
```

The application listens on the default Spring Boot port `8080`.

## Frontend Demo

Open the static HTML page in a browser after starting the backend.

- Local path: `src/main/resources/static/index.html`
- If served by Spring Boot, the page is available at `http://localhost:8080/index.html`

### Payment Flow

1. Enter an amount in the demo page.
2. The frontend calls the backend to create a Razorpay order.
3. Razorpay Checkout opens with the order.
4. After payment completion, the frontend sends payment details back to the backend for verification.

## Notes

- The project uses `spring.jpa.hibernate.ddl-auto=update`, which automatically updates the database schema. Use with care in production.
- Razorpay API keys must remain secret. The backend stores only order metadata and payment status.
- The frontend sample pre-fills values such as name and email for demo purposes only.

## Dependencies

- Spring Boot 3.5
- Spring Boot Starter Web
- Spring Boot Starter Data JPA
- Spring Boot Starter Actuator
- PostgreSQL JDBC driver
- Razorpay Java SDK
- Lombok (compile-only)

## License

This README does not disclose any confidential data and is intended as a project overview and setup guide.
