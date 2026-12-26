package service;

import exception.NullCourseListException;
import exception.NullTranscriptException;
import model.CWG;
import model.Course;
import model.Transcript;

import java.util.ArrayList;

// AI: Gemini Neon, revised with Claude Opus 5.5 (claude.ai) — reviewed by <name>, <23.12.2026> — <null -> exception, empty list -> 0>
// AI: Gemini Neon, revised with Claude Opus 5.5 (claude.ai) — reviewed by <name>, <25.12.2026> — <dead null controls deleted>
public class GpaCalculator {

    public double calculateGPA(Transcript transcript) {
        if (transcript == null) {
            throw new NullTranscriptException("Transcript cannot be null");
        }

        double weightedSum = 0.0;
        int totalCredits = 0;

        for (CWG cwg : transcript.getCourses()) {   // Transcript never holds null entries
            int credits = cwg.getCourse().getCredits();
            weightedSum += credits * cwg.getGrade().getCoefficient();
            totalCredits += credits;
        }

        if (totalCredits == 0) {
            return 0.0;
        }

        return weightedSum / totalCredits;
    }

    /** Total credits taken, failed (FF) courses included (team decision). */
    public int totalCredit(ArrayList<Course> courses) {
        if (courses == null) {
            throw new NullCourseListException("Course list cannot be null");
        }

        int total = 0;
        for (Course course : courses) {
            total += course.getCredits();
        }
        return total;
    }
}