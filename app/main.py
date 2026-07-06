from fastapi import FastAPI
from fastapi.openapi.utils import get_openapi
from app.database import init_db
from app.routers import auth, store

init_db()

app = FastAPI(
    title="Milk Products API",
    version="1.0.0",
    description="FastAPI backend for milk products, wallet management, and admin/user authentication",
)

app.include_router(auth.router)
app.include_router(store.router)


def custom_openapi():
    if app.openapi_schema:
        return app.openapi_schema
    openapi_schema = get_openapi(
        title=app.title,
        version=app.version,
        description=app.description,
        routes=app.routes,
    )
    components = openapi_schema.setdefault("components", {})
    security_schemes = components.setdefault("securitySchemes", {})
    # HTTP Bearer (JWT) scheme for easy Authorize copy-paste
    security_schemes["BearerAuth"] = {
        "type": "http",
        "scheme": "bearer",
        "bearerFormat": "JWT",
    }
    # OAuth2 password flow (used by /auth/login)
    security_schemes["OAuth2Password"] = {
        "type": "oauth2",
        "flows": {
            "password": {
                "tokenUrl": "/auth/login",
                "scopes": {},
            }
        },
    }
    # Optionally show BearerAuth as a global suggestion (not enforced)
    openapi_schema.setdefault("security", [])
    app.openapi_schema = openapi_schema
    return app.openapi_schema


app.openapi = custom_openapi

