import psycopg
from passlib.context import CryptContext

pwd = CryptContext(schemes=['bcrypt'], deprecated='auto')
conn = psycopg.connect('postgresql://postgres:Rupa%402284@localhost:5432/authdb')
conn.autocommit = True
with conn.cursor() as cur:
    cur.execute("SELECT 1 FROM admins WHERE email = 'admin@example.com'")
    exists = cur.fetchone()
    if exists:
        print('admin already exists')
    else:
        cur.execute(
            "INSERT INTO admins (email, password_hash, role, is_active) VALUES (%s, %s, %s, %s)",
            ('admin@example.com', pwd.hash('admin123'), 'admin', True),
        )
        print('admin created')
conn.close()
