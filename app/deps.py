import os
from typing import Annotated

from fastapi import Depends, HTTPException, Request
from jose import JWTError, jwt
from sqlalchemy.orm import Session

from app.database import get_db
from app.models import Admin, User

SECRET_KEY = os.getenv("SECRET_KEY", "dev-secret-key")
ALGORITHM = "HS256"


def get_token_from_request(request: Request) -> str:
    auth_header = request.headers.get("Authorization")
    if auth_header:
        parts = auth_header.split()
        if len(parts) == 2 and parts[0].lower() == "bearer":
            return parts[1]
        return parts[-1]
    cookie = request.cookies.get("access_token") or request.cookies.get("access_token_readable")
    if cookie:
        return cookie
    raise HTTPException(status_code=401, detail="Not authenticated")


def decode_token(token: str) -> dict:
    try:
        payload = jwt.decode(token, SECRET_KEY, algorithms=[ALGORITHM])
        email = payload.get("sub")
        role = payload.get("role")
        if email is None or role is None:
            raise HTTPException(status_code=401, detail="Invalid token")
        return {"email": email, "role": role}
    except JWTError:
        raise HTTPException(status_code=401, detail="Invalid token")


def get_current_account(token: Annotated[str, Depends(get_token_from_request)], db: Annotated[Session, Depends(get_db)]):
    data = decode_token(token)
    email = data["email"]
    role = data["role"]
    if role == "admin":
        account = db.query(Admin).filter(Admin.email == email).first()
    else:
        account = db.query(User).filter(User.email == email).first()
    if not account:
        raise HTTPException(status_code=404, detail="User not found")
    return account


def require_admin(current = Depends(get_current_account)):
    if getattr(current, "role", None) != "admin":
        raise HTTPException(status_code=403, detail="Admin privileges required")
    return current


def require_user(current = Depends(get_current_account)):
    if getattr(current, "role", None) != "user":
        raise HTTPException(status_code=403, detail="User privileges required")
    return current
