# 🎬 Movie Ticket Booking System (Spring Boot)

## 📌 Description

A backend application that allows users to browse movies, view shows, and book seats. It includes authentication, role-based access, and booking logic with seat availability control.

## 🚀 Features

* User Registration & Login (JWT Authentication)
* Role-based Authorization (Admin/User)
* Movie Management (CRUD)
* Theatre & Show Management
* Seat Booking System
* Prevents Double Booking using locking
* Booking History & Payment Status

## 🛠 Tech Stack

* Java 17
* Spring Boot
* Spring Security (JWT)
* Spring Data JPA
* MySQL
* Lombok

## 📦 API Endpoints

### Auth

* POST /api/auth/register
* POST /api/auth/login

### Movies

* GET /api/movies
* POST /api/movies (Admin)

### Theatre

* POST /api/theatres

### Shows

* POST /api/shows

### Booking

* POST /api/bookings

## 🧠 Key Concepts Used

* REST API Design
* Layered Architecture (Controller-Service-Repository)
* DTO Pattern
* Validation & Exception Handling
* JWT Authentication
* Database Relationships

## 👨‍💻 Author

Anuj
