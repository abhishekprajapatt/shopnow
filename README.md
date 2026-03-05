# 🛒 ShopNow

**ShopNow** is a full-stack e-commerce web application built with modern technologies available in both client and server folders. This project was developed as a portfolio piece to demonstrate proficiency in Java, Spring Boot, TypeScript, React, and cloud-native practices. It is purpose-built for showcasing to potential employers and for open source contributions.

---

## 🚀 Project Overview

ShopNow provides a marketplace platform connecting buyers, sellers, delivery personnel, and administrators. Core functionality includes user authentication, product browsing, shopping cart management, checkout, order tracking, and an admin dashboard for analytics and management.

The architecture is split into two main directories:

- **client/** – A React application using TypeScript, Vite, and Tailwind CSS. It offers a responsive UI with role-based views for buyers, sellers, delivery staff, and admins. State is managed via Valtio stores and interactions with the back end use a centralized `apiService`.

- **server/** – A Spring Boot application with RESTful endpoints, powered by Maven. It handles business logic, data persistence (SQL), and security using JWT. The server is containerized with Docker for easy deployment.

---

## 🧱 Key Features

1. **Role-Based Authentication & Authorization**
   - Sign-up / sign-in flows, email verification, password reset
   - JWT security with Spring Security
2. **Buyer Experience**
   - Search, filter, and browse products
   - Shopping cart, checkout flow, order history
   - Address management, wishlist, coupons, notifications
3. **Seller Portal**
   - Product inventory management
   - Order management and analytics
4. **Delivery Dashboard**
   - Assignment of shipments, tracking history
5. **Admin Dashboard**
   - Real-time analytics and reporting
   - User, order, and product management
6. **Responsive UI** built with Tailwind CSS and custom components
7. **API Service** abstraction for clean HTTP interactions
8. **Dockerized** for easy local development and deployment

---

## 🛠️ Technologies Used

| Layer     | Technologies                                   |
| --------- | ---------------------------------------------- |
| Frontend  | React, TypeScript, Vite, Tailwind CSS, Valtio  |
| Backend   | Java 17, Spring Boot, Spring Security, JWT     |
| Database  | SQL (initialized via `database/init.sql`)      |
| Dev Tools | Maven, Docker, ESLint, Prettier                |
| Testing   | JUnit (server), React Testing Library (client) |

---

## 📁 Repository Structure

```
README.md
client/    # React frontend
server/    # Spring Boot backend
database/  # SQL scripts for schema and sample data
```

## 🔧 Setup & Installation

1. **Clone the repo**

   ```bash
   git clone https://github.com/yourusername/shopnow.git
   cd shopnow
   ```

2. **Run the backend**

   ```bash
   cd server
   ./mvnw spring-boot:run
   ```

3. **Run the frontend**

   ```bash
   cd ../client
   npm install
   npm run dev
   ```

4. **Database**
   - Execute `database/init.sql` to create schema
   - Load `sample-data.sql` for initial test data

---

## 🧪 Testing

- Backend: `cd server && ./mvnw test`
- Frontend: `cd client && npm run test`

---

## 🌟 Contribution

Open-source and welcoming contributions! Feel free to fork, submit issues, or open PRs to add features, fix bugs, or improve documentation.

---

## 📄 License

This project is released under the MIT License.

---

Thank you for exploring ShopNow! Feel free to reach out if you'd like to collaborate or learn more about the architecture. 🛒
