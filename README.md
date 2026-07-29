# 🎬 ShowTime Tix - Movie Ticket Booking Backend

A production-ready backend for a full-stack movie ticket booking platform built with **Spring Boot**, featuring secure authentication, payment integration, Redis caching, concurrency-safe seat booking, and RESTful APIs.

## 🚀 Features

### 🔐 Authentication & Authorization
- JWT Authentication using **HttpOnly Secure Cookies**
- Refresh Token mechanism
- Role-Based Access Control (RBAC)
- Spring Security integration
- Password encryption with BCrypt

### 🎟️ Movie Booking System
- Browse movies and shows
- Seat selection and booking
- Prevents double booking using **Pessimistic Row-Level Locking**
- Booking history management
- Admin dashboard for managing movies, theatres, and shows

### 💳 Payment Integration
- Stripe Payment Intents API
- Secure payment workflow
- Booking confirmation only after successful payment
- Payment failure handling

### ⚡ Performance Optimization
- Redis caching for frequently accessed data
- Reduced API latency by **55–87%**
- Reduced heavy database query load by **7.5x**

### 🗄️ Database
- MySQL relational database
- Normalized schema
- Indexed tables for faster queries
- Transaction management using Spring Data JPA

### 🛡️ Security
- JWT stored in HttpOnly Secure Cookies
- CSRF-safe authentication approach
- CORS configuration for frontend deployment
- Environment-based secrets management

---

# 🏗️ Tech Stack

| Technology | Purpose |
|------------|----------|
| Java 21 | Backend Language |
| Spring Boot | REST API Development |
| Spring Security | Authentication & Authorization |
| Spring Data JPA | ORM |
| MySQL | Relational Database |
| Redis | Caching |
| JWT | Authentication |
| Stripe API | Payment Processing |
| Maven | Dependency Management |
| Render | Backend Deployment |

---

# 📁 Project Structure

```
src
├── config
├── controller
├── dto
├── entity
├── exception
├── repository
├── security
├── service
│   ├── impl
├── util
└── MovieBookingApplication.java
```

---

# 🔑 Authentication Flow

1. User logs in using email/password or Google OAuth2.
2. Backend generates:
   - Access Token
   - Refresh Token
3. Tokens are stored as **HttpOnly Secure Cookies**.
4. Every protected request is authenticated using JWT.
5. Expired access tokens can be renewed using the refresh token.

---

# 🔒 Authorization

Role-based access control is implemented.

### USER
- Browse movies
- View shows
- Book tickets
- Make payments
- View booking history

### ADMIN
- Manage Movies
- Manage Theatres
- Manage Shows
- Manage Screens
- View platform data

---

# 💳 Booking Workflow

```
User
   │
   ▼
Select Movie
   │
   ▼
Choose Show
   │
   ▼
Select Seats
   │
   ▼
Pessimistic Lock
   │
   ▼
Stripe Payment
   │
   ▼
Booking Confirmed
```

---

# ⚡ Redis Caching

Redis is used to cache frequently accessed data such as:

- Movies
- Theatres
- Shows

Benefits:

- Reduced database load
- Faster API responses
- Better scalability

---

# 🔐 Concurrency Handling

To prevent double booking under heavy traffic:

- Database transactions
- Pessimistic row-level locking
- Atomic booking workflow

Only one user can reserve a seat at a time.

---

# 🌍 REST API

The backend exposes **38 RESTful APIs**, including:

### Authentication
- Register
- Login
- Logout
- Refresh Token
- Current User

### Movies
- CRUD Movies
- Get Movies

### Theatre
- CRUD Theatre
- Screens

### Shows
- CRUD Shows
- Show Listings

### Booking
- Book Seats
- Booking History
- Cancel Booking

### Payment
- Create Payment Intent
- Confirm Payment

---

# 🛠️ Running Locally

## Clone

```bash
git clone https://github.com/your-username/showtime-tix-backend.git
```

```bash
cd showtime-tix-backend
```

---

## Configure Environment

Create an `application.properties` or use environment variables.

Example:

```properties
spring.datasource.url=
spring.datasource.username=
spring.datasource.password=

app.jwt-secret=
app.jwt-expiration-milliseconds=
app.jwt-refresh-expiration-milliseconds=

stripe.secret.key=

spring.data.redis.host=
spring.data.redis.port=
```

---

## Build

```bash
mvn clean install
```

---

## Run

```bash
mvn spring-boot:run
```

Server starts on

```
http://localhost:8080
```

---

# 📈 Performance Highlights

- ⚡ Redis caching reduced API latency by **55–87%**
- 🚀 Reduced heavy database query load by **7.5×**
- 🔒 JWT authentication with HttpOnly cookies
- 💳 Secure Stripe payment integration
- 🎯 Concurrency-safe seat booking

---

# 🚀 Deployment

Backend

- Render

Frontend

- Vercel

Environment-specific configuration is used for production deployment.
