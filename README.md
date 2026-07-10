# Booking System API

A backend REST API developed using **Spring Boot** that allows users to book available slots while preventing concurrent booking conflicts using **Pessimistic Locking**. The application implements role-based access control with **Spring Security**, transactional booking operations, and unit testing with **90% JaCoCo code coverage**.

---

## Technologies Used

* Java 17
* Spring Boot
* Spring Security
* Spring Data JPA (Hibernate)
* H2 Database
* Maven
* JUnit 5
* Mockito
* JaCoCo

---

## Features

### Admin

* Create new booking slots
* View all available slots
* Cancel any user's booking

### User

* View available slots
* Book an available slot
* Cancel only their own booking

---

# Chosen Locking Strategy

This project uses **Pessimistic Locking (`PESSIMISTIC_WRITE`)** to prevent multiple users from booking the same slot simultaneously.

The slot is retrieved using a database write lock before processing the booking request.

```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
Optional<Slot> findSlotByIdForUpdate(Long slotId);
```

This ensures that only one transaction can modify a slot at a time.

---

# Transaction Boundaries

All booking-related operations are executed within database transactions using the `@Transactional` annotation.

Transactional methods include:

* `bookSlot()`
* `cancelOwnBooking()`
* `cancelBookingByAdmin()`

Using transactions guarantees that all related database operations either complete successfully together or are rolled back completely if an error occurs.

---

# How Race Conditions Are Prevented

When multiple users attempt to book the same slot concurrently:

1. The requested slot is fetched using a **PESSIMISTIC_WRITE** lock.
2. The database locks that slot record.
3. Other transactions requesting the same slot must wait until the current transaction completes.
4. Once the first transaction finishes:

   * If the slot has already been booked, subsequent users receive a conflict response.
   * Otherwise, the booking proceeds successfully.

This approach guarantees that only one booking can be created for a slot.

---

# Example Concurrent Booking Scenario

Assume three users attempt to book **Slot ID = 1** at the same time.

### User 1

* Acquires the database lock.
* Slot status is updated to **BOOKED**.
* Booking is created successfully.

### User 2

* Waits for the lock.
* After User 1 completes, the slot is already booked.
* Receives:

```json
{
  "status": 409,
  "error": "Booking Failed",
  "message": "Another user is already booking this slot. Please try again."
}
```

### User 3

* Also waits for the lock.
* Receives the same conflict response because the slot has already been booked.

This demonstrates that concurrent booking requests cannot create duplicate bookings.

---

# API Endpoints

## Slot APIs

### Create Slot (ADMIN)

```
POST /api/slots
```

### Get All Slots

```
GET /api/slots
```

---

## Booking APIs

### Book Slot (USER)

```
POST /api/bookings
```

### Cancel Own Booking (USER)

```
POST /api/bookings/{bookingId}/cancel
```

### Cancel Booking by Admin (ADMIN)

```
POST /api/admin/bookings/{bookingId}/cancel
```

---

# Steps to Run the Application

## 1. Clone the repository

```bash
git clone https://github.com/Raghavpai00/Booking-System.git
```

## 2. Navigate to the project

```bash
cd Booking-System
```

## 3. Build the project

```bash
mvn clean install
```

## 4. Run the application

```bash
mvn spring-boot:run
```

or run the `BookingSystemApplication` class from your IDE.

---

# Database

**H2 Console**

```
http://localhost:8080/h2-console
```

**JDBC URL**

```
jdbc:h2:mem:testdb
```

**Username**

```
sa
```

**Password**

```

```

---

# Testing

Unit tests have been implemented for:

* BookingService
* SlotService
* BookingController
* SlotController
* GlobalExceptionHandler

**JaCoCo Code Coverage:** **90%**

This project satisfies the assignment requirement of **at least 80% unit test coverage**.
