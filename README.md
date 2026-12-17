# Price Watchdog

Price Watchdog tracks products you want to buy and the price you're willing to pay for them.
Add a product page from Amazon, Target, Walmart or eBay along with a target price. The app checks the
current price every 4 hours, and your dashboard highlights every product that has dropped to your target.

It is a full-stack app: a **React** frontend talks to a **Spring Boot** REST API, which stores data in
**MySQL** and gets prices through **SerpApi**.

---

## Contents

- [Features](#features)
- [Tech stack](#tech-stack)
- [How it works](#how-it-works)
- [Project structure](#project-structure)
- [Getting started](#getting-started)
  - [1. Prerequisites](#1-prerequisites)
  - [2. Clone the repository](#2-clone-the-repository)
  - [3. Set up MySQL](#3-set-up-mysql)
  - [4. Get a SerpApi key](#4-get-a-serpapi-key)
  - [5. Create a JWT secret](#5-create-a-jwt-secret)
  - [6. Run the backend](#6-run-the-backend)
  - [7. Run the frontend](#7-run-the-frontend)
  - [8. Try it out](#8-try-it-out)
- [Supported stores](#supported-stores)
- [Configuration reference](#configuration-reference)
- [API reference](#api-reference)
- [Running the tests](#running-the-tests)
- [Security](#security)
- [Troubleshooting](#troubleshooting)
- [Known limitations and future work](#known-limitations-and-future-work)
- [License](#license)

---

## Features

- **Accounts:** register and log in with email and password. Passwords are stored as BCrypt hashes.
- **JWT authentication:** the backend issues a signed token, valid for 60 minutes. When it expires, the
  frontend logs you out and sends you to the login page.
- **Private product lists:** each user can only see, edit and delete their own products.
- **Full CRUD:** add, edit and delete tracked products from the dashboard.
- **Automatic price checks:** a scheduled job checks every product's price every 4 hours.
- **Target price alerts on the dashboard:** a product whose price drops to or below your target is
  highlighted with a "Target price reached!" badge.
- **Store validation:** links from unsupported stores are rejected with a clear message.
- **Safe fetching:** every outgoing request goes through an SSRF-protected HTTP client (see [Security](#security)).

## Tech stack

| Layer | Technology |
|---|---|
| Frontend | React 19, Vite 8, React Router 7 |
| Backend | Java 21, Spring Boot 4.2 (Web MVC, Data JPA, Validation, Security) |
| Auth | Spring Security OAuth2 Resource Server, HS256 JWTs (Nimbus), BCrypt |
| Database | MySQL 8 (schema created automatically by Hibernate) |
| Prices | [SerpApi](https://serpapi.com) product APIs, Jackson 3 for JSON, jsoup for HTML |
| Scheduling | Spring `@Scheduled` (cron) |
| Build | Maven (wrapper included), npm |

## How it works

```
 React (Vite, :5173)                          Spring Boot (:8080)                       MySQL (:3306)
┌───────────────────────┐   fetch + JWT   ┌────────────────────────────────┐   JPA   ┌──────────────┐
│ Login / Register      │ ──────────────▶ │ /api/auth/**   (public)        │ ──────▶ │ users        │
│ Dashboard (CRUD)      │ ◀────────────── │ /api/products  (JWT required)  │ ◀────── │ products     │
└───────────────────────┘      JSON       │                                │         └──────────────┘
                                          │ PriceCheckScheduler (every 4h) │
                                          │   └─ PriceCheckService         │  HTTPS  ┌──────────────┐
                                          │        └─ PriceFetcherRegistry │ ──────▶ │ SerpApi      │
                                          │             ├─ Amazon / Target │         └──────────────┘
                                          │             ├─ Walmart / eBay  │
                                          │             └─ books.toscrape  │
                                          └────────────────────────────────┘
```

1. The user logs in. The backend checks the password and returns a JWT, and the frontend saves it in
   `localStorage`.
2. Every API call sends the token as `Authorization: Bearer <token>`. The backend reads the user id from
   the token, so a user can only ever reach their own products.
3. Every 4 hours, `PriceCheckScheduler` runs `PriceCheckService.checkAll()`. For each product,
   `PriceFetcherRegistry` picks the fetcher that supports the product's URL. The fetcher gets the
   price (from SerpApi, or by scraping the books.toscrape practice site) and saves it along with the time
   of the check.
4. The dashboard shows the current price, when it was last checked, and the "Target price reached!" badge.

## Project structure

```
Price-Watchdog-FullStack/
├── backend/                         Spring Boot API
│   ├── pom.xml
│   ├── mvnw, mvnw.cmd               Maven wrapper (no Maven install needed)
│   └── src/
│       ├── main/java/com/pricewatchdog/backend/
│       │   ├── controller/          REST endpoints (AuthController, ProductController)
│       │   ├── dto/                 Request/response records
│       │   ├── exception/           Custom exceptions + GlobalExceptionHandler (JSON errors)
│       │   ├── model/               JPA entities (User, Product)
│       │   ├── pricecheck/          Scheduler, PriceCheckService, fetchers, SerpApiClient, SafeHttpFetcher
│       │   ├── repository/          Spring Data repositories
│       │   ├── security/            SecurityConfig, JwtConfig, TokenService, CurrentUserService
│       │   └── service/             AuthService, ProductService
│       ├── main/resources/application.properties
│       └── test/                    Unit tests + saved SerpApi sample responses
└── price-watchdog/                  React frontend
    ├── package.json
    └── src/
        ├── api/                     client.js (fetch wrapper), auth.js, products.js
        ├── auth/                    AuthContext (login state), ProtectedRoute
        ├── components/              Pages and UI (Login, Register, Dashboard, ProductCard, ...)
        └── styling/                 CSS
```

---

## Getting started

These steps take you from a fresh clone to the app running on your machine. They are written for
macOS/Linux; Windows notes are included where commands differ.

### 1. Prerequisites

| Tool | Version | Check with |
|---|---|---|
| Java JDK | **21** | `java -version` |
| Node.js | **22.12 or newer** (needed by Vite 8) | `node -v` |
| MySQL Server | **8.x** | `mysql --version` |
| Git | any | `git --version` |

You don't need to install Maven: the project includes the Maven wrapper (`./mvnw`).

Optional: [IntelliJ IDEA](https://www.jetbrains.com/idea/) to run the backend, and
[MySQL Workbench](https://www.mysql.com/products/workbench/) to look at the database.

On macOS with Homebrew:

```bash
brew install openjdk@21 node mysql
brew services start mysql
```

### 2. Clone the repository

```bash
git clone https://github.com/launchabi/Price-Watchdog-FullStack.git
cd Price-Watchdog-FullStack
```

### 3. Set up MySQL

The backend connects to a database called `price_watchdog` as a MySQL user called `price`
(see `backend/src/main/resources/application.properties`). Create both once.

Open a MySQL shell as root:

```bash
mysql -u root -p
```

Then run these statements. **Choose your own password** in place of `choose-a-password`; you'll give it to
the backend as `DB_PASSWORD` in step 6.

```sql
CREATE DATABASE price_watchdog;
CREATE USER 'price'@'localhost' IDENTIFIED BY 'choose-a-password';
GRANT ALL PRIVILEGES ON price_watchdog.* TO 'price'@'localhost';
FLUSH PRIVILEGES;
EXIT;
```

You don't need to create any tables. Hibernate creates `users` and `products` on the first start
(`spring.jpa.hibernate.ddl-auto=update`).

### 4. Get a SerpApi key

Prices for Amazon, Target, Walmart and eBay come from [SerpApi](https://serpapi.com).

1. Create a free account at <https://serpapi.com/users/sign_up>.
2. Copy your **API key** from <https://serpapi.com/manage-api-key>.

The free plan includes **250 searches per month**. Each product uses **1 search per check**, and checks run
every 4 hours, so each tracked product uses about **180 searches a month**. On the free plan, track about one
product at a time. See [SerpApi usage](#serpapi-usage) for details.

### 5. Create a JWT secret

The backend signs login tokens with a secret key. It must be **Base64** and at least **32 bytes**.
Generate one:

```bash
openssl rand -base64 32
```

Keep the output; it's your `JWT_SECRET`. Anyone with this value can create valid login tokens, so never
commit it or share it.

### 6. Run the backend

The backend reads its three secrets from **environment variables**. They are never written into
`application.properties`, which only contains placeholders such as `${DB_PASSWORD}`.

| Variable | Value |
|---|---|
| `DB_PASSWORD` | The MySQL password you chose in step 3 |
| `JWT_SECRET` | The Base64 string from step 5 |
| `SERPAPI_KEY` | Your SerpApi API key from step 4 |

> **No quotes.** Enter the values exactly as they are. In IntelliJ in particular, quotes become part of the
> value: SerpApi would then reject the key, and the JWT secret would fail to decode.

**Option A: IntelliJ IDEA**

1. Open the `backend` folder (or the whole repository) in IntelliJ and let it import the Maven project.
2. Open `BackendApplication.java` and click the green ▶ next to the class to create a run configuration.
   The first run fails because the variables aren't set yet.
3. Go to **Run → Edit Configurations… → BackendApplication → Environment variables** and enter:
   ```
   DB_PASSWORD=your-mysql-password;JWT_SECRET=your-base64-secret;SERPAPI_KEY=your-serpapi-key
   ```
4. Run it again.

**Option B: Terminal**

```bash
cd backend
export DB_PASSWORD='your-mysql-password'
export JWT_SECRET='your-base64-secret'
export SERPAPI_KEY='your-serpapi-key'
./mvnw spring-boot:run
```

In a shell the quotes are fine: the shell removes them. On Windows PowerShell, use
`$env:DB_PASSWORD="..."` for each variable, then `.\mvnw.cmd spring-boot:run`.

**It's working when** the log ends with `Started BackendApplication` and this command prints `401`, meaning
the API is up and requires login:

```bash
curl -s -o /dev/null -w "%{http_code}\n" http://localhost:8080/api/products
```

### 7. Run the frontend

Open a **second terminal** and leave the backend running.

1. Tell the frontend where the API is. Create the file `price-watchdog/.env.local` containing:
   ```
   VITE_API_URL=http://localhost:8080
   ```
   (`*.local` files are git-ignored.)
2. Install dependencies and start the dev server:
   ```bash
   cd price-watchdog
   npm install
   npm run dev
   ```
3. Open <http://localhost:5173>.

> Use port **5173**. The backend's CORS setting only allows `http://localhost:5173`, so the app won't
> work on another port. If Vite says 5173 is busy, stop whatever is using it.

### 8. Try it out

1. Click **Register** and create an account. Passwords must be 8 to 72 characters. You're logged in
   automatically.
2. On the **Dashboard**, click **+ Add Items** and enter a name, a target price and a product URL from a
   [supported store](#supported-stores), for example `https://www.amazon.com/dp/B09XS7JWHH`.
   **Current Price** is optional: if you know today's price, enter it so the card shows a price straight
   away.
3. The new product shows **Last checked: Not checked yet** (and **Current Price: -** if you left it blank).
   The scheduler fills in the real price at the next scheduled check, replacing any price you entered.

**When do checks run?** The schedule is `0 0 */4 * * *`, which means at 00:00, 04:00, 08:00, 12:00, 16:00
and 20:00 in your computer's time zone, not 4 hours after you start the app.

**See a price straight away (for testing).** Temporarily change this line in
`backend/src/main/resources/application.properties` to run every minute:

```properties
app.price-check.cron=0 * * * * *
```

Restart the backend, wait for a log line like `Price check finished: 1 updated, ...`, refresh the
dashboard, then **change the line back** to `0 0 */4 * * *` and restart again. Running every minute
would use up your SerpApi searches within hours. (SerpApi caches identical searches for 1 hour free of
charge, which softens this, but don't leave it on.)

---

## Supported stores

A product URL must be a **product page** (not a search or category page) from one of these stores:

| Store | URL format | ID used | Price comes from |
|---|---|---|---|
| Amazon | `amazon.com/.../dp/B09XS7JWHH` or `/gp/product/<ASIN>` | ASIN (10 characters) | SerpApi `amazon_product` |
| Target | `target.com/p/<name>/-/A-12345678` | TCIN (digits after `A-`) | SerpApi `target_product` |
| Walmart | `walmart.com/ip/<name>/123456789` | Item ID | SerpApi `walmart_product` |
| eBay | `ebay.com/itm/123456789012` | Item ID | SerpApi `ebay_product` (Buy It Now price) |
| Books to Scrape | `books.toscrape.com/catalogue/<book>/index.html` | n/a | Scraped directly (free; good for testing) |

Any other link is rejected with *"We can't track this store yet..."*. Auction-only eBay listings have no
Buy It Now price, so they show "-".

**Adding a store:** create a `@Component` class in `pricecheck/` that implements `PriceFetcher`
(`supports(URI)` and `fetchPrice(URI)`). Spring adds it to the registry automatically. Copy
`AmazonPriceFetcher` and its test as a starting point.

### SerpApi usage

- Each product uses 1 search per check: 6 checks a day, about 180 a month.
- Searches that return an error aren't counted.
- If the key is wrong (HTTP 401) or the monthly quota runs out (HTTP 429), the price check logs
  `Stopping price check: ...` and stops for that run, rather than failing once per product.
- Check your usage on the [SerpApi dashboard](https://serpapi.com/dashboard).

---

## Configuration reference

All in `backend/src/main/resources/application.properties`:

| Property | Default | Meaning |
|---|---|---|
| `spring.datasource.url` | `jdbc:mysql://localhost:3306/price_watchdog` | Database location |
| `spring.datasource.username` | `price` | MySQL user |
| `spring.datasource.password` | `${DB_PASSWORD}` | From the environment variable |
| `spring.jpa.hibernate.ddl-auto` | `update` | Creates/updates tables automatically |
| `app.jwt.secret` | `${JWT_SECRET}` | Base64 HMAC key for signing tokens |
| `app.jwt.expiration-minutes` | `60` | How long a login lasts |
| `app.price-check.cron` | `0 0 */4 * * *` | Price check schedule (Spring cron: sec min hour day month weekday) |
| `app.serpapi.key` | `${SERPAPI_KEY}` | SerpApi API key |

Frontend: `price-watchdog/.env.local` sets `VITE_API_URL`, the backend's base URL. Restart `npm run dev`
after changing it.

---

## API reference

Base URL: `http://localhost:8080`. All bodies are JSON. Endpoints under `/api/products` need the header
`Authorization: Bearer <token>`.

| Method | Path | Auth | Body | Success | Errors |
|---|---|---|---|---|---|
| POST | `/api/auth/register` | No | `{ "email", "password" }` | `201`, no body | `400` validation, `409` email in use |
| POST | `/api/auth/login` | No | `{ "email", "password" }` | `200` `{ "token" }` | `401` invalid email or password |
| GET | `/api/products` | Yes | none | `200` list of products | `401` |
| POST | `/api/products` | Yes | `{ "name", "url", "targetPrice", "currentPrice"? }` | `201` product | `400`, `401` |
| PUT | `/api/products/{id}` | Yes | `{ "name", "url", "targetPrice" }` | `200` product | `400`, `401`, `404` |
| DELETE | `/api/products/{id}` | Yes | none | `204` | `401`, `404` |

A product looks like this:

```json
{
  "id": 19,
  "name": "Sony WH-1000XM5",
  "url": "https://www.amazon.com/dp/B09XS7JWHH",
  "currentPrice": 204.99,
  "targetPrice": 250.00,
  "lastCheckedAt": "2026-12-15T13:07:11.737682Z"
}
```

`currentPrice` is optional when creating a product (the price the user saw), and is otherwise `null` until
the first check. After creation only the scheduler changes it: `currentPrice` in a `PUT` body is ignored.
`lastCheckedAt` stays `null` until the scheduler has checked the product. Changing a product's URL clears both.

Errors use the standard `ProblemDetail` format. Validation errors list each field:

```json
{ "status": 400, "title": "Bad Request", "detail": "Validation Failed",
  "errors": { "password": "size must be between 8 and 72" } }
```

A product that doesn't exist and a product that belongs to someone else both return `404`, so the API
never reveals which products exist.

**Example with curl:**

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"you@example.com","password":"your-password"}' | sed -E 's/.*"token":"([^"]+)".*/\1/')

curl -s http://localhost:8080/api/products -H "Authorization: Bearer $TOKEN"
```

---

## Running the tests

The store fetchers have unit tests that run without a database, the internet or any secrets. They read
real saved SerpApi responses from `backend/src/test/resources/serpapi/`.

```bash
cd backend
./mvnw test -Dtest='*PriceFetcherTest'
```

`BackendApplicationTests` starts the whole application, so it needs MySQL running and the three environment
variables set. Run it (or `./mvnw test` for everything) from a terminal or run configuration that has them.

Frontend lint and production build:

```bash
cd price-watchdog
npm run lint
npm run build
```

---

## Security

- **Passwords** are hashed with BCrypt; the plain password is never stored or logged.
- **Stateless JWT auth** (HS256): no server sessions. The token's subject is the user id, and every
  product query is filtered by it.
- **Same error for wrong email and wrong password**, so the login form can't be used to discover accounts.
- **CORS** allows only the frontend origin `http://localhost:5173`.
- **Secrets only in environment variables:** `application.properties` contains placeholders only.
  `.env.local` is git-ignored.
- **SSRF protection** (`SafeHttpFetcher`): the server fetches URLs that users supply, so every request,
  including every redirect, is checked. Only `http`/`https` is allowed; hosts that resolve to loopback,
  private, link-local or multicast addresses are blocked; redirects are followed manually (at most 3)
  and re-checked; responses are capped at 2 MB with 5 s connect and 10 s request timeouts.
- **The SerpApi key is never logged.** Error messages only include the host name.

---

## Troubleshooting

| Problem | Fix |
|---|---|
| Backend: `Could not resolve placeholder 'DB_PASSWORD'` (or `JWT_SECRET`, `SERPAPI_KEY`) | The environment variable isn't set in the run configuration or terminal you started the backend from. |
| Backend: `Access denied for user 'price'@'localhost'` | Wrong `DB_PASSWORD`, or the MySQL user from step 3 doesn't exist. |
| Backend: `Unknown database 'price_watchdog'` | Run the `CREATE DATABASE` statement from step 3. |
| Backend: `Communications link failure` | MySQL isn't running (`brew services start mysql`). |
| Backend: `Illegal base64 character` | `JWT_SECRET` isn't valid Base64 (often quotes in IntelliJ). Generate a new one with `openssl rand -base64 32`. |
| Backend: `Port 8080 was already in use` | Another backend instance is still running. Stop it first. |
| Browser: `Failed to fetch` or a CORS error | The backend isn't running, or the frontend isn't on `http://localhost:5173`. |
| Console: `VITE_API_URL is not set` | Create `price-watchdog/.env.local` (step 7) and restart `npm run dev`. |
| Logged out right after logging in | The backend was restarted with a different `JWT_SECRET`, so old tokens are invalid. Log in again. |
| Price stays "-" | Wait for the next scheduled check (see step 8). Check the backend log for `Price check finished` or `Stopping price check`. |
| Log: `Stopping price check: SerpApi rejected the API key (401)` | Wrong `SERPAPI_KEY` (check for quotes). |
| Log: `SerpApi search limit reached (429)` | The monthly quota is used up. Track fewer products or wait for the reset. |
| Adding a product: "We can't track this store yet" | Use a product page URL from a [supported store](#supported-stores). |

---

## Known limitations and future work

- **SerpApi quota:** the free plan covers about one product checked every 4 hours.
- **No email notifications yet:** the target-price alert is shown on the dashboard only.
  (`spring-boot-starter-mail` is already a dependency, ready for this.)
- **Fixed schedule:** every product is checked every 4 hours. A per-user check interval is planned.
- **DNS rebinding:** `SafeHttpFetcher` resolves and checks a host, then the HTTP client resolves it again.
  A malicious DNS server could return a different address the second time.
- **Local development setup only:** the CORS origin and API URL are set for `localhost`. Deploying needs
  production values for both, HTTPS, and a production database.
- **Tokens in `localStorage`:** simple and common for single-page apps, but readable by any script on the
  page. An HttpOnly cookie would be safer against XSS.

## License

MIT. See [LICENSE](LICENSE).
