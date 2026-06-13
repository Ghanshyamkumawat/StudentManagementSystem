# Student Management System

**Tech Stack:** Java 17 | JDBC | MySQL 8.x  
**Type:** Fresher Portfolio Project  
**Skills Demonstrated:** OOP, Design Patterns, JDBC, SQL (CRUD, JOINs, Aggregates, Transactions)

---

## Project Structure

```
StudentManagementSystem/
├── src/
│   ├── Main.java
│   ├── config/DBConnection.java      ← Singleton DB connection
│   ├── model/                        ← Student, Subject, Attendance, Result POJOs
│   ├── dao/                          ← StudentDAO, AttendanceDAO, ResultDAO, SubjectDAO
│   ├── ui/                           ← MainMenu, StudentMenu, AttendanceMenu, ResultMenu
│   └── util/                         ← InputValidator, TablePrinter
├── sql/schema.sql                    ← DB schema + seed data
└── lib/mysql-connector-j-8.x.jar    ← (download separately)
```

---

## Setup

### 1. Database
```sql
mysql -u root -p < sql/schema.sql
```

### 2. Update Credentials
In `src/config/DBConnection.java` set your MySQL `USER` and `PASSWORD`.

### 3. Download MySQL Connector/J
https://dev.mysql.com/downloads/connector/j/ → place jar in `lib/`

### 4. Compile & Run
```bash
# Windows
javac -cp ".;lib/mysql-connector-j-8.x.jar" -sourcepath src -d out src/Main.java
java  -cp "out;lib/mysql-connector-j-8.x.jar" Main

# Linux / Mac  
javac -cp ".:lib/mysql-connector-j-8.x.jar" -sourcepath src -d out src/Main.java
java  -cp "out:lib/mysql-connector-j-8.x.jar" Main
```

---

## Features

| Module | Features |
|--------|----------|
| **Student** | Add, View All, Search (name/roll/email/dept), Edit, Delete, Filter by Dept+Sem |
| **Attendance** | Mark single, Bulk mark (class), Student report (% per subject), Low attendance alert, Date-range report |
| **Results** | Enter marks (Internal/Midterm/Final), Student results, Marksheet with grade, Class toppers |

---

## OOP Concepts Used

| Concept | Where |
|---------|-------|
| Encapsulation | All model POJOs (private fields + getters/setters) |
| Abstraction | DAO layer hides SQL from UI |
| Singleton Pattern | DBConnection — single shared instance |
| Separation of Concerns | model / dao / ui / util layers |
| Exception Handling | try-with-resources on all JDBC calls |

---

## SQL Concepts Used

| Feature | Where |
|---------|-------|
| PreparedStatement | All parameterized queries (prevents SQL injection) |
| Multi-table JOIN | Attendance & Result reports |
| GROUP BY + COUNT | Attendance percentage |
| CASE WHEN pivot | Marksheet (Internal/Midterm/Final in one query) |
| ON DUPLICATE KEY UPDATE | Upsert for attendance and marks |
| TRANSACTION + ROLLBACK | Bulk attendance marking |
| HAVING | Low-attendance threshold filter |

---

## Interview Talking Points

- "I used the **Singleton pattern** to maintain a single shared DB connection."
- "The **DAO pattern** decouples SQL from UI — swapping the DB only touches the DAO layer."
- "Bulk attendance uses **JDBC transactions** with rollback on failure."
- "The marksheet uses a **CASE WHEN pivot** to aggregate Internal/Midterm/Final in one SQL query."
- "All inputs are validated with **regex** before reaching the database."
- "**try-with-resources** on every Statement/ResultSet prevents resource leaks."
