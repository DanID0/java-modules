pragma foreign_keys = on;

-- TODO 1:
select *
from courses;


-- TODO 2:
select *
from students;


-- TODO 3:
select *
from students
where age > 20;


-- TODO 4:
select students.name, students.email, students.age, courses.course_name as course_name
from students
         join courses on students.course_id = courses.course_id;


-- TODO 5:
select courses.course_name, count(students.id) as student_count
from courses
         left join students on students.course_id = courses.course_id
group by courses.course_id, courses.course_name;


-- TODO 6:
update students
set age = 32
where id = 1;


select students.age, students.name, students.email as email
from students
where id = 1;
-- Update the first student's age.
-- Then select that student to check the update.
-- Hint: use UPDATE ... SET ... WHERE ...


-- TODO 7:
update students
set course_id = 3
where id = 2;

select students.name, students.email, students.course_id, courses.course_name as course_name
from students
         join courses on students.course_id = courses.course_id
where id = 2;
-- Move the second student to a different course.
-- Then check the update using JOIN to show the new course name.


-- TODO 8:
delete
from students
where students.id = 5;

-- Delete one student.
-- Hint: do not forget the WHERE clause, or every student will be deleted!


-- TODO 9:
select students.id, students.name, students.email, students.age, courses.course_name as course_name
from students
         join courses on students.course_id = courses.course_id
order by students.id;
-- Check the final result.
-- Show id, name, email, age and course name for every student, ordered by id.
-- Hint: use JOIN and ORDER BY.


