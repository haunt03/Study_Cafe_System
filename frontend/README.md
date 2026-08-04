# Study Cafe — Frontend

React + Vite + TypeScript UI for the Study Cafe Management system.

## Prerequisites

- Node.js 20+
- Backend running at `http://localhost:8080`

## Setup & run

```bash
cd frontend
npm install
npm run dev
```

Open [http://localhost:5173](http://localhost:5173).

The dev server proxies `/api` to the backend (`vite.config.ts`).

## Demo login

- **Email:** `admin@studycafe.local`
- **Password:** `Admin@123`

## Build

```bash
npm run build
npm run preview   # optional — serve production build
```

## Pages

| Route        | Description                          |
| ------------ | ------------------------------------ |
| `/login`     | Sign in                              |
| `/register`  | Create customer account              |
| `/floor`     | Table grid by status                 |
| `/booking`   | Create booking                       |
| `/pos`       | Check-in, order, pay (staff+)        |
| `/dashboard` | Revenue & occupancy                  |
| `/menu`      | Menu list (manager+)                 |

Navigation items are shown based on JWT roles decoded from the access token.
