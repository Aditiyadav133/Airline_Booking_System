# Airline Booking Frontend

Production-oriented React/Vite frontend for the provided Spring Boot Airline Booking System.

## Stack

- React
- Vite
- React Router
- Axios
- Tailwind CSS
- JavaScript / JSX

## Run locally

1. Start the Spring Boot backend on `http://localhost:8080` (or set another target).
2. Copy `.env.example` to `.env` if you want to override defaults.
3. Install and run:

```bash
npm install
npm run dev
```

The default development setup uses `VITE_API_BASE_URL=/api` and proxies `/api` to `http://localhost:8080`. This keeps refresh-cookie traffic same-origin from the browser's point of view.

## Environment variables

```env
VITE_API_BASE_URL=/api
VITE_DEV_PROXY_TARGET=http://localhost:8080
```

`VITE_API_BASE_URL` may instead be a full safe browser-visible backend URL ending in `/api`. Never place JWT secrets, Razorpay secret keys, database credentials, Redis credentials, or other server secrets in a `VITE_` variable.

## Backend contracts intentionally NOT called

The frontend does not call:

- `POST /api/seats/hold` — Create Booking already performs seat holding internally.
- `POST /api/bookings/{bookingId}/confirm` — confirmation must result from successful Razorpay backend verification.

## Profile endpoint compatibility

The user reported adding `GET /api/users/me`. That endpoint is not present in the uploaded ZIP inspected during generation. `userApi.getMyProfile()` prefers `/api/users/me` and falls back to the uploaded backend's `GET /api/users/{userId}` contract when the `/me` request fails.

## Current backend limitations surfaced by the UI

- `AirportResponseDto` uses `id`, while the Airport entity uses `airportId`, and the create mapper does not set the response ID. Admin airport edit/delete and flight creation are disabled if an airport ID is absent rather than guessing it.
- The backend has no standalone payment-status response field. Confirmation labels payment verification only when known during the active frontend verification flow; otherwise it says the status is not separately exposed.
- Booking cancellation does not implement Razorpay refunds. The UI never claims a refund was issued.
- The backend exposes no dashboard statistics API. Admin overview values are derived from existing list/page APIs.
- The backend's direct booking-confirm endpoint can bypass payment verification. This frontend intentionally never exposes or invokes it, but the backend itself should still be fixed before production use.
- The uploaded backend permits public `GET /api/flights/**` and has localhost CORS configured; if another backend build returns 401 on search or seats, the frontend shows the real authentication error and never injects mock data.
