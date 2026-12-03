import sqlite3
import hashlib

# Create database
conn = sqlite3.connect("users.db")
cursor = conn.cursor()

cursor.execute("""
CREATE TABLE IF NOT EXISTS users (
    username TEXT UNIQUE,
    password TEXT
)
""")

# Password hashing
def hash_password(password):
    return hashlib.sha256(password.encode()).hexdigest()

# User registration
def register(username, password):

    # Input validation
    if not username or len(password) < 8:
        print("Invalid input")
        return

    try:
        cursor.execute(
            "INSERT INTO users VALUES (?, ?)",
            (username, hash_password(password))
        )
        conn.commit()
        print("Registration successful")

    except sqlite3.IntegrityError:
        print("Username already exists")

# Secure login
def login(username, password):

    cursor.execute(
        "SELECT * FROM users WHERE username=? AND password=?",
        (username, hash_password(password))
    )

    if cursor.fetchone():
        print("Login successful")
    else:
        print("Invalid credentials")

# Testing
register("admin", "Admin123")
login("admin", "Admin123")
login("admin", "wrongpassword")

conn.close()
