from app.routers.auth import register_user
from app.schemas import UserRegister
from app.database import SessionLocal


db = SessionLocal()
try:
    result = register_user(UserRegister(email='test2@example.com', password='123456'), db)
    print(result)
except Exception:
    import traceback
    traceback.print_exc()
finally:
    db.close()
