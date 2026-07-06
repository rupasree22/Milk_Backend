import os
from datetime import datetime, timedelta
from typing import Annotated

from fastapi import APIRouter, Depends, HTTPException, status, Response
from fastapi.security import OAuth2PasswordBearer
from jose import JWTError, jwt
from sqlalchemy.orm import Session

from app.database import get_db
from app.models import Admin, Product, User
from app.schemas import (
    ProductCreate,
    ProductOut,
    PurchaseResponse,
    UserListItem,
    WalletDepositRequest,
    WalletResponse,
)
from app.deps import require_admin, require_user

router = APIRouter(prefix="/store", tags=["store"])

SECRET_KEY = os.getenv("SECRET_KEY", "dev-secret-key")
ALGORITHM = "HS256"
oauth2_scheme = OAuth2PasswordBearer(tokenUrl="/auth/login")


@router.post("/products", response_model=ProductOut)
def create_product(
    payload: ProductCreate,
    current: Annotated[Admin, Depends(require_admin)],
    db: Annotated[Session, Depends(get_db)],
):
    product = Product(name=payload.name, price=payload.price, stock=payload.stock)
    db.add(product)
    db.commit()
    db.refresh(product)
    return product


@router.get("/products", response_model=list[ProductOut])
def list_products(db: Annotated[Session, Depends(get_db)]):
    return db.query(Product).filter(Product.stock > 0).all()


@router.post("/wallet/deposit", response_model=WalletResponse)
def deposit_wallet(
    payload: WalletDepositRequest,
    current: Annotated[User, Depends(require_user)],
    db: Annotated[Session, Depends(get_db)],
):
    if payload.amount <= 0:
        raise HTTPException(status_code=400, detail="Amount must be positive")

    current.wallet_balance += payload.amount
    db.commit()
    db.refresh(current)
    return WalletResponse(balance=current.wallet_balance)


@router.post("/buy", response_model=PurchaseResponse)
def buy_product(
    product_id: int,
    current: Annotated[User, Depends(require_user)],
    db: Annotated[Session, Depends(get_db)],
):
    product = db.query(Product).filter(Product.id == product_id).first()
    if not product:
        raise HTTPException(status_code=404, detail="Product not found")
    if product.stock <= 0:
        raise HTTPException(status_code=400, detail="Product out of stock")
    if current.wallet_balance < product.price:
        raise HTTPException(status_code=400, detail="Insufficient wallet balance")

    current.wallet_balance -= product.price
    product.stock -= 1
    db.commit()
    db.refresh(current)
    db.refresh(product)
    return PurchaseResponse(
        message="Purchase successful",
        product_id=product.id,
        product_name=product.name,
        wallet_balance=current.wallet_balance,
    )


@router.get("/wallet", response_model=WalletResponse)
def get_wallet_balance(
    current: Annotated[User, Depends(require_user)],
    db: Annotated[Session, Depends(get_db)],
):
    db.refresh(current)
    return WalletResponse(balance=current.wallet_balance)


@router.get("/users", response_model=list[UserListItem])
def list_users(
    current: Annotated[Admin, Depends(require_admin)],
    db: Annotated[Session, Depends(get_db)],
):
    return db.query(User).all()


@router.delete("/users/{user_id}", status_code=204)
def delete_user(
    user_id: int,
    current: Annotated[Admin, Depends(require_admin)],
    db: Annotated[Session, Depends(get_db)],
):
    target = db.query(User).filter(User.id == user_id).first()
    if not target:
        raise HTTPException(status_code=404, detail="User not found")
    db.delete(target)
    db.commit()
    return Response(status_code=204)


@router.delete("/products/{product_id}", status_code=204)
def delete_product(
    product_id: int,
    current: Annotated[Admin, Depends(require_admin)],
    db: Annotated[Session, Depends(get_db)],
):
    target = db.query(Product).filter(Product.id == product_id).first()
    if not target:
        raise HTTPException(status_code=404, detail="Product not found")
    db.delete(target)
    db.commit()
    return Response(status_code=204)
