# Course Registration System (OBS clone)

A desktop course registration system written in Java Swing, built as the final project for **BLM2012 Object-Oriented Programming** at Yıldız Technical University (Fall 2026).

Students register for course sections, instructors enter grades, and administrators manage courses, sections, classrooms and the registration period. The project focuses on **thread-safe enrollment** and on keeping the **GUI responsive** while long tasks run.

![Class diagram](NYP_Final_Project.png)

## Features

- **Student:** search courses by code and enrol in a section, join a waitlist when a section is full, drop courses, weekly timetable, transcript and GPA.
- **Instructor:** see given sections and enter letter grades.
- **Admin:** create, update and delete courses and sections, assign classrooms, open and close the registration period, generate reports.
- Prerequisite, year and timetable-conflict checks on every enrolment.
- FIFO waitlist: when a seat opens, the next student on the waitlist is enrolled automatically.
- Data is saved as CSV files in `data/`.

## Concurrency

### Scenario 1: many students enrolling at once

The **Simulation** screen starts one thread per student; all threads try to enrol in the same sections at the same time.

- **Unsynchronized mode:** the quota check and the add are not protected, and a 2 ms delay between them makes the race visible. Sections end up over their quota.
- **Synchronized mode:** the check and the add run under the section's `ReentrantLock`, so the quota is never exceeded.

Locking rules:

- Each `Student` has an operation lock, taken with `tryLock()`. A second operation for the same student fails fast with `StudentBusyException` instead of waiting.
- Each `Section` has its own `ReentrantLock`.
- Locks are always taken in the order **student → section**, which rules out deadlock. Checker classes only read and take no locks.
- `fillFromWaitlist` runs only after all locks have been released.

### Scenario 2: responsive reports

Reports (section occupancy, classroom utilisation, instructor load) are computed in a `SwingWorker`. A snapshot of the data is taken on the Event Dispatch Thread, the work runs in the background, and the results are written to the tables in `done()`. A clicked report button ignores further clicks until the report finishes. An artificial 4-second delay keeps the background work visible during the demo.

### Persistence

`FileStorage` guards the CSV files with a `ReentrantReadWriteLock`: many loads may run together, a save runs alone. Each file is written to a `.tmp` file first and then moved into place, so a crash cannot leave a half-written file.

## Project structure

```
src/main/java
├── model         Domain classes: User (abstract), Student, Instructor, Course, Section, Enrollment, ...
├── service       EnrollmentManager, SectionManager, PrerequisiteChecker,
│                 TimetableConflictChecker, GpaCalculator, ReportGenerator
├── exception     EnrollmentException hierarchy and other runtime exceptions
├── persistence   FileStorage (CSV), DataStore, SampleData
└── gui           Swing frames and panels (App is the entry point)
src/test/java     JUnit 5 tests
```

## Running

Requirements: **JDK 21** and **Maven**.

```bash
mvn package                                   # builds and runs the tests
java -jar target/NYPFinalProject-1.0-SNAPSHOT.jar
```

On the first run, sample data is written to `data/`. Demo accounts:

| Role       | Username                           | Password |
|------------|------------------------------------|----------|
| Admin      | `admin`                            | `admin`  |
| Instructor | `I1`, `I2`                         | `1234`   |
| Student    | `25011001`, `24011002`, `23011003` | `1234`   |

Delete the `data/` folder to start over with fresh sample data.

## Tests

```bash
mvn test
```

The suite contains 26 JUnit 5 tests. It covers enrolment rules, prerequisites, timetable conflicts, GPA calculation, section management (including rollback on a failed update) and CSV loading. The concurrency behaviour is demonstrated on the Simulation screen.

## Known limitations

- `updateSection` does not hold the section lock for the whole update; only the quota change and the classroom assignment are locked.
- The registration-period check happens only in the GUI.
- `TimetableConflictChecker.isClassroomBookingOverlaps` returns `false` on `null` input. The GUI cannot reach this path.

## Use of AI

Using AI tools was a requirement of the assignment. Parts of the code were generated with Claude and Gemini, then reviewed, modified or rejected by the team. Every AI-assisted file carries a disclosure comment in the form:

```java
// AI: <tool> — reviewed by <name>, <date> — <change>
```

## Authors

- Muhammet Emin Karagöz ([@emin255](https://github.com/emin255))
- Arda ([@mardaakyuz](https://github.com/mardaakyuz))
