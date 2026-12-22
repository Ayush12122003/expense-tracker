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

## Deploy on AWS (EC2 + RDS)
1. **RDS:** create a MySQL 8 instance (free tier), note endpoint, user, password. Security group: allow 3306 from the EC2 security group.
2. **EC2:** launch Amazon Linux 2023 (t2/t3.micro). Security group: allow 22 (your IP) and 8080 (or 80 via Nginx).
3. Build locally: `mvn clean package -DskipTests` -> `target/expense-tracker-1.0.0.jar`
4. Copy: `scp -i key.pem target/expense-tracker-1.0.0.jar ec2-user@<EC2_IP>:~`
5. On EC2:
   ```
   sudo dnf install -y java-17-amazon-corretto-headless
   export DB_URL="jdbc:mysql://<RDS_ENDPOINT>:3306/expense_tracker?createDatabaseIfNotExist=true&useSSL=true"
   export DB_USER=admin DB_PASSWORD=... JWT_SECRET=$(openssl rand -base64 32)
   nohup java -jar expense-tracker-1.0.0.jar > app.log 2>&1 &
   ```
   (For a permanent setup, run it as a systemd service with those env vars.)
6. Open `http://<EC2_IP>:8080`.

**Always set a fresh `JWT_SECRET` and a strong `ADMIN_PASSWORD` in production.**
