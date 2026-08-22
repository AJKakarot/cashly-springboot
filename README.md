# Cashly

Personal finance PWA — log money by **voice or text**, track transactions, debts, budgets, investments, and get AI insights. INR-first, dark UI, mobile-style bottom nav.

## What it does

| Page | Features |
|------|----------|
| `/` Dashboard | Income/expense/net balance, charts, transaction list, AI insights |
| `/add` | Mic → Whisper + AI parse, text parse, manual entry, receipt upload, split expenses |
| `/debts` | Lent/borrowed tracking, settle, WhatsApp reminders |
| `/budgets` | Per-category monthly budgets |
| `/investments` | Portfolio with returns |
| `/settings` | Profile, CSV export, optional Groq key override, sign out |
| `/login` | Email register/login + Google sign-in |

## Architecture

```
frontend/  :3000  ──Bearer JWT──►  backend/  :8080  ──►  PostgreSQL  :5432
     │                                    │
     └─ Next.js App Router                └─ Spring Boot monolith (Controller → Service → Repository)
```

- No Next.js API routes for finance data — frontend calls Spring REST directly (`frontend/src/lib/apiClient.ts`, `frontend/src/hooks/useFinance.ts`)
- Auth: JWT in `localStorage` + cookie (middleware guards pages; API uses `Authorization` header)
- DB migrations: Flyway (`backend/src/main/resources/db/migration/`)

## Stack

| Layer | Tech |
|-------|------|
| Frontend | Next.js 15, React 19, Tailwind 4, Recharts, TypeScript |
| Backend | Java 17, Spring Boot 3.3.5, Spring Security, JPA, JWT (jjwt 0.12) |
| Database | PostgreSQL + Flyway |
| AI | Groq — `openai/gpt-oss-120b` (parse), `whisper-large-v3-turbo` (voice) |
| Uploads | Cloudinary (receipts via backend) |
| Auth | BCrypt + JWT, Google ID token verification |

## Project layout

```
Cashly/
├── backend/
│   ├── src/main/java/com/cashly/
│   │   ├── controller/     # REST API
│   │   ├── service/        # business logic + AiService, GoogleAuthService
│   │   ├── entity/         # User, Transaction, Debt, Budget, Investment
│   │   ├── security/       # JWT filter, SecurityConfig
│   │   └── CashlyApplication.java   # loads backend/.env via dotenv-java
│   ├── src/main/resources/application.yml
│   ├── docker-compose.yml  # postgres + backend (optional)
│   └── pom.xml
└── frontend/
    ├── src/app/            # pages
    ├── src/components/     # Dashboard, AddTransaction, etc.
    ├── src/hooks/useFinance.ts
    └── src/lib/apiClient.ts
```

## Run locally

### 1. PostgreSQL

Use **pgAdmin/local Postgres** or Docker:

```bash
cd backend
docker compose up -d postgres   # optional — reads credentials from backend/.env
```

Create database `cashly` if using local Postgres.

### 2. Backend

Create `backend/.env`:

```env
DATABASE_URL=jdbc:postgresql://localhost:5432/cashly
DATABASE_USERNAME=your_user
DATABASE_PASSWORD=your_password
JWT_SECRET=at-least-32-characters-long-random-string
CORS_ALLOWED_ORIGINS=http://localhost:3000

# optional
GOOGLE_CLIENT_ID=
GROQ_API_KEY=
GROQ_CHAT_MODEL=openai/gpt-oss-120b
CLOUDINARY_CLOUD_NAME=
CLOUDINARY_API_KEY=
CLOUDINARY_API_SECRET=
```

```bash
cd backend
mvn spring-boot:run
```

`CashlyApplication` auto-loads `backend/.env`. Flyway runs V1–V3 migrations on startup.

### 3. Frontend

Create `frontend/.env`:

```env
NEXT_PUBLIC_API_URL=http://localhost:8080
NEXT_PUBLIC_GOOGLE_CLIENT_ID=   # same Web client ID as backend
```

```bash
cd frontend
npm install
npm run dev
```

Open http://localhost:3000 → register or sign in.

### Docker (full stack)

```bash
cd backend
docker compose up --build
```

Overrides `DATABASE_URL` to `postgres:5432` inside the compose network.

## API (summary)

Public (`/api/auth/**`):

- `POST /api/auth/register` — `{ email, password, name? }`
- `POST /api/auth/login` — `{ email, password }`
- `POST /api/auth/google` — `{ idToken }`

Protected (Bearer JWT required):

- CRUD — `/api/transactions`, `/api/debts`, `/api/budgets`, `/api/investments`
- AI — `POST /api/ai/parse-text`, `/api/ai/parse-audio`, `/api/ai/insights`
- `POST /api/upload` — receipt image (multipart)
- `GET /api/export/{csv,debts,investments,all}`
- `GET /api/auth/me`, `PUT /api/auth/preferences`

## AI parsing

Natural language in English, Hindi, or Hinglish → structured transaction or debt.

- **Text:** `"chai 200"`, `"gave Rahul 500"`
- **Voice:** mic records audio → Groq Whisper transcribes → same parse pipeline
- **Insights:** dashboard summary → 3 short tips

Server uses `GROQ_API_KEY` from `.env`. User can override via Settings (`localStorage` `groq_api_key`).

## Auth flow

1. Login/register or Google → backend returns `{ token, user }`
2. Frontend stores token in `localStorage` + `cashly_token` cookie
3. API calls send `Authorization: Bearer <token>`
4. Next.js middleware checks cookie for protected pages

## Database tables

`users`, `user_preferences`, `transactions`, `debts`, `budgets`, `investments`

Enums: transaction type (Income/Expense/Transfer), debt type (Lent/Borrowed), debt status (Pending/Settled).

## Tests

```bash
cd backend && mvn test
```

- `AuthServiceTest` — register, login, duplicate email
- `TransactionControllerTest` — JWT-protected CRUD

## Notes

- `.env` files are gitignored — never commit secrets
- Default currency: **INR**
- Receipt uploads need Cloudinary configured; AI works with `GROQ_API_KEY` only
- If opening app via LAN IP, add it to `CORS_ALLOWED_ORIGINS` and `allowedDevOrigins` in `frontend/next.config.ts`
