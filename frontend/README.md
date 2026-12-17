# E-doctorat — USMBA Fès

The frontend is being migrated from Angular to React. The React/Vite app includes the public homepage, language selection, candidate registration and sign-in, Google sign-in for staff, and role-specific read views for candidate, professor, laboratory director, and pole director. The existing Angular app remains available as a fallback while remaining workflows are completed.

## Run the React app

```bash
npm install
npm start
```

The development server is available at the URL printed by Vite (normally `http://localhost:5173`).

## Build

```bash
npm run build
```

This type-checks the React application and creates a production build in `dist`.

## Configuration

The frontend uses the Spring Boot API in the sibling `backend/` folder by default at `http://localhost:8080`. To point it at another backend, set `VITE_API_URL` before starting or building the app.

Copy `.env.example` to `.env.local` and set `VITE_GOOGLE_CLIENT_ID` to the Google OAuth **client ID** (this is public configuration, not a secret). For local Vite development, authorize `http://localhost:5173` in Google Cloud and open the app using that same hostname; `localhost` and `127.0.0.1` are different origins. For production, authorize the exact HTTPS origin used by the app.

`VITE_STAFF_GOOGLE_AUTH_ENDPOINT` can override the default `/api/public/auth/google` endpoint. The Spring Boot backend validates Google ID tokens and only issues tokens for active accounts whose verified email exists in `auth_user`. Its protected routes enforce the role-specific `/api/{role}/**` prefixes.

The client sends Google’s ID token to this endpoint; never put a Google OAuth client **secret** in a `VITE_` variable or in browser code. Use HTTPS for the deployed frontend and API. For stronger protection than the existing JWT/local-storage contract, the backend should migrate access and refresh tokens to secure, HttpOnly, SameSite cookies.

## Authentication flow

- Candidates sign in with their registered email and password. The frontend fetches the user profile using the returned access token and requires the `candidat` role before navigating.
- Professor, laboratory director, and pole director use Google sign-in. A Google account alone never grants application access.
- Role checks use the server-provided groups, with the existing `directeur_scolarite` group and the report’s `SCOLARITE` group both recognized for scolarity.
- Protected routes re-fetch the profile from the backend. API calls send the bearer token, refresh it once after an authorization expiry, and clear the session when the backend rejects the refresh.
- Logging out removes the e-doctorat access token, refresh token, and cached user profile. Backend authorization is still required on every protected API endpoint; frontend route guards are not a substitute for server-side role checks.

The public pages reuse the French, English, Arabic, and Chinese translation files in `src/assets/i18n`.

## Current workflow boundary

The role dashboards currently provide read-only views backed by the available API routes. Candidate applications, the maximum-subject configuration, laboratory CSV import, and assigning subjects to a commission are not enabled: the existing ORM package did not include the `base_config` schema/key or a commission–subject association table. Do not add these features until the professor-provided schema details are available. CED and scolarity workflows remain outside the requested backend scope.

## Angular fallback during migration

The previous application can still be run with `npm run start:angular` and built with `npm run build:angular`. Once its role-based workflows have been migrated and verified in React, the Angular app and its dependencies can be removed.
