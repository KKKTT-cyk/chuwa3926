# HW6

## Referential Integrity in RDBMS/SQL

Referential integrity ensures relationships between tables stay valid by requiring foreign key values to match an existing primary (or unique) key in the referenced table, or be NULL if allowed. It prevents orphan records and keeps data consistent.

### Sample Schema (from `SQL_Referential_Integrity (1) (2).sql`)

```sql
-- Create School Schema --
CREATE TABLE school (
    school_id INT PRIMARY KEY,
    school_name VARCHAR(100) NOT NULL,
    city VARCHAR(50),
    established_year INT
);

-- Create Department Schema --
CREATE TABLE department (
    dept_id INT PRIMARY KEY,
    dept_name VARCHAR(100) NOT NULL,
    building VARCHAR(50),
    school_id INT,
    FOREIGN KEY (school_id) REFERENCES school(school_id)
);

-- Create Student Schema --
CREATE TABLE student (
    student_id INT PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    gender ENUM('Male', 'Female') NOT NULL,
    birth_date DATE,
    dept_id INT,
    FOREIGN KEY (dept_id) REFERENCES department(dept_id)
);
```

### Sample Queries (referential integrity behavior)

```sql
-- Insert data to department table --
INSERT INTO department (dept_id, dept_name, building, school_id)
VALUES 
(101, 'Computer Science', 'Information Hall', 1),
(102, 'Electrical Engineering', 'Main Building A', 1),
(201, 'Law', 'Law School Building', 2);

-- Insert data to student table --
INSERT INTO student (student_id, student_name, gender, birth_date, dept_id)
VALUES 
(1001, 'Dawen Wei', 'Male', '2001-05-01', 101),
(1002, 'Ziwei Zhang', 'Female', '2002-08-12', 102),
(1003, 'Lang Wang', 'Female', '2000-11-21', 201);

-- Violations / errors to show integrity rules
-- 1) Duplicate primary key (student_id=1002) -> PK violation
INSERT INTO student (student_id, student_name, gender, birth_date, dept_id)
VALUES (1002, 'Tyler A.', 'Female', '2002-08-12', 666);

-- 2) Foreign key violation (dept_id=666 doesn't exist) -> FK violation
-- (Same row above will also fail FK even if PK were unique)

-- 3) Column count mismatch / missing columns -> error
INSERT INTO department VALUES (102, 'Physics', 888);
INSERT INTO student VALUES (1002, 'Nayina', 111);

-- 4) Deleting a department referenced by students -> FK restriction error
DELETE FROM department WHERE dept_id = 101;
```

## Joins in RDBMS/SQL

A join combines rows from two or more tables based on a related column, typically matching a foreign key to a primary key.

### Sample Queries (from `SQL_Join (1) (2).sql`)

```sql
-- Manual 'JOIN' (no JOIN keyword)
SELECT 
    s.student_name,
    d.dept_name,
    sc.school_name
FROM student s, department d, school sc
WHERE 
    s.dept_id = d.dept_id
    AND d.school_id = sc.school_id;

-- JOIN with explicit syntax
SELECT 
    s.student_name,
    d.dept_name,
    sc.school_name
FROM student s
JOIN department d ON s.dept_id = d.dept_id
JOIN school sc ON d.school_id = sc.school_id;

-- Insert more students WITHOUT associated departments
INSERT INTO student (student_id, student_name, gender, birth_date, dept_id)
VALUES 
(2001, 'Alice', 'Male', '2000-01-01', NULL),
(2002, 'Bob', 'Female', '2002-01-12', NULL),
(2003, 'Carol', 'Female', '2000-08-21', NULL);

-- Manual join without conditions (Cartesian product)
SELECT 
    s.student_name,
    d.dept_name,
    sc.school_name
FROM student s, department d, school sc;

-- Inner join (matching rows only)
SELECT *
FROM student s
JOIN department d ON s.dept_id = d.dept_id;

-- Left join (all students, matching departments)
SELECT s.student_name, d.dept_name
FROM student s
LEFT JOIN department d ON s.dept_id = d.dept_id;

-- Right join (all departments, matching students)
SELECT s.student_name, d.dept_name
FROM student s
RIGHT JOIN department d ON s.dept_id = d.dept_id;

-- Full join via UNION (all rows from both sides)
SELECT s.student_name, d.dept_name
FROM student s
LEFT JOIN department d ON s.dept_id = d.dept_id
UNION
SELECT s.student_name, d.dept_name
FROM student s
RIGHT JOIN department d ON s.dept_id = d.dept_id;
```

## Developer API vs User API

Developer API:
- Intended for programmatic access by developers or backend services.
- Emphasizes stability, versioning, and automation.
- Typically uses API keys, OAuth client credentials, or service-to-service auth.
- Often has higher rate limits and more technical documentation.

User API:
- Intended for direct use by end users or user-facing clients.
- Emphasizes usability, user permissions, and UX-related workflows.
- Typically uses OAuth authorization code, session tokens, or user login flows.
- Often enforces user-level quotas and access controls.

## Components of a REST API

- Resources: Data entities exposed as URLs (e.g., `/users`, `/orders/123`).
- Methods: HTTP verbs to act on resources (GET, POST, PUT, PATCH, DELETE).
- Representations: Resource formats (commonly JSON).
- Statelessness: Each request contains all needed context; server does not store client state.
- Uniform interface: Consistent patterns across endpoints and methods.
- Status codes: Standard HTTP codes communicate results (200, 201, 400, 404, 500).
- Headers: Metadata like auth, caching, content type.

## HTTP Methods Comparison

GET:
- Read-only; fetches a resource.
- Safe and idempotent.
- Should not change server state.

POST:
- Creates a new resource or triggers a server-side action.
- Not idempotent.
- Often returns 201 Created with a Location header.

PUT:
- Replaces a resource entirely at a known URL.
- Idempotent.
- If the resource does not exist, many APIs create it (up to API design).

PATCH:
- Partially updates a resource.
- Not necessarily idempotent, but often designed to be idempotent.

DELETE:
- Removes a resource.
- Idempotent.
- May return 204 No Content.

HEAD:
- Same as GET but returns headers only, no body.
- Useful for metadata or existence checks.

OPTIONS:
- Returns supported methods and CORS info.
- Used by browsers for preflight requests.

## Authentication Field in HTTP Header

Authentication is typically sent in the `Authorization` header. Common schemes:
- `Authorization: Bearer <token>` for OAuth 2.0 access tokens.
- `Authorization: Basic <base64(user:pass)>` for HTTP Basic auth.

This header tells the server who the client is and what permissions they have.

## Cookies Field in HTTP Header

Cookies are sent in the `Cookie` header with key-value pairs:
- `Cookie: session_id=abc123; theme=dark`

They allow the server to identify a client across requests, enabling sessions, personalization, and stateful behavior.

## Purpose of HTTP Response Headers

Response headers provide metadata about the server response, such as:
- Content type and encoding (`Content-Type`, `Content-Encoding`).
- Caching rules (`Cache-Control`, `ETag`, `Expires`).
- Security policies (`Strict-Transport-Security`, `Content-Security-Policy`).
- Cookies to store on the client (`Set-Cookie`).

They are necessary to:
- Ensure clients interpret the response correctly.
- Control caching and performance.
- Enforce security policies.
- Enable stateful interactions (sessions) in an otherwise stateless protocol.

## Note: Error When Running `SQL_Referential_Integrity (1) (2).sql`

If you see `Failed to open the referenced table 'department'`, it means the `student` table was created before the `department` table existed. In MySQL, a foreign key cannot reference a table that hasn't been created yet.

**Fix (create tables in order):**
1. `school`
2. `department` (references `school`)
3. `student` (references `department`)

Also make sure inserts into `student` happen **after** the `department` table (and its rows) exist.
