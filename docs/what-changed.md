# What changed in 2026, and why

The original version is in the history, before the commit "build: move to a Maven layout".

## 1. The project did not start

| Problem | Solution |
|---|---|
| The list of libraries was missing. | Maven: `pom.xml` lists them, and Maven downloads them. |
| The SQL file was missing. | `db/schema.sql`, rebuilt by reading each SQL query in the code. |
| Pictures and paths existed only on one Windows PC. | Everything is inside the project (`src/main/resources`). |
| One page was deleted by accident in a merge. | Recovered from the branch `gestion_produit`. |

**Say it simply:** "A project that runs only on my PC is not finished. Now one command starts the database and one command starts the application."

## 2. The architecture

Before, the controllers mixed screen code, SQL, email and rules, and the same code was copied many times. Now there are three layers:

- `gui`: reads the page, shows the result.
- `services`: the rules and the SQL.
- `tools`: shared code (database connections, emails, messages).

`Sql.java` is a small helper. It always closes the connection and always uses `PreparedStatement`. In a Spring project, `JdbcTemplate` does this job.

**Why no Spring here?** The team wrote a JavaFX and JDBC project. A small helper was enough, and the project stays recognisable.

## 3. The stock and the reservations

Before, the code did three steps: read the free places, compare, then write the new number. **Story:** one place is left. Two people click at the same time. Both read "1", and both get the place.

Now, one statement does everything:

```sql
UPDATE product SET quantity = quantity - ? WHERE id = ? AND quantity >= ?
```

MySQL locks the row during the update. The second person changes 0 rows, and the code answers "not enough stock". A **transaction** groups several updates: all of them are saved, or none.

A test starts many reservations at the same time to prove it (`ReservationServiceTest`).

## 4. The order and the payment

Before, the customer paid first, the stock was checked after, and the order was never saved. Now:

1. **Reserve**: take the stock, save the order as "not paid".
2. **Pay**.
3. **Confirm** if it worked, **cancel** if it failed. Cancel gives the stock back.

Why is the payment outside the transaction? Stripe can take several seconds, and an open transaction would block the other customers.

**What is still weak:** if the application stops between steps 1 and 3, the order stays "not paid" and the stock stays reserved. If the network fails after Stripe takes the money, the order is cancelled but paid. A real shop uses the messages that Stripe sends back (webhooks) and a job that cleans old orders.

## 5. Security

| Before | Now | Why |
|---|---|---|
| Passwords encrypted with AES | Hashed with bcrypt | Encryption can be reversed with the key. A hash cannot. |
| SQL built by joining text | `PreparedStatement` | A user could write SQL in a form field (SQL injection). |
| Reset code: predictable, no end date | `SecureRandom`, 10 minutes, 5 tries | A 6-digit code must not be guessed. |
| Everybody saw the moods and journals of everybody | Each person sees only their own | It is health data. |

## 6. Bugs that users could see

- "Add" and "See reservations" on the events page also **deleted** the selected event.
- Editing one comment changed **all** the comments: the SQL had no `WHERE`.
- Editing a profile saved an empty password, so the person could not log in again.
- When the database failed, the page still said "success".
- Prices used `double`, which is not exact. They now use `BigDecimal`.

## 7. The tests

- The service tests use a **real MySQL** that Testcontainers starts in Docker, because the SQL is the risky part.
- `PagesTest` opens each page. FXML files are not compiled, so a wrong name only shows when the page opens. This test found a real mistake during the rework: a deleted controller that the home page still used.
- GitHub runs all of this for each push (`.github/workflows/ci.yml`).

## Questions to prepare

1. What happens if two people buy the last product at the same time?
2. Why bcrypt and not AES?
3. Why is the payment not inside the database transaction?
4. Why test with a real MySQL and not with a fake one?
5. What would you improve next?
