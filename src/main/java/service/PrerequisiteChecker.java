package service;

import  model.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Fully Written by Emin
public class PrerequisiteChecker {
    public final static int MAX_CREDIT = 25;
    public boolean isStudentCompatibleforSection(String studentId, ArrayList<Student> students, ArrayList<Section> sections, String sectionId,LocalDate date){
        service.GpaCalculator gpaCalc = new service.GpaCalculator();
        Student student = Lookup.findStudent(students, studentId);
        Section section = Lookup.findSection(sections, sectionId);

        List<CWG> completedCourses = student.getCompletedCourses().getCourses();

        if(section.getCourse().getYear()>student.getYearAt(date)+1)
            return false;

        if(activeCredits(student)+section.getCourse().getCredits()>MAX_CREDIT)
            return false;

        return hasCompletedPrerequisites(completedCourses,section.getCourse(),gpaCalc.calculateGPA(student.getCompletedCourses()));
    }

    private boolean hasCompletedPrerequisites(List<CWG> completedCourses,Course course,double GPA) {
        List<Course> prerequisites = course.getPrerequisites();
        for (Course c : prerequisites) {
            CWG cwg = findSameNamedCWG(c, completedCourses);
            if (cwg == null || !didStudentPassed(cwg, GPA)) {
                return false;
            }
        }
        return true;
    }

    private int activeCredits(Student s){
        int totalCredit = 0;
        for (Enrollment e : s.getCurrentEnrollments()){
            if(e.getStatus() == STATUS.ACTIVE){
                totalCredit += e.getSection().getCourse().getCredits();
            }
        }
        return totalCredit;
    }
    private boolean didStudentPassed(CWG c,double GPA){
        if(c.getGrade() == LetterGrade.DC){
            return !(GPA < 2.0);
        }
        return !(c.getGrade() == LetterGrade.DD || c.getGrade() == LetterGrade.FD || c.getGrade() == LetterGrade.FF);
    }
    private CWG findSameNamedCWG(Course c,List<CWG> cwgList){
        for(CWG  cwg: cwgList){
            if(cwg.getCourse().equals(c)) return cwg;
        }
        return null;
    }
    public boolean isStudentCompatibleforSection(String studentId, ArrayList<Student> students,
                                                 ArrayList<Section> sections, String sectionId) {
        return isStudentCompatibleforSection(studentId, students, sections, sectionId, LocalDate.now());
    }
}
