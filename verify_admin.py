import psycopg

conn = psycopg.connect('postgresql://postgres:Rupa%402284@localhost:5432/authdb')
with conn.cursor() as cur:
    cur.execute("SELECT email, role FROM admins")
    print(cur.fetchall())
conn.close()
