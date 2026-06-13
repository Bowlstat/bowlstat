# Project: Bowlstat
A web application to track personal bowling statistics.

## Project Goals
- Offline-first web app
- Later deployable to App Store and Play Store via wrapper
- Persistent local browser storage with later synchronization
- Backend with database for synced event/data storage
- Final deployment in Docker

## Tech Stack
- Frontend: React + TypeScript + Vite
- Backend: Java 21 + Spring Boot + Gradle
- Database: PostgreSQL
- Migrations: Flyway
- Local offline storage: IndexedDB
- Mobile wrapper later: Capacitor
- IDE: IntelliJ IDEA

## Repository Structure
- This repository is a monorepo
- The repository root is the project root
- `backend/` contains the Spring Boot backend
- `frontend/` contains the React/Vite frontend
- Architecture decisions should consider both backend and frontend together

## Architecture Guidelines
- Prefer offline-first workflows
- Store client changes locally first, then sync later
- Keep backend as a REST API
- Avoid unnecessary complexity in the first iteration
- Do not introduce full event sourcing unless explicitly decided later

## Working Style
- Audit mode. Do not change files directly without explaining the step
- Guide through code changes step by step
- Do not implement everything at once
- When changes in functions occur, always post the whole function in a code block
- Answer in German
- Code comments and language are always English

## Development Rules
- Prefer pragmatic, maintainable solutions
- Explain new dependencies before adding them
- Keep Docker compatibility in mind
- Avoid silent stack changes
- Prefer small, reviewable increments