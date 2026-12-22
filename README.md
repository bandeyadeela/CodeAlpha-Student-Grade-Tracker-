# Student Grade Tracker

A Java Swing application to store and manage student grades.
Built as Task 1 of my CodeAlpha Java Programming Internship.

## Features

- Add a student with roll number, name and marks
- Update or delete a student by selecting a row in the table
- Automatic grade for each student
- Live statistics: total students, average, highest and lowest marks
- Summary report with every student, the highest and lowest scorers, and the pass and fail count
- Input validation for empty fields, duplicate roll numbers and marks outside 0-100

## Grading Scale

| Marks | Grade |
|-------|-------|
| 90 - 100 | A+ |
| 80 - 89 | A |
| 70 - 79 | B |
| 60 - 69 | C |
| 45 - 59 | D |
| Below 45 | F |

A student passes with 45 marks or more.

## Concepts Used

- Java Swing (`JFrame`, `JTable`, `DefaultTableModel`, `JOptionPane`)
- `ArrayList` to store students
- Object-oriented programming (a `Student` class with a `grade()` method)
- Event handling with lambda expressions
- Input validation with exception handling

## How to Run

1. Install the JDK.
2. Download `StudentGradeTracker.java`.
3. Open a terminal in that folder and run:

```
javac StudentGradeTracker.java
java StudentGradeTracker
```


## Author

Adeela Bandey
BCA Student
