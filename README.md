# Expense Tracker with Analytics Dashboard

**Stack:** Java 17, Spring Boot 3, Spring Security, MySQL, JWT, REST API, Chart.js, AWS

- Secure **JWT-based authentication** with **role-based access control** (USER / ADMIN)
- **Interactive dashboards** (Chart.js) showing category-wise and monthly expense trends via RESTful endpoints
- **PDF / Excel export**
- **Deployed on AWS**

## Run locally
1. Install JDK 17, Maven, MySQL 8 (DB `expense_tracker` is auto-created).
2. Set DB credentials if not root/root:
   ```
   export DB_USER=root DB_PASSWORD=yourpass
   ```
3. `mvn spring-boot:run` then open http://localhost:8080
4. Seeded admin: `admin@expense.com` / `Admin@123` (change via `ADMIN_EMAIL` / `ADMIN_PASSWORD`).

## API
| Method | Endpoint | Access |
|---|---|---|
| POST | /api/auth/register, /api/auth/login | Public |
| GET/POST | /api/expenses | USER |
| PUT/DELETE | /api/expenses/{id} | USER (own data only) |
| GET | /api/analytics/category, /api/analytics/monthly | USER |
| GET | /api/export/pdf, /api/export/excel | USER |
| GET | /api/admin/users, /api/admin/expenses | ADMIN only |

Here, my project deployment link  using Render is as follows 
https://expense-tracker-kx3h.onrender.com


**Always set a fresh `JWT_SECRET` and a strong `ADMIN_PASSWORD` in production.**
