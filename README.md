# TaskManager

![Status: In Development](https://img.shields.io/badge/status-in--development-orange)

A lightweight time-tracking platform for individual contributors to log work blocks, compare them against planned schedules, and visualise gaps in real time.

## Table of Contents
- [Project Description](#project-description)
- [Tech Stack](#tech-stack)
- [Getting Started Locally](#getting-started-locally)
- [Available Scripts](#available-scripts)
- [Project Scope](#project-scope)
- [Project Status](#project-status)
- [License](#license)

## Project Description
TaskManager is designed to minimise the friction of retrospective time reporting for solo professionals. The application focuses on fast onboarding, intuitive reporting, and consistent handling of time zones across desktop and mobile experiences. Users can switch seamlessly between graphical and textual reports, monitor schedule adherence, and maintain ownership of their personal data through simple yet secure authentication.

## Tech Stack
- **Frontend**: SvelteKit, TypeScript, Tailwind CSS
- **Frontend Tooling**: Vite, Playwright, ESLint, Prettier, svelte-check
- **Backend**: Java 21, Spring Boot (Actuator, Web, Validation, Security, Data JDBC)
- **Persistence**: PostgreSQL
- **Testing**: Spring Boot Test, Spring Security Test, Testcontainers (JUnit, PostgreSQL), Playwright e2e
- **CI/CD**: GitHub Actions (planned)

## Getting Started Locally
### Prerequisites
- Node.js 20+
- npm 10+
- Java 21
- Maven Wrapper (included under `backend/mvnw`)
- Local or containerised PostgreSQL instance

### Setup Steps
1. Clone the repository and navigate into it.
2. Install frontend dependencies:
   ```bash
   cd frontend
   npm install
   ```
3. Install backend dependencies (wrapper downloads required artifacts automatically):
   ```bash
   cd ../backend
   ./mvnw dependency:go-offline
   ```
4. Configure backend connectivity to PostgreSQL by setting environment variables or updating `backend/src/main/resources/application.yaml` with your database URL, username, and password.
5. In separate terminals, start frontend and backend services:
   ```bash
   # frontend
   cd frontend
   npm run dev

   # backend
   cd backend
   ./mvnw spring-boot:run
   ```
6. Open the application in your browser at the URL printed by the frontend dev server (default: `http://localhost:5173`).

## Available Scripts
### Frontend (`frontend` directory)
- `npm run dev`: start the development server with hot reloading.
- `npm run build`: generate a production build via Vite.
- `npm run preview`: preview the production build locally.
- `npm run prepare`: sync SvelteKit project configuration.
- `npm run check`: run SvelteKit sync and static analysis via `svelte-check`.
- `npm run check:watch`: run continuous `svelte-check` in watch mode.
- `npm run format`: format the codebase with Prettier (including Svelte and Tailwind plugins).
- `npm run lint`: run Prettier and ESLint for linting.
- `npm run test:e2e` / `npm run test`: execute Playwright end-to-end tests.

### Backend (`backend` directory)
- `./mvnw spring-boot:run`: launch the Spring Boot application locally.
- `./mvnw test`: execute unit and integration tests (including Testcontainers-based suites).
- `./mvnw dependency:go-offline`: pre-fetch Maven dependencies for offline work.

## Project Scope
- **Account management**: Email-based registration, secure password storage, JWT access (15 min) and refresh (60 min) tokens, manual logout, and timezone preferences stored per user.
- **Task management**: Create, list, edit, archive, and delete tasks with unique names, palette-driven colours, and status awareness for reporting.
- **Schedules**: Define non-overlapping work schedules with per-day intervals and timezone awareness, toggle activation, and ensure reports respect historical timezone shifts (including DST).
- **Time tracking**: Add, edit, and delete time blocks (1 minute to 24 hours) tied to active tasks, with conflict validation and feedback against planned schedules.
- **Reporting**: Provide graphical (15-minute slots across selected periods) and textual reports with aggregated totals, gap indicators, and quick view switching.
- **Quality & operations**: Automated unit, integration, and Playwright e2e tests with planned GitHub Actions pipeline; focus on responsive UI and individual data ownership.

Refer to the detailed product requirements in `./.ai/prd.md` for comprehensive user stories and acceptance criteria.

## Project Status
- Current phase: MVP requirements defined; implementation in active development.
- Upcoming focus: Authentication flows, time-block CRUD, schedule-aware reporting, and CI integration.

## License
License information has not been published yet. All rights reserved until a license is specified.

