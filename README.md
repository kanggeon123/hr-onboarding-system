# Git Workflow & Branch Rules

## Branch Structure

```bash
main

feature/*
bugfix/*
```

---

# Main Branch Rules

## `main`
Production-ready branch.

### Rules
- NEVER push directly to `main`
- Merge only through Pull Requests
- Must pass code review
- Must pass build/tests
- Always deployable

### Purpose
Stable final version for presentation/demo.

---

# Feature Branch Naming

## Format

```bash
feature/<service>/<feature-name>
```

## Examples

```bash
feature/auth/login
feature/employee/onboarding-form
feature/housing/report
feature/frontend/profile-page
```

---

# Bugfix Branch Naming

## Format

```bash
bugfix/<module>/<issue>
```

## Examples

```bash
bugfix/auth/jwt-expired
bugfix/frontend/navbar-routing
bugfix/application/null-pointer
```

---

# Development Workflow
(Maybe wrong, I forgot the percedure)

## 1. Pull latest code

```bash
git checkout main
git pull origin main
```

---

## 2. Create a feature branch

```bash
git checkout -b feature/auth/login
```

---

## 3. Commit code

## Commit Message Rules

```bash
feat: implement JWT login
fix: resolve onboarding validation bug
test: add unit tests
```

### Commit Types

| Type | Description |
|------|-------------|
| feat | New feature |
| fix | Bug fix |
| test | Testing |
| chore | Config/dependency updates |

---

## 4. Push branch

```bash
git push origin feature/auth/login
```

---

## 5. Create Pull Request

```text
feature/auth/login
        ↓
       main
```

### PR Requirements
- At least 1 reviewer
- No merge conflicts (solve conflicts before merging locally)
- Build passes
- Application runs successfully

---

# Microservice Branch Recommendations

This project contains multiple services:

- React Frontend
- Auth Service
- Employee Service
- Housing Service
- Application Service
- Email Service

### Recommended structure

```bash
/backend
    HROnboardingSystem/
        /Eureka
        /Auth
        /Employee
        /Housing
        /Application
        /Email

/frontend
    HROnboardingSystem/
        pages/
        components/
```

---

# Forbidden Actions

## DO NOT

### Push directly to `main`

### Develop multiple features in one branch

Bad example:

```bash
feature/login-and-profile-and-s3
```

### Keep branches too long without merging

Merge frequently to avoid conflicts.

### Push code that cannot compile/run

All services should remain runnable.
