# Student Affairs Management System - Reporting Module

A small Java Swing application for the reporting part of the Student Affairs
Management System project. Data is stored in plain text files and reports can be
saved back to disk.

## Features

- Student reports filtered by level, department or program
- Grade reports for a selected course, including the class average
- Attendance reports for a selected course, including totals and percentages
- Save any generated report as a `.txt` file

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

Fields are separated with `|`. Lines starting with `#` are ignored. You can edit
the files and run the program again.

## Preview

Open `preview/index.html` in a browser to see the three report screens.

## Structure

```text
src/        Java source files
data/       sample data
preview/    screenshots of the finished screens
run.bat     compile and run on Windows
```
