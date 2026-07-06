import os
from datetime import datetime, timedelta
from typing import Annotated

from fastapi import APIRouter, Depends, HTTPException, status, Response, Request
from fastapi.security import OAuth2PasswordBearer, OAuth2PasswordRequestForm
from jose import JWTError, jwt
from passlib.context import CryptContext
from sqlalchemy.orm import Session

from app.database import get_db
from app.models import Admin, User
from app.schemas import AdminRegister, LoginRequest, TokenResponse, UserRegister

router = APIRouter(prefix="/auth", tags=["auth"])

SECRET_KEY = os.getenv("SECRET_KEY", "dev-secret-key")
ALGORITHM = "HS256"
ACCESS_TOKEN_EXPIRE_MINUTES = 30

pwd_context = CryptContext(schemes=["bcrypt"], deprecated="auto")
oauth2_scheme = OAuth2PasswordBearer(tokenUrl="/auth/login")


def normalize_password(password: str) -> str:
    password = password.strip()
    if len(password) > 72:
        password = password[:72]
    return password


def verify_password(plain_password: str, hashed_password: str) -> bool:
    return pwd_context.verify(normalize_password(plain_password), hashed_password)


def get_password_hash(password: str) -> str:
    return pwd_context.hash(normalize_password(password))


def create_access_token(data: dict, expires_delta: timedelta | None = None) -> str:
    to_encode = data.copy()
    if expires_delta:
        expire = datetime.utcnow() + expires_delta
    else:
        expire = datetime.utcnow() + timedelta(minutes=15)
    to_encode.update({"exp": expire})
    encoded_jwt = jwt.encode(to_encode, SECRET_KEY, algorithm=ALGORITHM)
    return encoded_jwt


def authenticate_user(email: str, password: str, db: Session):
    user = db.query(User).filter(User.email == email).first()
    if not user:
        return None
    if not verify_password(password, user.password_hash):
        return None
    return user


def authenticate_admin(email: str, password: str, db: Session):
    admin = db.query(Admin).filter(Admin.email == email).first()
    if not admin:
        return None
    if not verify_password(password, admin.password_hash):
        return None
    return admin


@router.post("/register", response_model=TokenResponse)
def register_user(payload: UserRegister, db: Annotated[Session, Depends(get_db)], response: Response):
    existing = db.query(User).filter(User.email == payload.email).first()
    if existing:
        raise HTTPException(status_code=400, detail="User already exists")
    user = User(email=str(payload.email), password_hash=get_password_hash(payload.password), role="user")
    db.add(user)
    db.commit()
    db.refresh(user)
    token = create_access_token({"sub": user.email, "role": user.role}, timedelta(minutes=ACCESS_TOKEN_EXPIRE_MINUTES))
    response.headers["Authorization"] = f"Bearer {token}"
    response.set_cookie("access_token", token, httponly=True, samesite="lax")
    # Also set a non-HttpOnly cookie so Swagger UI JS can read it if needed
    response.set_cookie("access_token_readable", token, httponly=False, samesite="lax")
    return TokenResponse(access_token=token, role=user.role, authorization=f"Bearer {token}")


@router.post("/admin/register", response_model=TokenResponse)
def register_admin(payload: AdminRegister, db: Annotated[Session, Depends(get_db)], response: Response):
    existing = db.query(Admin).filter(Admin.email == payload.email).first()
    if existing:
        raise HTTPException(status_code=400, detail="Admin already exists")
    admin = Admin(email=str(payload.email), password_hash=get_password_hash(payload.password), role="admin")
    db.add(admin)
    db.commit()
    db.refresh(admin)
    token = create_access_token({"sub": admin.email, "role": admin.role}, timedelta(minutes=ACCESS_TOKEN_EXPIRE_MINUTES))
    response.headers["Authorization"] = f"Bearer {token}"
    response.set_cookie("access_token", token, httponly=True, samesite="lax")
    response.set_cookie("access_token_readable", token, httponly=False, samesite="lax")
    return TokenResponse(access_token=token, role=admin.role, authorization=f"Bearer {token}")


@router.post("/login", response_model=TokenResponse)
def login(
    form_data: Annotated[OAuth2PasswordRequestForm, Depends()],
    db: Annotated[Session, Depends(get_db)],
    response: Response,
):
    user = authenticate_user(form_data.username, form_data.password, db)
    if not user:
        raise HTTPException(status_code=401, detail="Invalid credentials")
    token = create_access_token({"sub": user.email, "role": user.role}, timedelta(minutes=ACCESS_TOKEN_EXPIRE_MINUTES))
    response.headers["Authorization"] = f"Bearer {token}"
    response.set_cookie("access_token", token, httponly=True, samesite="lax")
    response.set_cookie("access_token_readable", token, httponly=False, samesite="lax")
    return TokenResponse(access_token=token, role=user.role, authorization=f"Bearer {token}")


@router.post("/admin/login", response_model=TokenResponse)
def admin_login(
    form_data: Annotated[OAuth2PasswordRequestForm, Depends()],
    db: Annotated[Session, Depends(get_db)],
    response: Response,
):
    admin = authenticate_admin(form_data.username, form_data.password, db)
    if not admin:
        raise HTTPException(status_code=401, detail="Invalid credentials")
    token = create_access_token({"sub": admin.email, "role": admin.role}, timedelta(minutes=ACCESS_TOKEN_EXPIRE_MINUTES))
    response.headers["Authorization"] = f"Bearer {token}"
    response.set_cookie("access_token", token, httponly=True, samesite="lax")
    response.set_cookie("access_token_readable", token, httponly=False, samesite="lax")
    return TokenResponse(access_token=token, role=admin.role, authorization=f"Bearer {token}")


def get_token_from_request(request: Request) -> str:
    # Prefer Authorization header, fall back to cookie named 'access_token'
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


@router.get("/me")
def read_me(token: Annotated[str, Depends(get_token_from_request)], db: Annotated[Session, Depends(get_db)]):
    try:
        payload = jwt.decode(token, SECRET_KEY, algorithms=[ALGORITHM])
        email = payload.get("sub")
        role = payload.get("role")
        if email is None or role is None:
            raise HTTPException(status_code=401, detail="Invalid token")
    except JWTError:
        raise HTTPException(status_code=401, detail="Invalid token")

    if role == "admin":
        user = db.query(Admin).filter(Admin.email == email).first()
    else:
        user = db.query(User).filter(User.email == email).first()

    if not user:
        raise HTTPException(status_code=404, detail="User not found")
    return {"email": user.email, "role": user.role}
