# ShopEase - Full Stack E-Commerce Application

Spring Boot + React + MySQL e-commerce app with JWT authentication, role-based access, cart, orders and Razorpay payments (test mode).

## Tech Stack
- Backend: Java, Spring Boot, Spring Security (JWT), Hibernate/JPA, MySQL, Maven, JUnit, Mockito, Swagger
- Frontend: React, Redux Toolkit, Tailwind CSS, Axios
- Payments: Razorpay (test mode)

## Backend deployment
The backend uses `PORT` for the HTTP listener and MySQL settings from environment variables. For Render, configure `DB_URL` as a JDBC URL to a reachable MySQL server (for example, `jdbc:mysql://<host>:3306/<database>?serverTimezone=Asia/Kolkata`) and set `DB_USERNAME` and `DB_PASSWORD`. Alternatively, configure `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, and `DB_PASSWORD`; `DB_URL` takes precedence when supplied. Do not use `localhost` for a separately hosted database, because it refers to the backend container itself.
