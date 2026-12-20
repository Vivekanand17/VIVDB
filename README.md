# AskDB – AI Powered SQL Assistant 🚀

AskDB is a web-based AI tool that converts **natural language questions into accurate SQL queries** across multiple databases. It helps users generate, execute, and visualize SQL without deep SQL expertise.

✅ **This project is successfully hosted and deployed online.**

---

## ✨ Features
- Natural Language → SQL conversion  
- Supports **MySQL, PostgreSQL, SQLite, Oracle**
- Auto schema & ER diagram generation
- Interactive query execution
- Secure and optimized query handling
- Connect to local database and perform operations.

---

## 🛠 Tech Stack
**Frontend:** React.js  
**Backend:** Spring Boot  
**AI API:** Gemini API  
**Database:** MySQL  

---

## ⚙️ How It Works
1. User enters a question in plain English  
2. AI converts it into SQL  
3. Query is validated and executed  
4. Results & schema visualization are shown on the UI  

---

## 🌐 Live Demo
🔗 **Hosted Link:** https://askdbnlp-2-sql.vercel.app/

---
---


---

⭐ If you like this project, don’t forget to star the repo!

## Phase 6: production deployment

Phase 6 adds production containerization, CI validation, and deployment configuration.

Phase 7 adds `docker-compose.dev.yml` for live-development mounts, an optional Redis profile, production dependency and filesystem security scanning, and a protected production deployment gate in GitHub Actions.

### Local production stack

1. Copy `.env.production.example` to `.env` and replace every placeholder with managed secrets.
2. Start the stack with `docker compose -f docker-compose.prod.yml up --build -d`.
3. Open `http://localhost` (or the configured `FRONTEND_PORT`).
4. Check service status with `docker compose -f docker-compose.prod.yml ps`.

The stack contains React/Nginx, Spring Boot, and MySQL. MySQL data is persisted in the `mysql-data` volume. The backend waits for a healthy database, and the frontend proxies `/api` requests to the backend. Never commit `.env` or production secrets.

For development, run `docker compose -f docker-compose.dev.yml up`. Add Redis with `docker compose -f docker-compose.dev.yml --profile redis up`. The CI workflow runs backend tests, frontend builds, `npm audit`, Trivy scanning, dependency review, Docker builds, and requires all checks to pass before the protected production gate.

### CI

`.github/workflows/ci.yml` runs backend tests and packaging, the frontend production build, Compose validation, and both container builds on pushes and pull requests. Deployment credentials are intentionally not stored in the repository; add them as protected GitHub environment secrets when a deployment target is selected.

### Hosted deployment

`render.yaml` provisions the backend and frontend services on Render. Render does not provide a MySQL service in this blueprint, so configure `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` against a managed MySQL provider. The frontend can also be deployed to Vercel using `Frontend/nl2sql-app/vercel.json`.

For the `production` GitHub environment, configure these secrets: `RENDER_DEPLOY_HOOK_URL`, `VERCEL_TOKEN`, `VERCEL_ORG_ID`, and `VERCEL_PROJECT_ID`. Configure the `PRODUCTION_FRONTEND_URL` environment variable and the provider environment variables from `.env.production.example`. The `Deploy production` workflow triggers only after successful `main` CI or manual approval, then runs `scripts/smoke-test.mjs` against the public URL.
