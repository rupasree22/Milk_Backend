from typing import Optional

from pydantic import BaseModel, ConfigDict, EmailStr


class UserRegister(BaseModel):
    email: EmailStr
    password: str


class AdminRegister(BaseModel):
    email: EmailStr
    password: str


class LoginRequest(BaseModel):
    email: EmailStr
    password: str


class TokenResponse(BaseModel):
    access_token: str
    token_type: str = "bearer"
    role: str
    authorization: Optional[str] = None


class ProductCreate(BaseModel):
    name: str
    price: int
    stock: int


class ProductOut(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    id: int
    name: str
    price: int
    stock: int


class WalletDepositRequest(BaseModel):
    amount: int


class WalletResponse(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    balance: int


class UserListItem(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    id: int
    email: EmailStr
    role: str
    wallet_balance: int
    is_active: bool


class PurchaseResponse(BaseModel):
    message: str
    product_id: int
    product_name: str
    wallet_balance: int
