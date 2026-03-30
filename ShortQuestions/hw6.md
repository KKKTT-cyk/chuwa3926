# RDBMS/SQL, API, and HTTP Homework 6 Answers
**Submitted by:** Liwen Wang

## 1.1. Referential Integrity in RDBMS/SQL

**Referential integrity** means relationships between tables stay valid. If one table references another table through a foreign key, the referenced row must exist unless the foreign key is allowed to be `NULL`.

In the given examples of RDBMS/SQL queries, the referential relationship is:

- `department.school_id` references `school.school_id`
- `student.dept_id` references `department.dept_id`

That means:

- A student cannot belong to a department that does not exist.
- A department cannot point to a school that does not exist.
- A department row usually cannot be deleted while student rows still reference it, unless cascading behavior is configured.

### Valid example

```sql
INSERT INTO school (school_id, school_name, city, established_year)
VALUES (1, 'Engineering School', 'Ames', 1950);

INSERT INTO department (dept_id, dept_name, building, school_id)
VALUES (101, 'Computer Science', 'Information Hall', 1);

INSERT INTO student (student_id, student_name, gender, birth_date, dept_id)
VALUES (1001, 'Alice', 'Female', '2002-08-12', 101);
```

This succeeds because the parent rows already exist.

### Invalid example: foreign key violation

```sql
INSERT INTO student (student_id, student_name, gender, birth_date, dept_id)
VALUES (1002, 'Bob', 'Male', '2001-05-01', 999);
```

This fails because a record in department with dept_id of `999` does not exist.

### Invalid example: deleting a referenced parent row

```sql
DELETE FROM department
WHERE dept_id = 101;
```

If student `1001` still references department `101`, this delete should fail. This is referential integrity protecting the database from orphaned rows.

**Referential integrity** prevents inconsistent data such as:

- students assigned to nonexistent departments
- departments assigned to nonexistent schools
- orphaned records after deletes

---

## 1.2. Join in RDBMS/SQL

A **join** combines rows from two or more tables based on a relationship between columns.

Joins allow data from multiple related tables to be combined, enabling complex queries while maintaining normalized and efficient database design.

In the given example, joins connect two tables based on the following referential relationships:

- `student.dept_id` -> `department.dept_id`
- `department.school_id` -> `school.school_id`

### Example: inner join across three tables

```sql
SELECT 
    s.student_name,
    d.dept_name,
    sc.school_name
FROM student s
JOIN department d ON s.dept_id = d.dept_id
JOIN school sc ON d.school_id = sc.school_id;
```

This returns students only when matching department and school rows exist.

### Common join types

#### Inner Join
Returns only matching rows in both tables.

```sql
SELECT s.student_name, d.dept_name
FROM student s
JOIN department d ON s.dept_id = d.dept_id;
```

#### Left Join
Returns all rows from the left table and matching rows from the right table. If there is no match, the right side becomes `NULL`.

```sql
SELECT s.student_name, d.dept_name
FROM student s
LEFT JOIN department d ON s.dept_id = d.dept_id;
```

This is useful after inserting students whose `dept_id` is `NULL`.

#### Right Join
Returns all rows from the right table and matching rows from the left table.

```sql
SELECT s.student_name, d.dept_name
FROM student s
RIGHT JOIN department d ON s.dept_id = d.dept_id;
```

#### Full Join
Returns all rows from both sides. MySQL does not directly support `FULL OUTER JOIN`, so it is commonly simulated with `UNION`.

```sql
SELECT s.student_name, d.dept_name
FROM student s
LEFT JOIN department d ON s.dept_id = d.dept_id
UNION
SELECT s.student_name, d.dept_name
FROM student s
RIGHT JOIN department d ON s.dept_id = d.dept_id;
```

---

## 2.1. Compare Developer API vs User API

A **Developer API** is designed for programmers to build software. It is used in code to let one system talk to another system. It usually requires API keys, authentication, endpoints, requests, and responses.

Examples:

- calling a weather API from a mobile app
- using Stripe API to process payments
- using OpenAI API in a chatbot

A **User API** usually means the interface exposed directly to end users, such as a GUI, web page, or command-line interaction. It is not mainly designed for integration by code. It is human-oriented, focuses on usability and interaction, and designed for clicks, forms, and visible feedback.

Examples:

- a website form for adding a student
- a mobile app screen for viewing orders
- a desktop application menu

---

## 2.2. Components of a REST API

A REST API usually includes the following components:

1. **Resource**  
   The object being worked with, such as `students`, `departments`, or `orders`.

2. **Endpoint / URI**  
   The address of the resource, such as `/students/1001`.

3. **HTTP Method**  
   The action to perform: `GET`, `POST`, `PUT`, `PATCH`, `DELETE`, etc.

4. **Headers**  
   Metadata about the request or response, such as authentication, content type, cookies, and caching.

5. **Request Body**  
   Data sent to the server, commonly JSON.

6. **Response Body**  
   Data returned by the server, often JSON.

7. **Status Code**  
   Indicates the result of the request, such as `200 OK`, `201 Created`, `400 Bad Request`, `401 Unauthorized`, `404 Not Found`, or `500 Internal Server Error`.

8. **Authentication / Authorization**  
   Controls who can access the API and what they are allowed to do.

### Example

```http
POST /students HTTP/1.1
Host: example.com
Authorization: Bearer <token>
Content-Type: application/json

{
  "studentName": "Alice",
  "deptId": 101
}
```

---

## 2.3. Comparation of HTTP Methods

| Method | Purpose | Typical use | Idempotent? |
|---|---|---|---|
| GET | Read data | Fetch a resource | Yes |
| POST | Create or trigger processing | Create a new resource | No |
| PUT | Replace entire resource | Update all fields of a resource | Yes |
| PATCH | Partially update resource | Update selected fields | Usually not guaranteed, depends on design |
| DELETE | Remove resource | Delete a resource | Yes |
| HEAD | Same as GET but no response body | Check metadata or existence | Yes |
| OPTIONS | Ask which methods/options are supported | CORS preflight / capability discovery | Yes |

---

## 2.4. Explain authentication field in HTTP header

The authentication information in an HTTP request is usually sent in the **`Authorization`** header. It tells the server who the client is or what credential the client has. The server uses it to decide whether the request should be accepted. Without authentication headers, protected APIs could not securely distinguish authorized users from unauthorized ones.

### Example

```http
Authorization: Bearer eyJhbGciOi...
```

### Common formats
- **Basic** authentication: username and password encoded in Base64
- **Bearer** token: commonly used with OAuth or JWT-based systems
- **API key**: sometimes sent in a custom header such as `X-API-Key`, although `Authorization` is more standard

---

## 2.5. Explain cookies field in HTTP header

HTTP is stateless, meaning each request is independent. Cookies are small pieces of data used to help the server remember information across multiple requests.

Common usage of cookies are:

- session management (keeping a user logged in)
- personalization (language, theme, preferences)
- tracking and analytics

For example, a browser sends stored cookies back to the server using the **`Cookie`** header with a request:
`
Cookie: sessionId=abc123; theme=dark
`.
The server creates or updates cookies using **`Set-Cookie`** in the response.
`
Set-Cookie: sessionId=abc123; HttpOnly; Secure; SameSite=Lax
`.

---

## 2.6. Purpose of HTTP response headers and why they are necessary

HTTP response headers carry metadata about the server response. They help the client understand how to process the response.

Common information in a response header:
- `Content-Type`: tells the client what kind of data is returned
- `Content-Length`: size of the response body
- `Cache-Control`: caching rules
- `Set-Cookie`: stores cookies in the browser
- `Location`: tells the client where a newly created or redirected resource is
- `WWW-Authenticate`: tells the client how to authenticate
- `Access-Control-Allow-Origin`: controls cross-origin access

They are necessary because the response body alone is not enough. The client also needs metadata such as:

- what the data format is
- whether it can be cached
- whether authentication is required
- whether a redirect happened
- whether a cookie should be stored
- how browsers should enforce security rules

For example,

```http
HTTP/1.1 200 OK
Content-Type: application/json
Cache-Control: no-cache
Set-Cookie: sessionId=abc123; HttpOnly; Secure
```

the headers tell the client that the body is JSON, should not be cached, and includes a session cookie.

---
