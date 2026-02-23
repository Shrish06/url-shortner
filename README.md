# Snip — URL Shortener

A full-stack URL shortener built with **HTML/CSS/JS + Java Spring Boot + MySQL**.

## Project Structure

```
urlshortener/
├── frontend/
│   └── index.html          ← The entire UI (one file!)
├── backend/
│   ├── pom.xml             ← Maven dependencies
│   └── src/main/java/com/urlshortener/
│       ├── UrlShortenerApplication.java   ← Entry point
│       ├── controller/UrlController.java  ← API endpoints
│       ├── service/UrlService.java        ← Business logic
│       ├── repository/UrlRepository.java  ← Database queries
│       └── model/Url.java                 ← Data model
└── database/
    └── setup.sql           ← MySQL setup script
```

## Features

- Shorten any URL to a 6-character code
- Custom aliases (e.g. `snip.app/my-link`)
- Click tracking per link
- Recent links dashboard
- Instant redirect via 301

## Setup Instructions

### 1. MySQL Setup

Make sure MySQL is running, then:

```sql
CREATE DATABASE urlshortener;
```

Or just run:
```bash
mysql -u root -p < database/setup.sql
```

### 2. Configure Database Password

Edit `backend/src/main/resources/application.properties`:

```properties
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

### 3. Run the Backend

You need **Java 17+** and **Maven** installed.

```bash
cd backend
mvn spring-boot:run
```

The API will start at `http://localhost:8080`

### 4. Open the Frontend

Just open `frontend/index.html` in your browser. That's it!

> For the redirect feature to work (visiting a short link), the backend must be running.

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/shorten` | Create short URL |
| GET | `/api/links` | Get 10 recent links |
| GET | `/{shortCode}` | Redirect to original URL |

### POST /api/shorten

**Request:**
```json
{
  "originalUrl": "https://example.com/very/long/url",
  "customAlias": "my-link"  // optional
}
```

**Response:**
```json
{
  "id": 1,
  "originalUrl": "https://example.com/very/long/url",
  "shortCode": "my-link",
  "clickCount": 0,
  "createdAt": "2024-01-15T10:30:00"
}
```

## Tech Stack

- **Frontend:** HTML5, CSS3, Vanilla JavaScript
- **Backend:** Java 17, Spring Boot 3.2
- **Database:** MySQL 8
- **ORM:** Spring Data JPA (Hibernate)
- **Build Tool:** Maven

## Deployment (Railway)

1. Push to GitHub
2. Create a Railway project
3. Add a MySQL plugin
4. Deploy the backend — Railway auto-detects Spring Boot
5. Set environment variables for DB credentials
6. Host the frontend on Vercel or Netlify (static site)
