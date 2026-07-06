# FastAPI PostgreSQL Auth API

This project provides:
- FastAPI backend
- PostgreSQL database connection
- User and admin registration/login endpoints
- Swagger UI at /docs

## Run locally

1. Install dependencies:
   ```bash
   pip install -r requirements.txt
   ```
2. Start PostgreSQL and create a database named `authdb`.
3. Run the app:
   ```bash
   uvicorn app.main:app --reload
   ```
4. Open Swagger UI:
   - http://127.0.0.1:8000/docs
