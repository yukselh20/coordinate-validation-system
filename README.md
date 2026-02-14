# Coordinate Validation System

![Java EE](https://img.shields.io/badge/Backend-Java%20EE-red)
![Vue.js](https://img.shields.io/badge/Frontend-Vue.js%203-green)
![PostgreSQL](https://img.shields.io/badge/Database-PostgreSQL-blue)

## Overview

A robust enterprise-grade web application designed for high-precision coordinate validation within dynamic geometric constraints. This system provides an interactive graphical interface for users to visualize data points and receive instant feedback on their validity based on complex mathematical models.

The application leverages a **Java EE** backend architecture for scalable business logic execution and a responsive **Vue.js** frontend for a seamless, cross-device user experience.

## Geometric Area Configuration

The system validates coordinate points $(x, y)$ against a multi-shape area defined by a dynamic radius $R$. The validation logic is quadrant-specific:

| Quadrant | Shape | Constraint Logic | Visual Description |
| :--- | :--- | :--- | :--- |
| **I (+x, +y)** | **Quarter Circle** | $x^2 + y^2 \leq R^2$ | A quarter circle extending to radius $R$. |
| **II (-x, +y)** | **Triangle** | $2y - x \leq R$ | A triangle with vertices at $(0,0)$, $(-R, 0)$, and $(0, R/2)$. |
| **III (-x, -y)** | **Rectangle** | $x \geq -\frac{R}{2} \land y \geq -R$ | A rectangle with width $R/2$ and height $R$. |
| **IV (+x, -y)** | **Empty** | Always `false` | No points in this quadrant are considered valid. |

> **Note:** The system supports negative radius values. In such cases, the validation logic mathematically inverts the coordinates ($x \rightarrow -x, y \rightarrow -y$), effectively rotating the validation area 180 degrees.

## Technical Architecture

### Backend Layer (Java EE)
The backend is built on the **Jakarta EE 10** specification, utilizing a component-based architecture:
- **EJB (Enterprise JavaBeans):**
  - `@Stateless` session beans manage business logic and transaction boundaries.
  - `AreaCheckService`: Encapsulates the core geometric validation algorithms.
  - `AuthService`: Handles cryptographic operations (SHA-256 hashing with salt) and token generation.
- **JPA (Jakarta Persistence API):**
  - ORM mapping for `User` and `Result` entities.
  - Optimized JPQL queries for history retrieval.
  - Transaction management via JTA (Java Transaction API).
- **REST API (JAX-RS):**
  - Resource-oriented architecture exposing JSON endpoints.
  - `ContainerRequestFilter` for JWT-based security and request interception.

### Frontend Layer (Vue.js)
The frontend is a Single Page Application (SPA) designed with **Vue 3 (Composition API)**:
- **Reactive State Management:** Utilizes Vue's reactivity system (`ref`, `computed`) for real-time graph updates.
- **SVG Serialization:** Custom-built interactive graph using SVG `path` and `polygon` elements, dynamically rendered based on the Radius ($R$).
- **Responsive Layout System:**
  - **Desktop (>1141px):** Split-view layout (Controls | Graph | Table).
  - **Tablet (673-1141px):** Stacked panel layout.
  - **Mobile (<673px):** Streamlined vertical flow with scrollable graph view.

## Installation & Setup

### Prerequisites
- **JDK 17+**
- **Maven 3.8+**
- **Node.js 18+** & **npm**
- **PostgreSQL 14+**
- **WildFly Application Server** (or compatible Jakarta EE container)

### 1. Database Configuration
Ensure PostgreSQL is running. Configure the Data Source in your application server (e.g., WildFly `standalone.xml`):

```xml
<datasource jndi-name="java:/PostgreSQLDS" pool-name="PostgreSQLDS">
    <connection-url>jdbc:postgresql://localhost:5432/your_database</connection-url>
    <driver>postgresql</driver>
    <security>
        <user-name>your_username</user-name>
        <password>your_password</password>
    </security>
</datasource>
```

### 2. Backend Deployment
Navigate to the backend directory and build the application:

```bash
cd backend
mvn clean package
```

Deploy the resulting WAR file (`target/lab-jsf-app.war`) to your application server.

### 3. Frontend Setup
Navigate to the frontend directory and install dependencies:

```bash
cd frontend
npm install
```

Start the development server:

```bash
npm run dev
```

For production build:

```bash
npm run build
```

## API Documentation

The backend exposes a RESTful API for client interaction:

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/auth/register` | Register a new user account |
| `POST` | `/api/auth/login` | Authenticate user and retrieve JWT |
| `GET` | `/api/points` | Retrieve validation history for the authenticated user |
| `POST` | `/api/points` | Validate a new coordinate point |
| `DELETE` | `/api/points` | Clear user's validation history |

## License

This project is licensed under the MIT License.
