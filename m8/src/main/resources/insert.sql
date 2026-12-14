pragma foreign_keys = on;

-- Delete students first because students depends on courses.
delete
from students;
delete
from courses;

insert into courses (course_id, course_name, credits)
values (1, 'Java Programming', 6),
       (2, 'Web Development', 4),
       (3, 'Databases', 5);

insert into students (id, name, email, age, course_id)
values (1, 'Maksims', 'mimax@gmail.com', 19, 2),
       (2, 'Arguts', 'argut@gmail.com', 18, 1),
       (3, 'Marks', 'mt.mark@gmail.com', 22, 3),
       (4, 'Damian', 'dg@gmail.com', 19, 1),
       (5, 'Gleb', 'glebl@gmail.com', 25, 3);

-- Foreign key constraint tested successfully.
-- Expected error: FOREIGN KEY constraint failed.

-- INSERT INTO students (id, name, email, age, course_id)
-- VALUES (6, 'Invalid Course Student', 'invalid@example.com', 20, 999);