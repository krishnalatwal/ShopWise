# ShopWise

AI-powered product search. Ask for a product in plain language — e.g. "best wireless earbuds under ₹3000" — and get a shortlist of recommendations with price, store, pros, cons, rating and a description. A native Android app talks to a Spring Boot API, which asks Groq's LLM for the recommendations.

## How it works

```
Android app ──▶ Spring Boot API (POST /api/search) ──▶ Groq (llama-3.3-70b-versatile)
                        │                                        │
                        ▼                                        ▼
              Postgres: 7-day response cache            Product recommendations
              + search history
```

- **Search:** `POST /api/search` with `{"query": "..."}` (min. 2 characters). Queries are normalised (trimmed, lower-cased, whitespace collapsed) and the response is cached in Postgres for 7 days, so repeat searches don't call the LLM again.
- **History:** every successful search is saved. `GET /api/history` lists past searches (newest first), `DELETE /api/history/{id}` removes one, `DELETE /api/history` clears all.
- **Recommendations** are AI-generated, so prices and availability should be checked against the store before buying.

## Repo layout

```
ShopWise/            # Backend — Spring Boot 3.5.3, Java 21, JPA + PostgreSQL
  src/main/java/org/codewithkrishna/shopwise/
    controller/      # SearchController — /api/search, /api/history
    service/         # SearchService (cache + history), GroqService (LLM call)
    entity/          # SearchCache, SearchHistory
    repository/      # Spring Data JPA repositories
    dto/             # SearchRequest/Response, ProductRecommendation, Groq DTOs
    config/          # GroqConfig
    exception/       # GlobalExceptionHandler + API error types
  Dockerfile         # Multi-stage build (Maven → JRE 21), serves on 8080

ShopWise-Android/    # Android app — Kotlin, MVVM + Retrofit + Gson
  app/src/main/java/com/example/shopwise_android/
    ui/search/       # Search screen
    ui/detials/      # Product details bottom sheet
    ui/history/      # Search history screen (with re-search)
    network/         # Retrofit client + ApiService
    viewmodel/       # ViewModels
```

## Run the backend

Requirements: Java 21, Maven (wrapper included), PostgreSQL, a Groq API key.

```bash
cp ShopWise/.env.example ShopWise/.env   # then fill in DB_USERNAME, DB_PASSWORD, AI_API_KEY
```

| Variable | What it is |
|---|---|
| `DB_USERNAME` / `DB_PASSWORD` | Postgres credentials (database `shopsmart`, see `application.properties`) |
| `AI_API_KEY` | Groq API key — [console.groq.com](https://console.groq.com) (free tier) |

```bash
cd ShopWise
./mvnw spring-boot:run        # serves on http://localhost:8080
```

Or with Docker (builds the jar and runs it):

```bash
cd ShopWise
docker build -t shopwise .
docker run -p 8080:8080 --env-file .env shopwise
```

Try it:

```bash
curl -X POST http://localhost:8080/api/search \
  -H "Content-Type: application/json" \
  -d '{"query": "best wireless earbuds under 3000"}'
```

## Run the Android app

Open `ShopWise-Android/` in Android Studio and run it. The app's base URL is `http://10.0.2.2:8080/` (`RetrofitClient.kt`), which reaches the backend on your machine from the Android emulator. On a physical device, change it to your machine's LAN IP (e.g. `http://192.168.1.x:8080/`).

The app includes product details (bottom sheet), sharing a product, opening the store listing, and a history screen where tapping a past search runs it again.

## Status

Practice project, built June 2026. Backend + Android app are complete for the search/history flow; not deployed live — run it locally. The backend's Spring application name is `ShopSmartAI` (see `application.properties`).
