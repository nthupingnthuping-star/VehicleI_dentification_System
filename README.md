#  Vehicle Identification System

##  Project Overview
A JavaFX desktop application for managing vehicles, users, insurance, police reports, workshop services, and customer queries with role-based access control.

## User Roles

| Role | Username | Password | Access |
|------|----------|----------|--------|
| **Admin** | admin | admin123 | Full system access |
| **Police** | police1 | police123 | Police reports & violations |
| **Insurance** | insurance1 | ins123 | Insurance policies |
| **Workshop** | workshop1 | shop123 | Service records |
| **Customer** | john.doe | john123 | Own vehicles only |

##  Features

### Core Features
- **Vehicle Management** - Add, delete, search vehicles
- **User Management** - Add, delete users with roles
-  **Insurance Module** - Policies and claims
- **Police Module** - Reports and violations
-  **Workshop Module** - Service records
- **Customer Queries** - Submit and respond to questions

### UI Components (Grading Requirements)
- **Menu Bar** - File, User, Vehicle, Help menus
- **TableView** - Data displayed in tables
- **Pagination** - 5 records per page on all tables
- **ScrollPane** - 25+ items in Records tab
- **Progress Indicators** - Progress bar and indicator
- **Visual Effects** - FadeTransition and DropShadow
- **PostgreSQL Integration** - JDBC connection
- **Exception Handling** - Try-catch blocks everywhere
- **Inheritance & Polymorphism** - Vehicle extended by InsuranceVehicle

## Technologies

| Technology | Version |
|------------|---------|
| Java | 17 |
| JavaFX | 21 |
| PostgreSQL | 17 |
| Maven | - |
| JDBC | - |

##  Database Setup

### Prerequisites
- PostgreSQL 17 installed
- Database name: `vehicle_db`

### Update Password
Edit `DatabaseConnection.java`:
```java
private static final String PASSWORD = "12345678";