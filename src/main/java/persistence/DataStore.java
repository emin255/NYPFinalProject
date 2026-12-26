package persistence;

import model.*;

import java.util.ArrayList;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Emin>, <20.12.2026> — <nothing changed after review>
/**
 * Everything the running program keeps in memory. FileStorage saves this whole object to data/*.csv
 * and loads it back. Managers receive these lists; they never touch files themselves.
 * The Scenario 1 simulation does NOT use this object: it builds its own temporary data in memory.
 *
 * The getters return the live lists on purpose: the managers' signatures take ArrayList and modify them.
 */
public class DataStore {
    private final ArrayList<Classroom> classrooms = new ArrayList<>();
    private final ArrayList<Course> courses = new ArrayList<>();
    private final ArrayList<Section> sections = new ArrayList<>();
    private final ArrayList<Student> students = new ArrayList<>();
    private final ArrayList<Instructor> instructors = new ArrayList<>();
    private final ArrayList<UserAccount> accounts = new ArrayList<>();
    private Semester semester;   // null until one is created or loaded

    public ArrayList<Classroom> getClassrooms() { return classrooms; }
    public ArrayList<Course> getCourses() { return courses; }
    public ArrayList<Section> getSections() { return sections; }
    public ArrayList<Student> getStudents() { return students; }
    public ArrayList<Instructor> getInstructors() { return instructors; }
    public ArrayList<UserAccount> getAccounts() { return accounts; }
    public Semester getSemester() { return semester; }
    public void setSemester(Semester semester) { this.semester = semester; }
}
