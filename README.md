# JobPilot API

**Job Application Tracker — Spring Boot REST API**

Built with Java 17 + Spring Boot 3.2 + PostgreSQL + JWT Auth

---

## 🚀 Deploy to Railway (5 minutes)

### Step 1 — Push to GitHub
```bash
git init
git add .
git commit -m "Initial JobPilot API"
git remote add origin https://github.com/YOUR_USERNAME/jobpilot-api.git
git push -u origin main
```

### Step 2 — Create Railway Project
1. Go to [railway.app](https://railway.app) → New Project
2. Click **Deploy from GitHub repo** → select `jobpilot-api`
3. Railway auto-detects it as a Maven/Java project

### Step 3 — Add PostgreSQL
1. In Railway dashboard → **+ New** → **Database** → **PostgreSQL**
2. Railway automatically injects `DATABASE_URL` into your app ✅

### Step 4 — Set Environment Variables
In Railway → Variables tab, add:
```
JWT_SECRET=your-super-secret-key-min-32-characters-long
ALLOWED_ORIGINS=https://your-frontend-domain.com,http://localhost:3000
PORT=8080
```

### Step 5 — Deploy
Railway auto-builds and deploys. Done! 🎉

---

## 📡 API Endpoints

### Auth
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/login` | Login, get JWT token |

### Applications (requires Bearer token)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/applications` | List all (supports ?status=&source=&q=) |
| GET | `/api/applications/{id}` | Get single application |
| POST | `/api/applications` | Create application |
| PATCH | `/api/applications/{id}` | Update application |
| DELETE | `/api/applications/{id}` | Delete application |
| GET | `/api/applications/analytics` | Dashboard analytics |

### Notes / Reminders / Interviews
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/applications/{id}/notes` | Add note |
| DELETE | `/api/applications/{id}/notes/{noteId}` | Delete note |
| POST | `/api/applications/{id}/reminders` | Add reminder |
| POST | `/api/applications/{id}/interviews` | Add interview round |

### Browser Extension Sync
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/sync/capture` | Auto-capture job from Naukri/LinkedIn/Indeed |

---

## 📖 Swagger UI
Visit `/swagger-ui.html` on your deployed URL to test all APIs interactively.

---

## 🛠️ Local Development

```bash
# Prerequisites: Java 17, Maven, PostgreSQL

# 1. Create local database
createdb jobpilot

# 2. Set environment variable
export DATABASE_URL=jdbc:postgresql://localhost:5432/jobpilot
export JWT_SECRET=local-dev-secret-key-change-in-prod

# 3. Run
mvn spring-boot:run
```

---

## 🗄️ Database Schema

| Table | Purpose |
|-------|---------|
| `users` | User accounts |
| `applications` | Job applications |
| `notes` | Notes per application |
| `interview_rounds` | Interview tracking |
| `reminders` | Follow-up reminders |
| `contacts` | People at companies |
| `sync_log` | Browser extension sync log |

---

## 🔮 Roadmap

- [x] V1 — REST API (this)
- [ ] V2 — React frontend
- [ ] V3 — Chrome extension for Naukri/LinkedIn auto-sync
- [ ] V4 — React Native mobile app
- [ ] V5 — AI resume match scoring
- [ ] V6 — WhatsApp reminder notifications

---

## Tech Stack
- **Java 17** + **Spring Boot 3.2**
- **PostgreSQL** (Railway hosted)
- **JWT** authentication
- **Flyway** database migrations
- **Swagger / OpenAPI** documentation
- **Railway.app** deployment
