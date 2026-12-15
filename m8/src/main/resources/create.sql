pragma foreign_keys = on;

-- Drop students first because students depends on courses.
drop table if exists students;
drop table if exists courses;


create table if not exists courses
(
    course_id   INTEGER primary key,
    course_name TEXT    not null,
    credits     INTEGER not null check ( credits > 0 )
);

create table if not exists students
(
    id        INTEGER primary key,
    name      TEXT    not null,
    email     TEXT    not null unique,
    age       INTEGER not null check ( age >= 18 ),
    course_id INTEGER not null,
    foreign key (course_id) references courses (course_id)
);