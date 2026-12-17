# eDoctorat — USMBA Fès

The project is split into two folders so the frontend and backend are easy to find:

- `frontend/` — React/Vite application (the legacy Angular app is retained during migration).
- `backend/` — Spring Boot API and ORM models.

## Run locally

Start the existing MySQL database first. For a fresh checkout, copy `backend/src/main/resources/application.properties.example` to `application.properties` and set its environment variables locally. Keep database credentials, the JWT secret, and Google configuration out of Git.

### Backend

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

The API is available at `http://localhost:8080`. The ORM schema is validated, not created or updated.

### Frontend

```powershell
cd frontend
npm start
```

Vite normally serves the app at `http://localhost:5173`. The frontend defaults to the local backend URL; configure `VITE_API_URL` in `frontend/.env.local` only if the API runs elsewhere.

## Verify builds

```powershell
cd frontend
npm run build
cd ..\backend
.\mvnw.cmd test
```

The backend validates the existing ORM schema and is not configured to create or update database tables.
