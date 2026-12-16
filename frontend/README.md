# SheScholar frontend

React + Vite frontend for the existing Spring Boot REST API. Backend files are not changed.

## Run locally

In one PowerShell terminal, from the project root:

```powershell
.\mvnw.cmd spring-boot:run
```

In a second PowerShell terminal:

```powershell
cd .\frontend
Copy-Item .env.example .env
npm install
npm run dev
```

Open `http://localhost:5173`. The frontend API origin is configured with `VITE_API_BASE_URL` in `frontend/.env` and defaults to `http://localhost:8080`.

## Existing API integration

The SPA uses the backend's cookie-based HTTP session and CSRF token flow (`GET /api/auth/csrf`, `JSESSIONID`, `X-XSRF-TOKEN`); it does not persist authentication in localStorage.

| Feature | Backend API |
| --- | --- |
| Home data and public scholarships | `GET /api/public/home`, `GET /api/public/scholarships` |
| Register, login, session restore, logout | `POST /api/auth/register`, `POST /api/auth/login`, `GET /api/auth/me`, `POST /api/auth/logout` |
| Student dashboard/profile | `GET /api/student/dashboard`, `GET /api/student/profile`, `PUT /api/student/profile` |
| Scholarship search and applications | `GET /api/student/scholarships`, `POST /api/student/apply/{scholarshipId}`, `GET /api/student/applications` |
| Admin dashboard and reports | `GET /api/admin/dashboard`, `GET /api/admin/reports` |
| Admin students | `GET /api/admin/students` |
| Admin scholarships | `GET/POST /api/admin/scholarships`, `PUT/DELETE /api/admin/scholarships/{id}` |
| Admin application review | `GET /api/admin/applications`, `POST /api/admin/applications/{id}/approve`, `POST /api/admin/applications/{id}/reject` |

The existing API supports listing and searching students, but does **not** expose student update/delete or other student-admin write endpoints. Accordingly, the student directory is read-only. Adding those management actions requires backend endpoints.

The backend already allows credentialed CORS from `http://localhost:5173` and `http://127.0.0.1:5173` for `/api/**`; no security relaxation was made.
