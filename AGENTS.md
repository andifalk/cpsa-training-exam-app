# Repository Guidelines

## Project Structure & Runtime Topology

This repository contains two applications and deployment support for a shared domain:

- `backend/`: Spring Boot 4.0.6 + Kotlin 2.3 service code. Main sources live in `backend/src/main/kotlin/com/example/cpsa`, tests in `backend/src/test/kotlin`, and runtime data/config in `backend/src/main/resources` (`questions.yml`, `application.yml`, `application-local.yml`, `application-prod.yml`).
- `frontend/`: Angular 21 + TypeScript client. App code lives in `frontend/src/app`, global entry files in `frontend/src`, and Angular environments live in `frontend/src/environments`.
- `nginx/`: reverse-proxy configuration for production on `isaqb.agile-dev.de`.

The current runtime model is:

- local development: Angular on `http://localhost:4200`, backend on `http://localhost:8080`
- production: Angular served behind NGINX on `https://isaqb.agile-dev.de`, backend reachable through the same domain at `/api` and `/ws`

Generated output such as `frontend/dist/`, `frontend/node_modules/`, `backend/target/`, and similar build artifacts should not be edited manually.

## Build, Test, and Development Commands

- `cd backend && ./mvnw spring-boot:run`: start the API on `localhost:8080` with the default `local` profile.
- `cd backend && SPRING_PROFILES_ACTIVE=prod ./mvnw spring-boot:run`: start the backend with production settings.
- `cd backend && ./mvnw test`: run Kotlin unit and integration tests.
- `cd frontend && npm start`: run the Angular dev server on `localhost:4200` using the `development` environment.
- `cd frontend && npm run build`: create a production frontend build using `environment.prod.ts`.
- `cd frontend && npm test`: run Jasmine/Karma tests once in headless Chrome.

Use the Maven wrapper (`./mvnw`) and the checked-in `package-lock.json` to keep builds reproducible.

## Configuration Notes

- Frontend configuration is environment-based:
  - `frontend/src/environments/environment.ts` points to `http://localhost:8080/api` and `ws://localhost:8080/ws`
  - `frontend/src/environments/environment.prod.ts` points to `https://isaqb.agile-dev.de/api` and `wss://isaqb.agile-dev.de/ws`
- Backend configuration is profile-based:
  - `application-local.yml` allows CORS and WebSocket origins from `http://localhost:4200`
  - `application-prod.yml` allows CORS and WebSocket origins from `https://isaqb.agile-dev.de`
  - `application.yml` contains common defaults and sets `local` as the default profile
- WebSocket traffic is STOMP over `/ws` and must continue to work both locally and behind NGINX.
- The Angular app no longer depends on a local proxy for normal development. `frontend/proxy.conf.json` can be treated as legacy unless a specific workflow still needs it.

## Coding Style & Naming Conventions

Follow the existing style in the repo:

- Kotlin: 4-space indentation, `PascalCase` classes, `camelCase` members, package `com.example.cpsa`.
- TypeScript: 2-space indentation in tests and compact Angular standalone components where already used; keep filenames in kebab-free Angular style such as `participant.component.ts`, `api.service.ts`.
- Keep REST routes grouped by responsibility (`/api/auth`, `/api/exam`, `/api/admin`).
- Prefer external Angular templates over inline templates for new UI work.

No dedicated ESLint/Prettier script is configured here, so verify changes with the framework build and test commands above.

## Testing Guidelines

- Backend tests use JUnit 5 with Spring Boot test support.
- Frontend tests use Jasmine with Karma and `ChromeHeadless`.
- Name tests after the unit under test, e.g. `ExamServiceTest.kt` or `participant.component.spec.ts`.
- Add or update tests whenever API behavior, selection rules, security, environment handling, or question flow changes.

## Deployment Notes

- Production backend should run with `SPRING_PROFILES_ACTIVE=prod`.
- Production frontend should be built with `npm run build` and deployed as static files behind NGINX.
- The production NGINX config lives in [nginx/isaqb.agile-dev.de.conf](./nginx/isaqb.agile-dev.de.conf).
- NGINX is responsible for TLS termination, SPA routing, `/api` proxying, and WebSocket upgrade handling.

## Commit & Pull Request Guidelines

Readable Git history is not available in this workspace snapshot, so use short imperative commit messages with an optional scope, for example `frontend: tighten participant selection logic`.

Pull requests should include:

- a brief summary of behavior changes,
- linked issue or task reference when available,
- test evidence (`./mvnw test`, `npm test`),
- screenshots for visible Angular UI changes when relevant.
