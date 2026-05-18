# Smart Library Integrated Service Platform

An enterprise-grade smart library platform built with Spring AI + DeepSeek. It includes a reader portal (C-side), core circulation workflows, an AI assistant center, a reading community, a library operations admin portal (B-side), and data analytics support.

## Requirements

- **JDK 17+** for the backend
- **Node.js 18+** for the frontend
- **MySQL 8.0+** as the database
- **Redis** for cache and session support
- **Maven 3.8+** for backend builds

## Quick Start

### 1. Initialize the database

```sql
-- Run schema.sql to create tables
-- source server/src/main/resources/schema.sql;

-- Run data.sql to load dictionary and seed data
-- source server/src/main/resources/data.sql;
```

### 2. Start the backend

```bash
cd server
mvn spring-boot:run
```

Backend default URL:

`http://localhost:8080`

### 3. Start the frontend

```bash
cd web
npm install
npm run dev
```

Frontend default URL:

`http://localhost:5173`

## Default Accounts

The system initializes the following plaintext demo accounts on first startup:

| Role | Username | Password | Notes |
|------|----------|----------|------|
| Super Admin | admin | admin123 | Full permissions |
| Reader | reader | reader123 | Standard reader account |
| Cataloger | cataloger | cataloger123 | Catalog management |
| Circulation Staff | circulation | circulation123 | Borrow/return workflows |

> Note: All demo passwords are stored in plaintext according to project requirements and are for development and testing only.

## Project Structure

```text
ZhiHuiTuShu/
|-- server/                          # Backend Spring Boot project
|   |-- pom.xml
|   |-- src/main/
|   |   |-- java/com/library/
|   |   |   |-- LibraryApplication.java
|   |   |   |-- config/              # Config classes
|   |   |   |-- controller/          # Controllers
|   |   |   |   |-- auth/            # Auth APIs
|   |   |   |   |-- reader/          # Reader services
|   |   |   |   |-- opac/            # Catalog search
|   |   |   |   |-- circulation/     # Borrow/return
|   |   |   |   |-- space/           # Space booking
|   |   |   |   |-- community/       # Reading community
|   |   |   |   |-- activity/        # Activity management
|   |   |   |   |-- ai/              # AI services
|   |   |   |   |-- admin/           # Admin portal
|   |   |   |-- dto/                 # DTOs
|   |   |   |-- entity/              # Entities
|   |   |   |-- exception/           # Global exception handling
|   |   |   |-- mapper/              # MyBatis Plus mappers
|   |   |   |-- security/            # JWT + Spring Security
|   |   |   |-- service/             # Business services
|   |   |   |-- util/                # Utilities
|   |   |-- resources/
|   |   |   |-- application.yml
|   |   |   |-- application-dev.yml
|   |   |   |-- schema.sql
|   |   |   |-- data.sql
|   |   |   |-- mapper/              # MyBatis XML mappings
|-- web/                             # Vue 3 frontend
    |-- package.json
    |-- vite.config.js
    |-- src/
        |-- api/                     # API wrappers
        |-- components/              # Shared components
        |   |-- common/              # GlassCard and others
        |   |-- layout/              # Portal/Admin layout
        |-- composables/             # Composables
        |-- pages/                   # Pages
        |   |-- auth/                # Login/Register
        |   |-- portal/              # Reader portal
        |   |   |-- home/            # Home
        |   |   |-- search/          # Search
        |   |   |-- book/            # Book detail
        |   |   |-- reader/          # Reader center
        |   |   |-- space/           # Space booking
        |   |   |-- activity/        # Activities
        |   |   |-- community/       # Community
        |   |   |-- ai/              # AI chat
        |   |-- admin/               # Admin portal
        |   |   |-- dashboard/       # Dashboard
        |   |   |-- catalog/         # Catalog management
        |   |   |-- circulation/     # Circulation management
        |   |   |-- reader/          # Reader management
        |   |   |-- space/           # Space management
        |   |   |-- activity/        # Activity management
        |   |   |-- review/          # Content review
        |   |   |-- knowledge/       # Knowledge base
        |   |   |-- settings/        # System settings
        |-- router/                  # Routing
        |-- stores/                  # Pinia stores
        |-- styles/                  # Global/theme styles
        |-- utils/                   # Helpers
```

## Tech Stack

### Backend

- Java 17 + Spring Boot 3.x
- Spring AI (DeepSeek model + Chroma vector store)
- MyBatis Plus 3.5.7
- Spring Security + JWT (jjwt 0.12.5)
- Redis
- MySQL 8.0
- Lombok, Hutool 5.8.x

### Frontend

- Vue 3.3+ + Vite 5.x
- Element Plus 2.5+
- Pinia
- Vue Router 4
- Axios
- ECharts 5
- Markdown-it

## API Overview

| Path | Description |
|------|-------------|
| `/api/auth/**` | Login and registration |
| `/api/reader/**` | Profile, credit score, notifications |
| `/api/opac/**` | Unified search and book details |
| `/api/circulation/**` | Self-service borrow/return, renew, reservation, overdue fee payment |
| `/api/space/**` | Seat and room booking |
| `/api/community/**` | Reviews, check-ins, booklists, hot topics |
| `/api/ai/**` | Q&A, AI reading guide, sentiment analysis |
| `/api/admin/**` | Cataloging, shelving, scheduling, dashboards, knowledge base management |

## UI Style

- Overall style: enterprise backend with a fresh glassmorphism feel
- Primary color: `#10b981`
- Design traits: glass-like cards, soft gradients, 12-16px rounded corners, subtle shadows
- Responsive behavior: works on desktop and tablet

## Integration Notes

- **Token header:** `Authorization: Bearer <token>`
- **Frontend URL:** `http://localhost:5173`
- **Backend URL:** `http://localhost:8080`
- **CORS / Proxy:** backend CORS already allows the frontend origin, and Vite is configured with a proxy

