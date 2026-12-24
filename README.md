# Health and wellness desktop application

A JavaFX and MySQL desktop application, built by a student team at ESPRIT (Tunisia) in 2023.

## Features

- User accounts, with password reset by email
- Doctors and appointments, with an SMS after a booking
- Events and reservations, with a confirmation email
- A shop with a cart, Stripe payment in test mode, and a PDF of the order
- A mood journal
- Posts and comments

## Technologies

Java, JavaFX, MySQL (JDBC), Stripe, Twilio, JavaMail, iText, NetBeans.

## Configuration

The application reads its secrets from environment variables:

| Variable | Use |
|---|---|
| `MAIL_USER`, `MAIL_PASSWORD` | Account that sends the emails |
| `MAIL_NOTIFY` | Address that gets the mood messages |
| `STRIPE_SECRET_KEY`, `STRIPE_PUBLIC_KEY` | Stripe test keys |
| `TWILIO_ACCOUNT_SID`, `TWILIO_AUTH_TOKEN`, `SMS_FROM`, `SMS_TO` | SMS |
| `PASSWORD_AES_KEY` | Key for the stored passwords (16, 24 or 32 characters) |

The database is `pidevfinal1` on a local MySQL server.

## Known limits

- The SQL file of the database and the list of libraries are missing, so the project does not start from a clean copy.
- The passwords are encrypted, but they must be hashed (with bcrypt, for example).
