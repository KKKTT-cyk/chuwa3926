Explain Referential Integrity in RDBMS/SQL with sample queries.
Answer to Question 1
Referential Integrity: foreign key's modification across tables are associated with each other and cannot change unilaterially.

For example, TABLE A STUDENT TABLE B TRANSCRIPT with foriegn key student id = student.student_id.

`INSERT TRANSCRIPT (STUDENT_ID, SCORE) VALUES (999,100)` will throw an error if student 999 does not exist.

`DELETE FROM STUDENT WHERE STUDENT_ID=888` will throw an error

`UPDATE TRANSCRIPT SET STUDENT_ID=777 WHERE STUDENT_ID=888` will throw an error under the condition: STUDENT_ID 888 not existed.

Answer to Question 2
SELECT *

FROM STUDENT

LEFT JOIN TRANSCRIPT ON TRANSCRIPT.student_id

LEFT JOIN: will get all students even if transcript record never existed.

RIGHT JOIN the opposite, all transcripts, even if student is deleted from the main table

INNER JOIN: only student who have a transcript

CROSS JOIN: every possible combination.

Answer to Question 3

Developer API: provided to engineers to build the project. Often involve write access
User API: restrict only designed to the user interface.

Answer to Question 4
Headers: metadata. What content am I sending? What authentication do I have to check with you?
Body: payload, data sent to the server
HTTP status code: server's answer. 200-500 level code.
Endpoint: the url
HTTP method: post get put patch delete (the later 3 used less frequently)

Answer to Question 5

Compare each type of HTTP Method

POST: create a new resource
GET: receive data to the server
DELETE: remove a resource
PUT: update a resource in full
patch: partially update a resource

Answer to Question 6
It is a request header used by client to prove who they are. Either it is a token (JWT) or encoded username and passwords.

Answer to Question 7
set-cookie: server send to the client to remember the ID number
cookie: client send to the server to request the ID it remembered

Answerto Question 8
Content Type: tell the client what data is received
Content length: tell the client how much data is received
Cache control: tell the client how long these data will be stored.
Security: sometimes, tell the client which website is allowed to talk to this data.