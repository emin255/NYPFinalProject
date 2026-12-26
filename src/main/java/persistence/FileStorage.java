package persistence;

import model.*;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.locks.ReentrantReadWriteLock;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Emin>, <23.12.2026> — <ReadWriteLock, instructorId, file name and line info added in exceptions>
/**
 * Saves / loads a DataStore as CSV files in a data/ folder (one file per kind of object).
 *
 * Consistency rules (decided by Emin):
 *  - One ReentrantReadWriteLock guards the files: many loads may run together, a save runs alone.
 *  - Every file is first written to "name.csv.tmp" and then moved over "name.csv" (atomic move when the
 *    file system supports it), so a crash in the middle of writing never leaves a half-written file.
 *    All .tmp files are written first and moved only after all of them succeeded, which keeps the
 *    window in which files can disagree with each other as small as possible.
 *  - save() is called after every successful user operation (enroll, drop, admin change, grades).
 *    The simulation never calls it.
 *
 * Files and columns (first line is a header):
 *   classrooms.csv  : roomId,capacity,building
 *   courses.csv     : courseCode,title,credits,department,year,prerequisiteCodes(; separated)
 *   sections.csv    : sectionId,courseCode,instructorId,quota,roomId,timeSlots(DAY HH:MM-HH:MM; separated)
 *   students.csv    : id,name,surname,entryYear,department
 *   transcripts.csv : studentId,courseCode,grade
 *   instructors.csv : id,name,surname,entryYear,sectionIds(; separated)
 *   enrollments.csv : enrollmentId,studentId,sectionId,date,status   (WAITLISTED rows in waitlist order)
 *   semester.csv    : name,startDate,endDate,enrollStartDate,enrollEndDate
 *   users.csv       : userId,password,role
 */
public class FileStorage {

    private static final String LIST_SEP = ";";

    private final Path dir;
    private final ReentrantReadWriteLock rwLock = new ReentrantReadWriteLock();

    /** Uses a data/ folder next to where the program is started (works for the jar too). */
    public FileStorage() {
        this(Paths.get("data"));
    }

    /** Custom folder, e.g. a temporary folder in tests. */
    public FileStorage(Path dir) {
        this.dir = dir;
    }

    // =====================================================================
    // SAVE
    // =====================================================================

    public void save(DataStore store) throws IOException {
        rwLock.writeLock().lock();
        try {
            Files.createDirectories(dir);
            Map<String, List<String>> files = new LinkedHashMap<>();
            files.put("classrooms.csv", classroomLines(store));
            files.put("courses.csv", courseLines(store));
            files.put("sections.csv", sectionLines(store));
            files.put("students.csv", studentLines(store));
            files.put("transcripts.csv", transcriptLines(store));
            files.put("instructors.csv", instructorLines(store));
            files.put("enrollments.csv", enrollmentLines(store));
            files.put("semester.csv", semesterLines(store));
            files.put("users.csv", userLines(store));

            // 1) write every .tmp file
            for (Map.Entry<String, List<String>> f : files.entrySet()) {
                Path tmp = dir.resolve(f.getKey() + ".tmp");
                try (BufferedWriter w = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
                    for (String line : f.getValue()) {
                        w.write(line);
                        w.newLine();
                    }
                }
            }
            // 2) only then replace the real files
            for (String name : files.keySet()) {
                moveIntoPlace(dir.resolve(name + ".tmp"), dir.resolve(name));
            }
        } finally {
            rwLock.writeLock().unlock();
        }
    }

    private static void moveIntoPlace(Path tmp, Path target) throws IOException {
        try {
            Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static List<String> classroomLines(DataStore s) {
        List<String> out = header("roomId", "capacity", "building");
        for (Classroom c : s.getClassrooms()) {
            out.add(CsvUtil.toLine(c.getRoomId(), String.valueOf(c.getCapacity()), c.getBuilding()));
        }
        return out;
    }

    private static List<String> courseLines(DataStore s) {
        List<String> out = header("courseCode", "title", "credits", "department", "year", "prerequisites");
        for (Course c : s.getCourses()) {
            List<String> codes = new ArrayList<>();
            for (Course p : c.getPrerequisites()) {
                codes.add(p.getCourseCode());
            }
            out.add(CsvUtil.toLine(c.getCourseCode(), c.getTitle(), String.valueOf(c.getCredits()),
                    c.getDepartment(), String.valueOf(c.getYear()), String.join(LIST_SEP, codes)));
        }
        return out;
    }

    private static List<String> sectionLines(DataStore s) {
        List<String> out = header("sectionId", "courseCode", "instructorId", "quota", "roomId", "timeSlots");
        for (Section sec : s.getSections()) {
            List<String> slots = new ArrayList<>();
            for (TimeSlot t : sec.getTimeSlots()) {
                slots.add(t.getDay() + " " + t.getStartHour() + "-" + t.getEndHour());
            }
            String roomId = (sec.getClassroom() == null) ? "" : sec.getClassroom().getRoomId();
            out.add(CsvUtil.toLine(sec.getSectionId(), sec.getCourse().getCourseCode(), sec.getInstructorId(),
                    String.valueOf(sec.getQuota()), roomId, String.join(LIST_SEP, slots)));
        }
        return out;
    }

    private static List<String> studentLines(DataStore s) {
        List<String> out = header("id", "name", "surname", "entryYear", "department");
        for (Student st : s.getStudents()) {
            out.add(CsvUtil.toLine(st.getId(), st.getName(), st.getSurname(),
                    String.valueOf(st.getEntryYear()), st.getDepartment()));
        }
        return out;
    }

    private static List<String> transcriptLines(DataStore s) {
        List<String> out = header("studentId", "courseCode", "grade");
        for (Student st : s.getStudents()) {
            for (CWG cwg : st.getCompletedCourses().getCourses()) {
                out.add(CsvUtil.toLine(st.getId(), cwg.getCourse().getCourseCode(), cwg.getGrade().name()));
            }
        }
        return out;
    }

    private static List<String> instructorLines(DataStore s) {
        List<String> out = header("id", "name", "surname", "entryYear", "sectionIds");
        for (Instructor in : s.getInstructors()) {
            List<String> ids = new ArrayList<>();
            for (Section sec : in.getGivenSection()) {
                ids.add(sec.getSectionId());
            }
            out.add(CsvUtil.toLine(in.getId(), in.getName(), in.getSurname(),
                    String.valueOf(in.getEntryYear()), String.join(LIST_SEP, ids)));
        }
        return out;
    }

    private static List<String> enrollmentLines(DataStore s) {
        List<String> out = header("enrollmentId", "studentId", "sectionId", "date", "status");
        // ACTIVE enrollments (order does not matter)
        for (Student st : s.getStudents()) {
            for (Enrollment e : st.getCurrentEnrollments()) {
                if (e.getStatus() == STATUS.ACTIVE) {
                    out.add(enrollmentLine(e));
                }
            }
        }
        // WAITLISTED enrollments, section by section, in FIFO order, so loading rebuilds the same queue
        for (Section sec : s.getSections()) {
            for (Enrollment e : sec.getWaitlist()) {
                out.add(enrollmentLine(e));
            }
        }
        return out;
    }

    private static String enrollmentLine(Enrollment e) {
        return CsvUtil.toLine(e.getEnrollmentId(), e.getStudent().getId(), e.getSection().getSectionId(),
                e.getDateOfEnrollment().toString(), e.getStatus().name());
    }

    private static List<String> semesterLines(DataStore s) {
        List<String> out = header("name", "startDate", "endDate", "enrollStartDate", "enrollEndDate");
        Semester sem = s.getSemester();
        if (sem != null) {
            out.add(CsvUtil.toLine(sem.getName(), sem.getStartDate().toString(), sem.getEndDate().toString(),
                    sem.getEnrollStartDate().toString(), sem.getEnrollEndDate().toString()));
        }
        return out;
    }

    private static List<String> userLines(DataStore s) {
        List<String> out = header("userId", "password", "role");
        for (UserAccount a : s.getAccounts()) {
            out.add(CsvUtil.toLine(a.getUserId(), a.getPassword(), a.getRole().name()));
        }
        return out;
    }

    private static List<String> header(String... columns) {
        List<String> out = new ArrayList<>();
        out.add(CsvUtil.toLine(columns));
        return out;
    }

    // =====================================================================
    // LOAD
    // =====================================================================

    /**
     * Loads all files into a new DataStore. Missing files are treated as empty (first run).
     * Order matters because later files refer to earlier ones by id:
     * classrooms -> courses -> sections -> students -> transcripts -> instructors -> enrollments -> semester -> users.
     * A row that refers to an unknown id is a broken file: an IOException names the file and line.
     */
    public DataStore load() throws IOException {
        rwLock.readLock().lock();
        try {
            DataStore store = new DataStore();
            Map<String, Classroom> rooms = new HashMap<>();
            Map<String, Course> courses = new HashMap<>();
            Map<String, Section> sections = new HashMap<>();
            Map<String, Student> students = new HashMap<>();

            for (Row r : read("classrooms.csv")) {
                inRow(r, () -> {
                    Classroom c = new Classroom(r.get(0), r.getInt(1), r.get(2));
                    rooms.put(c.getRoomId(), c);
                    store.getClassrooms().add(c);
                });
            }

            // courses: first create all, then link prerequisites (a prerequisite may appear later in the file)
            List<Row> courseRows = read("courses.csv");
            for (Row r : courseRows) {
                inRow(r, () -> {
                    Course c = new Course(r.get(0), r.get(1), r.getInt(2), r.get(3), r.getInt(4));
                    courses.put(c.getCourseCode(), c);
                    store.getCourses().add(c);
                });
            }
            for (Row r : courseRows) {
                inRow(r, () -> {
                    Course c = courses.get(r.get(0));
                    for (String code : splitList(r.get(5))) {
                        c.addPrerequisite(r.require(courses, code, "course"));
                    }
                });
            }

            for (Row r : read("sections.csv")) {
                inRow(r, () -> {
                    Course course = r.require(courses, r.get(1), "course");
                    Classroom room = r.get(4).isEmpty() ? null : r.require(rooms, r.get(4), "classroom");
                    ArrayList<TimeSlot> slots = new ArrayList<>();
                    for (String slot : splitList(r.get(5))) {
                        slots.add(r.parseTimeSlot(slot));
                    }
                    Section sec = new Section(r.get(0), course, r.get(2), r.getInt(3), slots, room);
                    sections.put(sec.getSectionId(), sec);
                    store.getSections().add(sec);
                });
            }

            for (Row r : read("students.csv")) {
                inRow(r, () -> {
                    Student st = new Student(r.get(0), r.get(1), r.get(2), (short) r.getInt(3), r.get(4));
                    students.put(st.getId(), st);
                    store.getStudents().add(st);
                });
            }

            for (Row r : read("transcripts.csv")) {
                inRow(r, () -> {
                    Student st = r.require(students, r.get(0), "student");
                    Course c = r.require(courses, r.get(1), "course");
                    st.getCompletedCourses().addCourse(new CWG(c, r.getEnum(LetterGrade.class, 2)));
                });
            }

            for (Row r : read("instructors.csv")) {
                inRow(r, () -> {
                    Instructor in = new Instructor(r.get(0), r.get(1), r.get(2), (short) r.getInt(3));
                    for (String id : splitList(r.get(4))) {
                        in.addGivenSection(r.require(sections, id, "section"));
                    }
                    store.getInstructors().add(in);
                });
            }

            for (Row r : read("enrollments.csv")) {
                inRow(r, () -> {
                    Student st = r.require(students, r.get(1), "student");
                    Section sec = r.require(sections, r.get(2), "section");
                    STATUS status = r.getEnum(STATUS.class, 4);
                    Enrollment e = new Enrollment(r.get(0), st, sec, r.getDate(3), status);
                    if (status == STATUS.ACTIVE) {
                        sec.addStudent(st);
                    } else if (status == STATUS.WAITLISTED) {
                        sec.addToWaitlist(e);   // single-threaded load, no lock needed; file order = FIFO order
                    } else {
                        return;                 // DROPPED rows are never written; ignore if hand-edited in
                    }
                    st.addEnrollment(e);
                });
            }

            List<Row> semRows = read("semester.csv");
            if (!semRows.isEmpty()) {
                Row r = semRows.get(0);
                inRow(r, () -> store.setSemester(new Semester(r.get(0), r.getDate(1), r.getDate(2),
                        r.getDate(3), r.getDate(4))));
            }

            for (Row r : read("users.csv")) {
                inRow(r, () -> store.getAccounts().add(new UserAccount(r.get(0), r.get(1), r.getEnum(Role.class, 2))));
            }
            return store;
        } finally {
            rwLock.readLock().unlock();
        }
    }

    /** Work done for one row; may throw IOException (bad column) or a model validation exception. */
    @FunctionalInterface
    private interface RowWork {
        void run() throws IOException;
    }

    /**
     * Runs the work for one row. Model classes reject bad data with IllegalArgumentException /
     * IllegalStateException (e.g. negative credits, a prerequisite cycle). Those are turned into an
     * IOException naming the file and line, like every other load error. (Before, they escaped as
     * IllegalArgumentException without file or line - found by FileStorageTest.)
     */
    private static void inRow(Row r, RowWork work) throws IOException {
        try {
            work.run();
        } catch (IllegalArgumentException | IllegalStateException e) {
            IOException io = r.error(e.getMessage());
            io.initCause(e);
            throw io;
        }
    }

    private List<Row> read(String fileName) throws IOException {
        Path file = dir.resolve(fileName);
        List<Row> rows = new ArrayList<>();
        if (!Files.exists(file)) {
            return rows;
        }
        String content = Files.readString(file, StandardCharsets.UTF_8);
        List<CsvUtil.Record> records = CsvUtil.parseRecords(content);
        for (int i = 1; i < records.size(); i++) {         // record 0 is the header
            CsvUtil.Record r = records.get(i);
            if (r.fields.size() == 1 && r.fields.get(0).isBlank()) {
                continue;                                   // empty line
            }
            rows.add(new Row(fileName, r.startLine, r.fields));
        }
        return rows;
    }

    private static List<String> splitList(String field) {
        List<String> out = new ArrayList<>();
        if (field == null || field.isBlank()) {
            return out;
        }
        for (String part : field.split(LIST_SEP)) {
            if (!part.isBlank()) {
                out.add(part.trim());
            }
        }
        return out;
    }

    /** One parsed CSV row; every parse error is reported with file name and line number. */
    private static final class Row {
        private final String file;
        private final int lineNo;
        private final List<String> fields;

        Row(String file, int lineNo, List<String> fields) {
            this.file = file;
            this.lineNo = lineNo;
            this.fields = fields;
        }

        String get(int i) throws IOException {
            if (i >= fields.size()) {
                throw error("missing column " + (i + 1));
            }
            return fields.get(i);
        }

        int getInt(int i) throws IOException {
            try {
                return Integer.parseInt(get(i).trim());
            } catch (NumberFormatException e) {
                throw error("not a number: '" + get(i) + "'");
            }
        }

        LocalDate getDate(int i) throws IOException {
            try {
                return LocalDate.parse(get(i).trim());
            } catch (java.time.format.DateTimeParseException e) {
                throw error("not a date (expected YYYY-MM-DD): '" + get(i) + "'");
            }
        }

        <E extends Enum<E>> E getEnum(Class<E> type, int i) throws IOException {
            try {
                return Enum.valueOf(type, get(i).trim());
            } catch (IllegalArgumentException e) {
                throw error("unknown " + type.getSimpleName() + ": '" + get(i) + "'");
            }
        }

        <T> T require(Map<String, T> byId, String id, String what) throws IOException {
            T value = byId.get(id);
            if (value == null) {
                throw error("unknown " + what + " id '" + id + "'");
            }
            return value;
        }

        /** Parses "MONDAY 09:00-11:00". */
        TimeSlot parseTimeSlot(String text) throws IOException {
            try {
                String[] dayAndHours = text.trim().split(" ");
                String[] hours = dayAndHours[1].split("-");
                return new TimeSlot(DAY.valueOf(dayAndHours[0]), LocalTime.parse(hours[0]), LocalTime.parse(hours[1]));
            } catch (RuntimeException e) {
                throw error("bad time slot '" + text + "' (expected e.g. MONDAY 09:00-11:00)");
            }
        }

        private IOException error(String message) {
            return new IOException(file + " line " + lineNo + ": " + message);
        }
    }
}