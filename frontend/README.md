# Nihongo Master frontend

Responsive Angular application for browsing and managing JLPT vocabulary, kanji, and grammar.

## Requirements

- Node.js `22.22.3+` (22.x), `24.15.0+` (24.x), or `26.0.0+`
- npm
- The Spring Boot backend running at `http://localhost:8080`
- The backend database initialized with the project SQL scripts

## Run locally

From this directory:

```powershell
npm ci
npm start
```

Open `http://localhost:4200`. The Angular development server proxies `/api` requests to the backend at `http://localhost:8080`.

The `.nvmrc` file records the recommended Node.js `22.22.3` version. On Windows, select that version with your Node version manager.

## Available features

- JLPT levels and dashboard content totals
- Search and JLPT-level filtering for vocabulary, kanji, and grammar
- Pagination and per-account learned status for vocabulary, kanji, and grammar
- Administrators can create, edit, and delete shared learning content
- Email/password registration and login; content pages require an authenticated session
- Account profile with a target JLPT level and per-account learned progress for vocabulary, kanji, and grammar

New registrations receive the `ROLE_USER` role and can study only. To grant an existing account
content-management access, run this in MySQL Workbench after replacing the email:

```sql
INSERT IGNORE INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u
JOIN roles r ON r.name = 'ROLE_ADMIN'
WHERE u.email = 'admin@example.com';
```

For a database created before per-account learning progress was added, open
[`migration-learning-progress.sql`](../database/migration-learning-progress.sql) in MySQL Workbench and execute it once
before starting the updated backend.

For a new database, use `.\database\schema.sql` and `.\database\seed.sql`.
The backend must be running with the database initialized before signing in or registering.
