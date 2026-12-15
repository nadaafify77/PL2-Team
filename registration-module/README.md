# Student Affairs Management System - Registration Module

A small Java Swing application for the registration part of the Student Affairs
Management System project. Data is stored in plain text files and every change
is saved back to disk.

## Features

- Register a student in an available course
- Remove a course from a student's registration
- Prerequisite validation: the student must have passed the required course
- Capacity validation: registration is refused when the course is full

## Run

You need a JDK installed (Java 8 or newer).

Double-click `run.bat`, or run:

```text
javac -d out src\*.java
java -cp out Main
```

## Data files

The `data` folder contains:

- `students.txt`
- `courses.txt`
- `grades.txt`
- `attendance.txt`
- `course_rules.txt`
- `registrations.txt`

Fields are separated with `|`. Lines starting with `#` are ignored.
`course_rules.txt` holds the capacity and the prerequisite of each course.
`registrations.txt` is updated by the program.

## Structure

```text
src/        Java source files
data/       sample data
run.bat     compile and run on Windows
```