# Authsystem

A Spring Boot authentication starter with email OTP verification, BCrypt password hashing, JWT sessions, a protected profile endpoint, and a small browser client served from the same application. it was my IV-1 Mini Project,

## Run locally

```bash
./mvnw spring-boot:run
```

Open [http://localhost:8080](http://localhost:8080). With no SMTP host configured, registration prints the OTP in the application log for local development.

## Configuration

Set these environment variables for a real deployment:

```bash
export DATABASE_URL='jdbc:mysql://localhost:3306/authsystem'
export DATABASE_USERNAME='authsystem'
export DATABASE_PASSWORD='use-a-secret'
export JWT_SECRET='at-least-32-random-characters'
export MAIL_HOST='smtp.example.com'
export MAIL_USERNAME='smtp-user'
export MAIL_PASSWORD='smtp-password'
export MAIL_FROM='no-reply@example.com'
```

For Gmail, use `smtp.gmail.com`, port `587`, and a Gmail App Password (not your normal Gmail password):

```bash
export MAIL_HOST='smtp.gmail.com'
export MAIL_PORT='587'
export MAIL_USERNAME='your-gmail-address@gmail.com'
export MAIL_PASSWORD='your-16-character-app-password'
export MAIL_FROM='your-gmail-address@gmail.com'
```

Create the App Password from your Google Account's **Security → 2-Step Verification → App passwords** page. After setting these variables, restart the application so Spring Boot loads them. If `MAIL_HOST` is left empty, the OTP is printed in the application log instead of being emailed.

The default test configuration uses H2, so `./mvnw test` does not require MySQL or an SMTP server.

## API

- `POST /api/auth/register` — `{ "email", "password" }`
- `POST /api/auth/verify` — `{ "email", "otp" }`
- `POST /api/auth/login` — returns a JWT
- `GET /api/auth/me` — requires `Authorization: Bearer <token>`
- `POST /api/auth/logout` — revokes the current token in this process
