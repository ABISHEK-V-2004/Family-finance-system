# The Household Ledger — Family Finance UI

A React (Vite) frontend for the `family-finance-system` microservices backend.

## Design

Built around a "household passbook" identity rather than a generic fintech
dashboard: ink-navy sidebar, warm parchment canvas, a single brass accent,
and a signature "ledger stamp" badge used for roles, tags, and the net
balance figure. Amounts are set in monospace (IBM Plex Mono) to read like
register entries; headings use Fraunces for a ledger-stamp character.

## Prerequisites

- Node.js 18+ and npm
- The `family-finance-system` backend running with the API Gateway on
  `http://localhost:8080` (Eureka + all 5 business services registered)

## Setup

```bash
npm install
npm run dev
```

Opens at `http://localhost:5173`. The gateway URL is set in `.env`:

```
VITE_API_BASE_URL=http://localhost:8080
```

Change this if your gateway runs elsewhere.

## Logging in

- **Admin** (seeded automatically by the backend's `AdminBootstrap`):
  `admin@familyfinance.com` / `Admin@123`
- Or register a new account from `/register` — every self-registered user
  becomes a `MEMBER`; there's no way to create a second admin from the UI
  (matches the backend, which only ever seeds one).

## Pages

| Route | Talks to | Notes |
|---|---|---|
| `/login`, `/register` | Auth Service | Public, no token needed |
| `/dashboard` | Report Service | Net balance, income/expense split |
| `/family` | Family Service | List, add, edit family members |
| `/transactions` | Transaction Service | Income/expense tabs |
| `/finance` | Finance Service | Loan/saving/pawn-gold — see note below |
| `/reports` | Report Service | Current month's breakdown |

**Finance page note:** `finance-service` currently only exposes `POST`
endpoints (no `GET` to list existing loans/savings/pawn-gold records), so
that page shows a session-only running list of what you've submitted, not
a persisted fetch. If you add list endpoints to the backend later, swap
the session state in `src/pages/Finance.jsx` for a real fetch — the UI
shape is already built to drop that in.

## Household ID

The backend has no "create a family" endpoint — `familyId` is just a
grouping key every service accepts. The sidebar's "Household" field lets
you switch which id you're viewing/recording against (defaults to `1`,
persisted in `localStorage`).

## Build for production

```bash
npm run build
```

Outputs static files to `dist/` — serve with any static host, or drop
into `api-gateway`'s static resources if you'd rather serve it from there.

## Project structure

```
src/
  api/          axios client + typed endpoint functions per service
  context/      AuthContext (JWT/session), HouseholdContext (active familyId)
  components/   Sidebar, ProtectedRoute, Stamp badge, EmptyState
  pages/        Login, Register, Dashboard, FamilyMembers, Transactions, Finance, Reports
  utils/        currency/date formatting
  index.css     design tokens + every component style
```
