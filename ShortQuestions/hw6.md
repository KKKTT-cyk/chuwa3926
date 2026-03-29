# HW6

## 1. Explain Referential Integrity in RDBMS/SQL with sample queries.

Referential Integrity ensures that a foreign key in a table must refer to an existing primary key in another table, or be NULL.

It prevents invalid or orphan records and maintains consistency between related tables.

```sql
CREATE TABLE student (
    student_id INT PRIMARY KEY,
    student_name VARCHAR(100),
    dept_id INT,
    FOREIGN KEY (dept_id) REFERENCES department(dept_id)
);
```

- dept_id is a foreign key in student
- It references department.dept_id
- This enforces valid relationships


### Valid Insert (Maintains Referential Integrity)
```sql
INSERT INTO student (student_id, student_name, gender, birth_date, dept_id)
VALUES (1001, 'John Zhang', 'Male', '2001-05-01', 101);
```

- The value 101 must exist in department.dept_id
- If it exists → insertion succeeds

### Invalid Insert (Violates Referential Integrity)
```sql
INSERT INTO student VALUES (1002, 'Nayina', 111);
```

- 111 does not exist in department.dept_id
- This violates the foreign key constraint
- The database will reject this insert

### NULL Foreign Key (Allowed)
```sql
INSERT INTO student (student_id, student_name, gender, birth_date, dept_id)
VALUES (2001, 'Alice', 'Male', '2000-01-01', NULL);
```
- NULL means no relationship
- Foreign key constraints do not apply to NULL values
- This insert is valid

### Deleting Referenced Data (Not Allowed)
```sql
DELETE FROM department WHERE dept_id = 101;
```

- If a student still references dept_id = 101
- The delete operation will fail (default: RESTRICT)
- This prevents orphan records




## 2. Explain Join in RDBMS/SQL with sample queries.
JOIN is used to combine rows from multiple tables based on related columns, typically foreign key relationships.

### Manual JOIN (Implicit Join)
```sql
SELECT 
    s.student_name,
    d.dept_name,
    sc.school_name
FROM student s, department d, school sc
WHERE 
    s.dept_id = d.dept_id
    AND d.school_id = sc.school_id;
```

- Multiple tables are listed in the FROM clause
- The WHERE clause defines how the tables are related
- This is equivalent to a join but less readable

### 2. Explicit JOIN (Recommended)
```sql
SELECT 
    s.student_name,
    d.dept_name,
    sc.school_name
FROM student s
JOIN department d ON s.dept_id = d.dept_id
JOIN school sc ON d.school_id = sc.school_id;
```
- JOIN explicitly defines how tables are connected
- ON specifies the join condition
- This is clearer and safer than implicit joins

### Types of JOIN
1. INNER JOIN
   ```sql
   /* returns only matching rows*/
    SELECT *
    FROM student s
    JOIN department d ON s.dept_id = d.dept_id;
   ```
2. LEFT JOIN
   ```sql
   /* returns all students 
   student table on the left
   */
    SELECT s.student_name, d.dept_name
    FROM student s
    LEFT JOIN department d ON s.dept_id = d.dept_id;
    ```
3. RIGHT JOIN
   ```sql
   /* returns all departments
   department table on the right
    */
    SELECT s.student_name, d.dept_name
    FROM student s
    RIGHT JOIN department d ON s.dept_id = d.dept_id;
   ```


4. FULL JOIN (via UNION)
   ```sql
   /* 
    Combines both sides
    Includes all rows
   */
    SELECT s.student_name, d.dept_name
    FROM student s
    LEFT JOIN department d ON s.dept_id = d.dept_id
    UNION
    SELECT s.student_name, d.dept_name
    FROM student s
    RIGHT JOIN department d ON s.dept_id = d.dept_id;
   ```


## Answer following questions:
## 3. Compare Developer API vs User API

### Definition

An API (Application Programming Interface) is a contract that defines how different systems communicate, including inputs, outputs, protocols, and access rules.

---

## User API

User API is designed for **end users**, typically accessed through a UI (web or mobile app).

### Characteristics
- Accessed via: UI (clicks, forms)
- Output: human-readable (HTML, UI views)
- Authentication: session/cookies
- Focus: user experience

### Example
Clicking a "Place Order" button triggers:
```http
POST /api/orders
```


## 4. Explain components of REST API?

**1. Resource**
- Represents data in the system (e.g., `/users`, `/orders`)
- Identified by a URL
- Core concept of REST


**2. Endpoint**
- The specific URL used to access a resource
- Example:
  ```http
  GET /users/1 ```

**3. HTTP Methods**

Define the action performed on a resource

Common methods:
- GET: retrieve data
- POST: create resource
- PUT: replace resource
- PATCH: partial update
- DELETE: remove resource

**4. Request**

Sent from client to server

Includes:
- Headers (e.g., Authorization, Content-Type)
- Body (for POST/PUT/PATCH)
- Parameters (query/path)

**5. Response**

Returned by server

Includes:
- Data (usually JSON)
- HTTP status codes (e.g., 200, 201, 404)

**6. Stateless**
- Each request contains all necessary information
- Server does not store client state between requests

## 5. Compare each type of HTTP Method

### Overview

HTTP methods define the action performed on a resource in a REST API.


### Comparison Table

| Method | Purpose | Safe | Idempotent |
|--------|--------|------|------------|
| GET | Retrieve data | Yes | Yes |
| POST | Create resource | No | No |
| PUT | Replace resource | No | Yes |
| PATCH | Partial update | No | No |
| DELETE | Remove resource | No | Yes |

---

### Explanation

**GET**
- Retrieves data from the server
- Does not modify server state

**POST**
- Creates a new resource
- Not idempotent (multiple calls create multiple resources)

**PUT**
- Replaces the entire resource
- Idempotent (same result if repeated)

**PATCH**
- Updates part of a resource
- Not guaranteed to be idempotent

**DELETE**
- Removes a resource
- Idempotent (repeated calls have the same effect)


## 6. Explain authentication field in http header?

### Definition

The authentication field in the HTTP header is used to verify the identity of a client making a request.


### Common Header

```http
Authorization: Bearer <token>
```

## 7. Explain cookies field in http header?

### Definition

Cookies are small pieces of data stored on the client (browser) and sent with HTTP requests to maintain state between requests.


### How it Works

1. The server sends a cookie:
   ```http
   Set-Cookie: sessionId=abc123
   ```

2. The browser stores it
3. The browser sends it in future requests:
   ```http
    Cookie: sessionId=abc123
   ```
4. The server uses it to identify the user

### Common Uses
- Session management (login state)
- Personalization (theme, language)
- Tracking (analytics)


## 8. Explain the purpose of http response headers? Why it is necessary?

### Purpose

HTTP response headers provide metadata about the response and tell the client how to handle the returned data.

Examples:
- Content-Type → how to interpret data (e.g., JSON)
- Cache-Control → caching rules
- Set-Cookie → session management
- Location → redirection

---

### Why It Is Necessary

- HTTP is stateless and does not include implicit information  
- Headers provide instructions for processing the response  
- Without headers, the client cannot correctly interpret or manage the data  

---

### Summary

Response headers are necessary because they define how the response should be interpreted, handled, and controlled by the client.