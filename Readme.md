# ZSecurity

A full stack authentication system built with Spring Boot and React.

## Tech Stack

- **Backend** — Spring Boot, Spring Security, JWT
- **Social Login** — Google & GitHub OAuth2
- **Database** — MySQL
- **Email** — Brevo SMTP
- **Frontend** — React.js

## Features

- Register & Login with JWT (HttpOnly cookies)
- Google & GitHub OAuth2 login
- Forgot / Reset password via OTP email
- Change password
- Profile update (name, DOB, gender)
- Profile image upload / remove
- Refresh token rotation
- Admin user management

## Setup

### 1. Clone the repo

```bash
git clone https://github.com/itagiabhi2006-sys/AuthenticFlow.git
cd zsecurity
```

### 2. Create the database

```sql
CREATE DATABASE zsecurity;
```

### 3. Configure environment

```bash
cp .env.example .env
```

Fill in your values in `.env`:

```env
DB_URL=jdbc:mysql://localhost:3306/zsecurity
DB_USERNAME=root
DB_PASSWORD=your_password

MAIL_USERNAME=your_brevo_username
MAIL_PASSWORD=your_brevo_password

GOOGLE_CLIENT_ID=your_google_client_id
GOOGLE_CLIENT_SECRET=your_google_client_secret

GITHUB_CLIENT_ID=your_github_client_id
GITHUB_CLIENT_SECRET=your_github_client_secret
```

### 4. Run

```bash
mvn spring-boot:run
```

Backend runs on `http://localhost:8080`

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/reg` | Register |
| POST | `/login` | Login |
| POST | `/logoutt` | Logout |
| POST | `/refresh-token` | Refresh JWT |
| GET | `/me` | Get current user |
| POST | `/forget-password` | Send OTP |
| POST | `/reset-password` | Reset with OTP |
| POST | `/change-password` | Change password |
| POST | `/update-profile` | Update profile |
| POST | `/upload` | Upload image |
| POST | `/remove` | Remove image |
| GET | `/oauth2/authorization/google` | Google login |
| GET | `/oauth2/authorization/github` | GitHub login |

## OAuth2 Redirect URIs

Add these in your Google / GitHub OAuth app settings:

```
http://localhost:8080/login/oauth2/code/google
http://localhost:8080/login/oauth2/code/github
```
