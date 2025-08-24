# Renault Rentals — Spring Boot backend (Mongo)

Drop-in backend for your React app. Mirrors the existing Node/Express routes so you don't have to change the frontend.

## Quick start

1. **Java 17+ & Maven** installed.
2. **MongoDB** running (default URI: `mongodb://127.0.0.1:27017/renault_rentals`).
3. Configure `.env` or system variables if needed (optional):
   - `SPRING_DATA_MONGODB_URI`
   - `APP_JWT_SECRET` (default is dev secret; change in prod)
   - `APP_SLIKE_DIR` (default `./slike`)
   - `APP_UPLOADS_DIR` (default `./uploads`)

4. Run:
```bash
mvn spring-boot:run
```

The server starts on **http://127.0.0.1:4000**.

### Seeded admin
On first run it seeds:
- Email: `admin@local.test`
- Password: `test1234`
- Role: `admin`

## Frontend proxy

Your Vite proxy points `/api` and `/slike` to `127.0.0.1:4000` — keep it as is and the app should just work.

## Implemented endpoints (matching MERN)

- `GET /api/health` → `{ ok: true }`
- `GET /api/carousel` → `{ images: ["/slike/hero-image1.jpg", ...] }`
- `POST /api/upload/image` (field `image`) → `{ url, filename }`
- `POST /api/messages` → `{ ok: true }` (appends to `./data/messages.ndjson`)

### Auth
- `POST /api/auth/register` → `{ token, user }` (also sets cookie `token`)
- `POST /api/auth/login` → `{ token, user }` (sets cookie `token`)
- `GET /api/auth/me` → `{ user }`
- `POST /api/auth/logout` → `{ ok: true }` (clears cookie)

### Cars
- `GET /api/cars?page=1&limit=6&sort=-createdAt` → `{ total, page, pages, items }`
- `GET /api/cars/{id}` → car
- `POST /api/cars` (auth) body:
  ```json
  {
    "brand":"Renault","model":"Clio","year":2020,"fuelType":"petrol",
    "transmission":"manual","mileage":10000,"features":["ABS"],
    "images":["/slike/CLIO.jpg"], "description":"...","price":35,
    "createAd": true, "title": "Renault Clio 2020"
  }
  ```
  Returns `{ car, adId }`

### Ads
- `GET /api/ads?status=active&page=1&limit=6&sort=-createdAt`
- `GET /api/ads/{id}`
- `POST /api/ads/{id}/rent` (auth user/admin)
- `POST /api/ads/{id}/unreserve` (auth admin)
- `POST /api/ads/{id}/delete?cascade=true` (auth)  **and** `DELETE /api/ads/{id}?cascade=1`

### Bookings
- `POST /api/bookings` (auth) body:
  ```json
  {"carId":"...","scheduledAt":"2025-08-24T10:00:00Z","note":"test drive"}
  ```

## Static files

- Configure or copy your images into `./slike` (or set `APP_SLIKE_DIR`).
- Uploads go to `./uploads` (or set `APP_UPLOADS_DIR`).
- Served as `/slike/**` and `/uploads/**`.

## Switching to MySQL later
This project uses Spring Data **MongoDB** to stay compatible with your existing data model.
If you prefer **MySQL/JPA**, you can swap dependencies and map the same endpoints with JPA entities.
