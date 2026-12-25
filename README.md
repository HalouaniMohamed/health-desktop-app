# Health and wellness desktop application

[![CI](../../actions/workflows/ci.yml/badge.svg)](../../actions/workflows/ci.yml)

A desktop application for a mental health centre: appointments, events, a shop, a forum and a mood journal. It shows how an old student project was made to run again, with a clean architecture, transactions and automatic tests.

![The shop page](docs/images/shop.png)

## Run it

You need Java 17 or later, Maven and Docker.

```bash
cp .env.example .env          # then write a password in .env
docker compose up -d --wait   # MySQL, with tables and demo data
set -a; . ./.env; set +a      # give the password to the application
mvn javafx:run
```

On Windows, use Git Bash for these commands.

Demo accounts: `admin@example.com`, `medecin@example.com`, `patient@example.com`. The password is `demo-password`.

## Test it

```bash
mvn verify
```

The tests start their own MySQL in Docker. They also open every page of the application, so on a Linux server without a screen, use `xvfb-run -a mvn verify`.

## How it works

```mermaid
flowchart LR
  P[Pages: FXML] --> C[gui: controllers]
  C --> S[services: rules and SQL]
  S --> D[(MySQL)]
  S --> G{PaymentGateway}
  G --> Stripe
  G --> Demo[Demo mode]
```

- **Three layers.** A controller reads the page and calls a service. Only the services contain SQL.
- **The stock cannot go below zero.** One SQL statement checks and takes the stock: `UPDATE ... WHERE quantity >= ?`. The reservations of events work the same way.
- **An order takes the stock first, then the payment.** If the payment fails, the stock comes back.
- **Passwords are hashed with bcrypt**, so nobody can read them, not even with the database.
- **Payment is an interface.** Without a Stripe key, the application uses a demo mode that takes no money.
- **All secrets come from environment variables.**

[What changed in 2026, and why](docs/what-changed.md) explains each choice.

## Optional services

| Variables | Use |
|---|---|
| `STRIPE_SECRET_KEY` | Payment with a Stripe test key |
| `MAIL_HOST`, `MAIL_PORT`, `MAIL_USER`, `MAIL_PASSWORD` | Emails: password reset, reservations |
| `TWILIO_ACCOUNT_SID`, `TWILIO_AUTH_TOKEN`, `SMS_FROM`, `SMS_TO` | SMS after a booking |
| `UPLOAD_DIR` | Folder of the pictures (default: `upload`) |
| `DB_URL`, `DB_USER` | Another database |

## Limits

- Stripe, Twilio and email were not tested with real accounts.
- Card numbers pass through the application. A real shop must use the payment page of Stripe instead.
- The roles are checked in the pages, not in the services. Anyone can register as a doctor, and a doctor sees all the appointments.
- The original SQL file was lost. `db/schema.sql` was rebuilt from the code.
- The pages have a fixed size, made for a 1600×900 screen. The "Actualités" page does not exist.

## Credits

Student team project, ESPRIT (Tunisia), 2023. Authors in the Git history: Mohamed Halouani, ZouaouiMaryem, souhasghaier, MeriemBouchahoua, rayenbac and moezbouamoud.

The 2026 rework (build, database, services, tests) was written with Claude, an AI assistant. The commits say so.
